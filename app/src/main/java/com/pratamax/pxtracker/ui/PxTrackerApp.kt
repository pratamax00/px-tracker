package com.pratamax.pxtracker.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pratamax.pxtracker.core.VoiceTransactionParser
import com.pratamax.pxtracker.core.updater.GitHubUpdater
import com.pratamax.pxtracker.core.updater.ReleaseInfo
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.EntrySource
import com.pratamax.pxtracker.data.PeriodFilter
import com.pratamax.pxtracker.data.PxTrackerStore
import com.pratamax.pxtracker.data.Subscription
import com.pratamax.pxtracker.data.TrackerDomain
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionDraft
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.components.ExpressiveDualFabOverlay
import com.pratamax.pxtracker.ui.components.LiquidGlassBottomNav
import com.pratamax.pxtracker.ui.components.PeriodDropdownOverlay
import com.pratamax.pxtracker.ui.components.PxTrackerLogoMark
import com.pratamax.pxtracker.ui.components.QuickEntryAction
import com.pratamax.pxtracker.ui.components.TransactionDetailSheetContent
import com.pratamax.pxtracker.ui.screens.AccountDetailScreen
import com.pratamax.pxtracker.ui.screens.ActivityScreen
import com.pratamax.pxtracker.ui.screens.AddAccountScreen
import com.pratamax.pxtracker.ui.screens.AddSubscriptionSheetContent
import com.pratamax.pxtracker.ui.screens.AnalyticsScreen
import com.pratamax.pxtracker.ui.screens.HomeScreen
import com.pratamax.pxtracker.ui.screens.ManualEntryScreen
import com.pratamax.pxtracker.ui.screens.NotificationsSheetContent
import com.pratamax.pxtracker.ui.screens.SettingsScreen
import com.pratamax.pxtracker.ui.screens.SubscriptionDetailScreen
import com.pratamax.pxtracker.ui.screens.TransferSheetContent
import com.pratamax.pxtracker.ui.screens.VoiceConfirmationSheetContent
import com.pratamax.pxtracker.ui.screens.VoiceListeningOverlay
import com.pratamax.pxtracker.ui.screens.WalletScreen
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import com.pratamax.pxtracker.ui.theme.MotionTokens
import com.pratamax.pxtracker.ui.theme.PxTrackerTheme
import com.pratamax.pxtracker.ui.theme.stringsFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

private sealed interface SubRoute {
    data object None : SubRoute
    data object Settings : SubRoute
    data class ManualEntry(val draft: TransactionDraft) : SubRoute
    data class AddAccount(val editing: Account? = null) : SubRoute
    data class AccountDetail(val accountId: String) : SubRoute
    data class SubscriptionDetail(val subscriptionId: String) : SubRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PxTrackerApp(
    store: PxTrackerStore,
    updater: GitHubUpdater
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var snapshot by remember { mutableStateOf(store.load()) }
    var showSplash by remember { mutableStateOf(true) }
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    var periodFilter by remember { mutableStateOf(PeriodFilter(null, null)) }
    var analyticsInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var showPeriodPicker by remember { mutableStateOf(false) }
    var speedDialOpen by remember { mutableStateOf(false) }

    // Modal sheets
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }
    var showAddChooser by remember { mutableStateOf(false) }
    var showTransferSheet by remember { mutableStateOf(false) }
    var showAddSubscriptionSheet by remember { mutableStateOf(false) }
    var editingSubscription by remember { mutableStateOf<Subscription?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showReceiptSheet by remember { mutableStateOf(false) }
    var voiceConfirmDraft by remember { mutableStateOf<TransactionDraft?>(null) }

    // Voice recognition state
    var voiceListening by remember { mutableStateOf(false) }
    var voiceAmplitude by remember { mutableFloatStateOf(0.35f) }
    var voiceTranscript by remember { mutableStateOf("") }

    // Updater state
    var pendingUpdate by remember { mutableStateOf<ReleaseInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableFloatStateOf(0f) }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

    fun showInstantSnackbar(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun persist(transform: (com.pratamax.pxtracker.data.TrackerSnapshot) -> com.pratamax.pxtracker.data.TrackerSnapshot) {
        val updated = transform(snapshot)
        snapshot = updated
        store.save(updated)
    }

    // Splash screen auto-dismiss
    LaunchedEffect(Unit) {
        delay(850)
        showSplash = false
    }

    // Silent GitHub Update Check on startup
    LaunchedEffect(Unit) {
        updater.checkLatestRelease().onSuccess { info ->
            if (info.isNewerThanCurrent && info.apkDownloadUrl != null) {
                pendingUpdate = info
            }
        }
    }

    // SpeechRecognizer setup
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }
    DisposableEffect(speechRecognizer) {
        onDispose { speechRecognizer?.destroy() }
    }

    fun openVoiceConfirmation(transcript: String, source: EntrySource = EntrySource.VOICE) {
        val defaultAccId = snapshot.accounts.firstOrNull { it.isPrimary }?.id
            ?: snapshot.accounts.firstOrNull()?.id.orEmpty()
        voiceConfirmDraft = VoiceTransactionParser.parse(transcript, defaultAccId, source)
    }

    fun startSpeechEngine() {
        voiceListening = true
        voiceTranscript = ""
        voiceAmplitude = 0.35f
        val recognizer = speechRecognizer ?: return
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { voiceAmplitude = 0.45f }
            override fun onBeginningOfSpeech() { voiceAmplitude = 0.7f }
            override fun onRmsChanged(rmsdB: Float) {
                voiceAmplitude = ((rmsdB + 2f) / 12f).coerceIn(0.2f, 1f)
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { voiceAmplitude = 0.3f }
            override fun onError(error: Int) { voiceAmplitude = 0.25f }
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    voiceTranscript = spoken
                    voiceListening = false
                    openVoiceConfirmation(spoken, EntrySource.VOICE)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) voiceTranscript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("id", "ID").toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching { recognizer.startListening(intent) }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeechEngine()
        else {
            voiceListening = true
            voiceTranscript = ""
        }
    }

    fun triggerVoiceFlow() {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMic) startSpeechEngine()
        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    // SAF Backup Export / Import
    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(store.exportToJson(snapshot).toByteArray(Charsets.UTF_8))
                }
                showInstantSnackbar("Cadangan .pxtracker berhasil diekspor")
            }.onFailure {
                showInstantSnackbar("Gagal ekspor: ${it.message}")
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("File kosong")
                store.importFromJson(text).onSuccess { restored ->
                    snapshot = restored
                    showInstantSnackbar("Cadangan .pxtracker berhasil dipulihkan")
                }.onFailure {
                    showInstantSnackbar("Format cadangan tidak valid")
                }
            }.onFailure {
                showInstantSnackbar("Gagal impor: ${it.message}")
            }
        }
    }

    val balances = remember(snapshot.accounts, snapshot.transactions) {
        snapshot.accounts.associate { it.id to TrackerDomain.computeAccountBalance(it, snapshot.transactions) }
    }
    val totalBalance = remember(balances) { balances.values.sum() }
    val accountsById = remember(snapshot.accounts) { snapshot.accounts.associateBy { it.id } }
    val categoriesById = remember(snapshot.categories) { snapshot.categories.associateBy { it.id } }

    fun saveDraftTransaction(draft: TransactionDraft) {
        persist { current ->
            val nextList = if (draft.editingTransactionId != null) {
                current.transactions.map { tx ->
                    if (tx.id == draft.editingTransactionId) {
                        tx.copy(
                            type = draft.type,
                            title = draft.title,
                            amount = draft.amount,
                            accountId = draft.accountId,
                            categoryId = draft.categoryId,
                            timestampEpochMs = draft.timestampEpochMs,
                            note = draft.note,
                            location = draft.location,
                            items = draft.items
                        )
                    } else tx
                }
            } else {
                listOf(
                    Transaction(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        type = draft.type,
                        title = draft.title,
                        amount = draft.amount,
                        accountId = draft.accountId,
                        categoryId = draft.categoryId,
                        timestampEpochMs = draft.timestampEpochMs,
                        note = draft.note,
                        location = draft.location,
                        items = draft.items,
                        source = draft.source
                    )
                ) + current.transactions
            }
            current.copy(transactions = nextList)
        }
        showInstantSnackbar("Transaksi tersimpan")
    }

    fun markSubscriptionPaid(sub: Subscription) {
        val payAccountId = sub.accountId
            ?: snapshot.accounts.firstOrNull { it.isPrimary }?.id
            ?: snapshot.accounts.firstOrNull()?.id.orEmpty()
        persist { current ->
            val paymentTx = Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                type = TransactionType.EXPENSE,
                title = sub.name,
                amount = sub.amount,
                accountId = payAccountId,
                categoryId = "cat_bills",
                timestampEpochMs = System.currentTimeMillis(),
                note = "Pembayaran langganan ${sub.cycle.labelId}",
                source = EntrySource.SUBSCRIPTION,
                subscriptionId = sub.id
            )
            val updatedSubs = current.subscriptions.map {
                if (it.id == sub.id) it.copy(nextDueDateEpochMs = TrackerDomain.advanceDueDate(it.nextDueDateEpochMs, it.cycle))
                else it
            }
            current.copy(
                transactions = listOf(paymentTx) + current.transactions,
                subscriptions = updatedSubs
            )
        }
        showInstantSnackbar("${sub.name} ditandai dibayar")
    }

    val strings = stringsFor(snapshot.preferences.language)

    PxTrackerTheme(mode = snapshot.preferences.themeMode) {
        CompositionLocalProvider(LocalPxStrings provides strings) {
            val colors = LocalPxColors.current

            BackHandler(enabled = subRoute != SubRoute.None || speedDialOpen || showPeriodPicker || voiceListening) {
                when {
                    voiceListening -> {
                        speechRecognizer?.stopListening()
                        voiceListening = false
                    }
                    showPeriodPicker -> showPeriodPicker = false
                    speedDialOpen -> speedDialOpen = false
                    subRoute != SubRoute.None -> subRoute = SubRoute.None
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Main 4-Tab HorizontalPager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> HomeScreen(
                            totalBalance = totalBalance,
                            isBalanceHidden = snapshot.preferences.isBalanceHidden,
                            periodFilter = periodFilter,
                            transactions = snapshot.transactions,
                            accountsById = accountsById,
                            categoriesById = categoriesById,
                            pendingUpdate = pendingUpdate,
                            isDownloadingUpdate = isDownloadingUpdate,
                            updateProgress = updateProgress,
                            onInstallUpdate = {
                                val url = pendingUpdate?.apkDownloadUrl ?: return@HomeScreen
                                isDownloadingUpdate = true
                                updateProgress = 0f
                                scope.launch {
                                    updater.downloadApk(url) { p -> updateProgress = p }
                                        .onSuccess { file ->
                                            isDownloadingUpdate = false
                                            updater.launchApkInstaller(file)
                                        }
                                        .onFailure {
                                            isDownloadingUpdate = false
                                            showInstantSnackbar("Gagal mengunduh pembaruan")
                                        }
                                }
                            },
                            onDismissUpdate = { pendingUpdate = null },
                            onToggleBalanceHidden = {
                                persist { it.copy(preferences = it.preferences.copy(isBalanceHidden = !it.preferences.isBalanceHidden)) }
                            },
                            onOpenPeriodPicker = { showPeriodPicker = true },
                            onOpenSettings = { subRoute = SubRoute.Settings },
                            onOpenNotifications = { showNotificationsSheet = true },
                            onOpenAnalyticsDetail = { targetType ->
                                analyticsInitialType = targetType
                                scope.launch { pagerState.animateScrollToPage(3) }
                            },
                            onTransactionClick = { selectedTransaction = it }
                        )

                        1 -> WalletScreen(
                            totalBalance = totalBalance,
                            isBalanceHidden = snapshot.preferences.isBalanceHidden,
                            accounts = snapshot.accounts,
                            balances = balances,
                            subscriptions = snapshot.subscriptions,
                            onToggleBalanceHidden = {
                                persist { it.copy(preferences = it.preferences.copy(isBalanceHidden = !it.preferences.isBalanceHidden)) }
                            },
                            onOpenTransfer = { showTransferSheet = true },
                            onOpenAddChooser = { showAddChooser = true },
                            onOpenAddAccount = { subRoute = SubRoute.AddAccount() },
                            onOpenAddSubscription = {
                                editingSubscription = null
                                showAddSubscriptionSheet = true
                            },
                            onSubscriptionClick = { sub -> subRoute = SubRoute.SubscriptionDetail(sub.id) },
                            onCardClick = { acc -> subRoute = SubRoute.AccountDetail(acc.id) }
                        )

                        2 -> ActivityScreen(
                            periodFilter = periodFilter,
                            transactions = snapshot.transactions,
                            accounts = snapshot.accounts,
                            accountsById = accountsById,
                            categoriesById = categoriesById,
                            onOpenPeriodPicker = { showPeriodPicker = true },
                            onTransactionClick = { selectedTransaction = it }
                        )

                        3 -> AnalyticsScreen(
                            periodFilter = periodFilter,
                            initialType = analyticsInitialType,
                            transactions = snapshot.transactions,
                            accountsById = accountsById,
                            categoriesById = categoriesById,
                            onOpenPeriodPicker = { showPeriodPicker = true },
                            onTransactionClick = { selectedTransaction = it }
                        )
                    }
                }

                // Floating Liquid Glass Bottom Nav (visible on root tabs)
                AnimatedVisibility(
                    visible = subRoute == SubRoute.None,
                    enter = fadeIn(tween(180)) + slideInVertically { it },
                    exit = fadeOut(tween(140)) + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, end = 90.dp, bottom = 20.dp)
                ) {
                    LiquidGlassBottomNav(
                        currentPage = pagerState.currentPage,
                        pageOffsetFraction = pagerState.currentPageOffsetFraction,
                        onSelectTab = { idx ->
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Dual-Mode Expressive FAB (Tap Speed-Dial + Long-Press Radial Drag)
                if (subRoute == SubRoute.None) {
                    ExpressiveDualFabOverlay(
                        speedDialOpen = speedDialOpen,
                        onToggleSpeedDial = { speedDialOpen = it },
                        onAction = { action ->
                            when (action) {
                                QuickEntryAction.MANUAL -> {
                                    val defaultAcc = snapshot.accounts.firstOrNull { it.isPrimary }?.id
                                        ?: snapshot.accounts.firstOrNull()?.id.orEmpty()
                                    subRoute = SubRoute.ManualEntry(TransactionDraft(accountId = defaultAcc))
                                }
                                QuickEntryAction.VOICE -> triggerVoiceFlow()
                                QuickEntryAction.RECEIPT -> showReceiptSheet = true
                            }
                        }
                    )
                }

                // Sub-Route Overlay Screens with Expressive Spring Transitions
                AnimatedVisibility(
                    visible = subRoute != SubRoute.None,
                    enter = fadeIn(tween(160)) + slideInVertically(MotionTokens.SpringSheetOffset) { it / 5 },
                    exit = fadeOut(tween(140)) + slideOutVertically { it / 5 }
                ) {
                    when (val route = subRoute) {
                        SubRoute.None -> Unit
                        SubRoute.Settings -> SettingsScreen(
                            themeMode = snapshot.preferences.themeMode,
                            language = snapshot.preferences.language,
                            isBalanceHidden = snapshot.preferences.isBalanceHidden,
                            onSelectTheme = { mode ->
                                persist { it.copy(preferences = it.preferences.copy(themeMode = mode)) }
                            },
                            onSelectLanguage = { lang ->
                                persist { it.copy(preferences = it.preferences.copy(language = lang)) }
                            },
                            onToggleBalanceHidden = { hidden ->
                                persist { it.copy(preferences = it.preferences.copy(isBalanceHidden = hidden)) }
                            },
                            onCheckUpdate = {
                                scope.launch {
                                    updater.checkLatestRelease().onSuccess { info ->
                                        if (info.isNewerThanCurrent && info.apkDownloadUrl != null) {
                                            pendingUpdate = info
                                            subRoute = SubRoute.None
                                            showInstantSnackbar("${strings.updateAvailable}: ${info.tagName}")
                                        } else {
                                            showInstantSnackbar(strings.alreadyLatest)
                                        }
                                    }.onFailure {
                                        showInstantSnackbar(it.message ?: "Gagal memeriksa pembaruan")
                                    }
                                }
                            },
                            onExportBackup = { exportBackupLauncher.launch("px-tracker-backup.pxtracker") },
                            onImportBackup = { importBackupLauncher.launch(arrayOf("*/*")) },
                            onResetDemoData = {
                                val fresh = PxTrackerStore.createStarterSnapshot()
                                snapshot = fresh
                                store.save(fresh)
                                showInstantSnackbar("Data awal berhasil dipulihkan")
                            },
                            onBack = { subRoute = SubRoute.None }
                        )

                        is SubRoute.ManualEntry -> ManualEntryScreen(
                            initialDraft = route.draft,
                            accounts = snapshot.accounts,
                            balances = balances,
                            categories = snapshot.categories,
                            onBack = { subRoute = SubRoute.None },
                            onSave = { savedDraft ->
                                saveDraftTransaction(savedDraft)
                                subRoute = SubRoute.None
                            }
                        )

                        is SubRoute.AddAccount -> AddAccountScreen(
                            editingAccount = route.editing,
                            isBalanceHidden = snapshot.preferences.isBalanceHidden,
                            onBack = { subRoute = SubRoute.None },
                            onSave = { account ->
                                persist { current ->
                                    val exists = current.accounts.any { it.id == account.id }
                                    val updated = if (exists) {
                                        current.accounts.map { if (it.id == account.id) account else it }
                                    } else {
                                        current.accounts + account.copy(sortOrder = current.accounts.size)
                                    }
                                    current.copy(accounts = updated)
                                }
                                showInstantSnackbar("Akun ${account.name} tersimpan")
                                subRoute = SubRoute.None
                            }
                        )

                        is SubRoute.AccountDetail -> {
                            val acc = accountsById[route.accountId]
                            if (acc != null) {
                                AccountDetailScreen(
                                    account = acc,
                                    balance = balances[acc.id] ?: acc.initialBalance,
                                    isBalanceHidden = snapshot.preferences.isBalanceHidden,
                                    transactions = snapshot.transactions,
                                    accountsById = accountsById,
                                    categoriesById = categoriesById,
                                    onBack = { subRoute = SubRoute.None },
                                    onToggleBalanceHidden = {
                                        persist { it.copy(preferences = it.preferences.copy(isBalanceHidden = !it.preferences.isBalanceHidden)) }
                                    },
                                    onTransfer = { showTransferSheet = true },
                                    onEdit = { subRoute = SubRoute.AddAccount(editing = acc) },
                                    onSetPrimary = {
                                        persist { current ->
                                            current.copy(accounts = current.accounts.map { it.copy(isPrimary = it.id == acc.id) })
                                        }
                                        showInstantSnackbar("${acc.name} dijadikan Rekening Utama")
                                    },
                                    onDelete = {
                                        if (snapshot.accounts.size <= 1) {
                                            showInstantSnackbar("Minimal harus ada 1 akun aktif")
                                        } else {
                                            persist { current ->
                                                current.copy(accounts = current.accounts.filterNot { it.id == acc.id })
                                            }
                                            subRoute = SubRoute.None
                                            showInstantSnackbar("Akun dihapus")
                                        }
                                    },
                                    onTransactionClick = { selectedTransaction = it }
                                )
                            } else {
                                subRoute = SubRoute.None
                            }
                        }

                        is SubRoute.SubscriptionDetail -> {
                            val sub = snapshot.subscriptions.firstOrNull { it.id == route.subscriptionId }
                            if (sub != null) {
                                val history = snapshot.transactions.filter { it.subscriptionId == sub.id }
                                    .sortedByDescending { it.timestampEpochMs }
                                SubscriptionDetailScreen(
                                    subscription = sub,
                                    isBalanceHidden = snapshot.preferences.isBalanceHidden,
                                    accountsById = accountsById,
                                    categoriesById = categoriesById,
                                    paymentHistory = history,
                                    onBack = { subRoute = SubRoute.None },
                                    onMarkPaid = { markSubscriptionPaid(sub) },
                                    onEdit = {
                                        editingSubscription = sub
                                        showAddSubscriptionSheet = true
                                    },
                                    onDelete = {
                                        persist { current ->
                                            current.copy(subscriptions = current.subscriptions.filterNot { it.id == sub.id })
                                        }
                                        subRoute = SubRoute.None
                                        showInstantSnackbar("Langganan dihapus")
                                    },
                                    onTransactionClick = { selectedTransaction = it }
                                )
                            } else {
                                subRoute = SubRoute.None
                            }
                        }
                    }
                }

                // Period Dropdown Frosted Overlay
                PeriodDropdownOverlay(
                    visible = showPeriodPicker,
                    selected = periodFilter,
                    onSelect = { periodFilter = it },
                    onDismiss = { showPeriodPicker = false }
                )

                // Voice Aurora Listening Overlay
                AnimatedVisibility(
                    visible = voiceListening,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(160))
                ) {
                    VoiceListeningOverlay(
                        amplitude = voiceAmplitude,
                        liveTranscript = voiceTranscript,
                        onQuickSample = { sample ->
                            speechRecognizer?.stopListening()
                            voiceListening = false
                            openVoiceConfirmation(sample, EntrySource.VOICE)
                        },
                        onStopAndParse = { text ->
                            speechRecognizer?.stopListening()
                            voiceListening = false
                            openVoiceConfirmation(text, EntrySource.VOICE)
                        },
                        onCancel = {
                            speechRecognizer?.stopListening()
                            voiceListening = false
                        }
                    )
                }

                // Snackbar Host
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 86.dp)
                )

                // Splash Intro (1:1 PX TRACKER Logo + Aurora Glow)
                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut(tween(320))
                ) {
                    SplashOverlay()
                }
            }

            // Bottom Sheet: Transaction Detail
            selectedTransaction?.let { tx ->
                ModalBottomSheet(
                    onDismissRequest = { selectedTransaction = null },
                    containerColor = colors.surface
                ) {
                    TransactionDetailSheetContent(
                        transaction = tx,
                        account = accountsById[tx.accountId],
                        category = categoriesById[tx.categoryId],
                        onEdit = {
                            selectedTransaction = null
                            subRoute = SubRoute.ManualEntry(
                                TransactionDraft(
                                    editingTransactionId = tx.id,
                                    type = tx.type,
                                    title = tx.title,
                                    amount = tx.amount,
                                    accountId = tx.accountId,
                                    categoryId = tx.categoryId,
                                    timestampEpochMs = tx.timestampEpochMs,
                                    note = tx.note,
                                    location = tx.location,
                                    items = tx.items,
                                    source = tx.source
                                )
                            )
                        },
                        onDelete = {
                            persist { current ->
                                current.copy(transactions = current.transactions.filterNot { it.id == tx.id })
                            }
                            selectedTransaction = null
                            showInstantSnackbar("Transaksi dihapus")
                        },
                        onDismiss = { selectedTransaction = null }
                    )
                }
            }

            // Bottom Sheet: Voice / Receipt Confirmation with Slide-to-Save
            voiceConfirmDraft?.let { draft ->
                ModalBottomSheet(
                    onDismissRequest = { voiceConfirmDraft = null },
                    containerColor = colors.surface
                ) {
                    VoiceConfirmationSheetContent(
                        draft = draft,
                        accounts = snapshot.accounts,
                        categories = snapshot.categories,
                        onUpdateDraft = { updated -> voiceConfirmDraft = updated },
                        onEditFull = {
                            voiceConfirmDraft = null
                            subRoute = SubRoute.ManualEntry(draft)
                        },
                        onSlideSave = {
                            saveDraftTransaction(draft)
                            voiceConfirmDraft = null
                        },
                        onDismiss = { voiceConfirmDraft = null }
                    )
                }
            }

            // Bottom Sheet: Notifications & Upcoming Subscriptions
            if (showNotificationsSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showNotificationsSheet = false },
                    containerColor = colors.surface
                ) {
                    NotificationsSheetContent(
                        subscriptions = snapshot.subscriptions,
                        onOpenSubscription = { sub ->
                            showNotificationsSheet = false
                            subRoute = SubRoute.SubscriptionDetail(sub.id)
                        },
                        onQuickMarkPaid = { sub ->
                            markSubscriptionPaid(sub)
                        },
                        onDismiss = { showNotificationsSheet = false }
                    )
                }
            }

            // Bottom Sheet: Add Chooser (Card / Subscription)
            if (showAddChooser) {
                ModalBottomSheet(
                    onDismissRequest = { showAddChooser = false },
                    containerColor = colors.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(strings.addChooserTitle, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.elevated)
                                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                                .clickable {
                                    showAddChooser = false
                                    subRoute = SubRoute.AddAccount()
                                }
                                .padding(16.dp)
                        ) {
                            Text(strings.addCardOption, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(strings.addCardOptionDesc, color = colors.textSecondary, fontSize = 12.sp)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.elevated)
                                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                                .clickable {
                                    showAddChooser = false
                                    showAddSubscriptionSheet = true
                                }
                                .padding(16.dp)
                        ) {
                            Text(strings.addSubOption, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(strings.addSubOptionDesc, color = colors.textSecondary, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(22.dp))
                    }
                }
            }

            // Bottom Sheet: Transfer Between Accounts
            if (showTransferSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showTransferSheet = false },
                    containerColor = colors.surface
                ) {
                    TransferSheetContent(
                        accounts = snapshot.accounts,
                        balances = balances,
                        onConfirmTransfer = { fromId, toId, amount, note ->
                            val fromName = accountsById[fromId]?.name ?: "Akun"
                            val toName = accountsById[toId]?.name ?: "Akun"
                            persist { current ->
                                val tx = Transaction(
                                    id = "tx_${UUID.randomUUID().toString().take(8)}",
                                    type = TransactionType.TRANSFER,
                                    title = "Transfer $fromName → $toName",
                                    amount = amount,
                                    accountId = fromId,
                                    toAccountId = toId,
                                    categoryId = "cat_transfer",
                                    timestampEpochMs = System.currentTimeMillis(),
                                    note = note
                                )
                                current.copy(transactions = listOf(tx) + current.transactions)
                            }
                            showInstantSnackbar("Transfer berhasil dicatat")
                        },
                        onDismiss = { showTransferSheet = false }
                    )
                }
            }

            // Bottom Sheet: Add / Edit Subscription
            if (showAddSubscriptionSheet) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showAddSubscriptionSheet = false
                        editingSubscription = null
                    },
                    containerColor = colors.surface
                ) {
                    AddSubscriptionSheetContent(
                        accounts = snapshot.accounts,
                        editingSubscription = editingSubscription,
                        onSave = { sub ->
                            persist { current ->
                                val exists = current.subscriptions.any { it.id == sub.id }
                                val nextSubs = if (exists) {
                                    current.subscriptions.map { if (it.id == sub.id) sub else it }
                                } else {
                                    current.subscriptions + sub
                                }
                                current.copy(subscriptions = nextSubs)
                            }
                            showInstantSnackbar("Langganan ${sub.name} tersimpan")
                            editingSubscription = null
                        },
                        onDismiss = {
                            showAddSubscriptionSheet = false
                            editingSubscription = null
                        }
                    )
                }
            }

            // Bottom Sheet: Receipt Quick-Extract
            if (showReceiptSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showReceiptSheet = false },
                    containerColor = colors.surface
                ) {
                    var receiptText by remember { mutableStateOf("") }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(strings.receiptScan, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Tempel teks struk / notifikasi e-wallet untuk ekstraksi otomatis ke Konfirmasi Transaksi.",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.elevated)
                                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            if (receiptText.isEmpty()) {
                                Text("Contoh: Indomaret Total Rp 42.500", color = colors.textMuted, fontSize = 13.sp)
                            }
                            BasicTextField(
                                value = receiptText,
                                onValueChange = { receiptText = it },
                                textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                                cursorBrush = SolidColor(colors.primaryCta),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (receiptText.isNotBlank()) colors.primaryCta else colors.elevated)
                                .clickable(enabled = receiptText.isNotBlank()) {
                                    showReceiptSheet = false
                                    openVoiceConfirmation(receiptText, EntrySource.RECEIPT)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Ekstrak Struk",
                                color = if (receiptText.isNotBlank()) colors.onPrimaryCta else colors.textMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashOverlay() {
    val scale = remember { Animatable(0.84f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, MotionTokens.SpringBouncyFloat)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Soft radial glow behind the 1:1 PX TRACKER mark
        Box(
            modifier = Modifier
                .size(210.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0x4438BDF8),
                            Color(0x2222C55E),
                            Color.Transparent
                        )
                    )
                )
        )
        PxTrackerLogoMark(
            size = 92.dp,
            cornerRadius = 22.dp,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        )
    }
}
