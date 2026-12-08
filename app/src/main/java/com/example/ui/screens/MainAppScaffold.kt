package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.components.AdminPanelDialog
import com.example.ui.components.AppNoticeDialog
import com.example.ui.components.AppPermissionDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.InvoiceDialog
import com.example.ui.components.NewsNoticeTickerBar
import com.example.ui.components.PermissionHelper
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

enum class ShopScreen(
    val bnTitle: String,
    val enTitle: String,
    val icon: ImageVector
) {
    DASHBOARD("ড্যাশবোর্ড", "Dashboard", Icons.Default.Dashboard),
    POS("বিক্রয় POS", "POS Sale", Icons.Default.PointOfSale),
    ACCOUNTS("হিসাব", "Accounts", Icons.Default.Calculate),
    INVENTORY("স্টক ও পণ্য", "Stock & Inventory", Icons.Default.Inventory2),
    DUE_KHATA("বাকি খাতা", "Due Khata", Icons.Default.AccountBalanceWallet),
    EXPENSES("খরচ হিসাব", "Expenses", Icons.Default.ReceiptLong),
    REPORTS("রিপোর্ট", "Reports", Icons.Default.Assessment),
    SETTINGS("সেটিংস", "Settings", Icons.Default.Settings),
    TAILOR_KHATA("দর্জি খাতা", "Tailor Khata", Icons.Default.ContentCut)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
    viewModel: ShopViewModel
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    if (!isLoggedIn) {
        LoginScreen(
            viewModel = viewModel,
            onLoginSuccess = { /* Logged in */ }
        )
        return
    }

    val currentScreen by viewModel.currentScreen.collectAsState()
    fun navigateTo(screen: ShopScreen) = viewModel.navigateToScreen(screen)

    val language by viewModel.language.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isDark = LocalIsDarkTheme.current
    val shopInfo by viewModel.shopInfo.collectAsState()
    val customCategories by viewModel.customCategories.collectAsState()
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val invoiceDetails by viewModel.currentInvoice.collectAsState()

    var showQuickStockInDialog by remember { mutableStateOf(false) }
    var showQuickAddExpenseDialog by remember { mutableStateOf(false) }
    val products by viewModel.products.collectAsState()

    val appUpdateInfo by viewModel.appUpdateInfo.collectAsState()
    val isUpdateAvailable by viewModel.isUpdateAvailable.collectAsState()
    val activeNotice by viewModel.activeNotice.collectAsState()

    var userDismissedUpdateDialog by remember { mutableStateOf(false) }
    var userDismissedNoticeDialog by remember { mutableStateOf(false) }
    var showNoticeDetailsDialog by remember { mutableStateOf<com.example.data.model.AppNotice?>(null) }
    var showAdminPanelFromTop by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var showPermissionDialog by remember {
        mutableStateOf(!PermissionHelper.areAllPermissionsGranted(context))
    }

    Scaffold(
        topBar = {
            Column {
                // Signature Tong Khata Crimson-Maroon Twilight Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    TongCrimsonDark,
                                    TongCrimsonDeep,
                                    TongCrimsonPrimary
                                )
                            )
                        )
                ) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TongKhataEmblem(size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (language == "bn") currentScreen.bnTitle else currentScreen.enTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = shopInfo.shopName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = TongGoldLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            // Glassmorphic Dark/Light Toggle Pill (matches LoginScreen chips)
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.30f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { viewModel.toggleDarkMode() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle Dark/Light Mode",
                                        tint = if (isDark) TongGoldLight else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Glassmorphic News / Notice Action Pill
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.30f),
                                border = BorderStroke(
                                    1.dp,
                                    if (activeNotice != null && activeNotice!!.isActive) TongGold.copy(alpha = 0.7f)
                                    else Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (activeNotice != null) {
                                            showNoticeDetailsDialog = activeNotice
                                        } else {
                                            showAdminPanelFromTop = true
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    BadgedBox(
                                        badge = {
                                            if (activeNotice != null && activeNotice!!.isActive) {
                                                Badge(containerColor = TongGold)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Campaign,
                                            contentDescription = "News & Notice",
                                            tint = if (activeNotice != null && activeNotice!!.isActive) TongGoldLight else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (currentScreen != ShopScreen.POS) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    onClick = { navigateTo(ShopScreen.POS) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = TongGold,
                                    border = BorderStroke(1.dp, TongGoldLight.copy(alpha = 0.8f)),
                                    shadowElevation = 2.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.AddShoppingCart,
                                            contentDescription = "Sale",
                                            tint = TongCrimsonDark,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (language == "bn") "বিক্রি" else "Sale",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TongCrimsonDark
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White
                        )
                    )
                }

                // Top Live Breaking News & Notice Ticker Bar
                NewsNoticeTickerBar(
                    activeNotice = activeNotice,
                    language = language,
                    onNoticeClick = { notice ->
                        showNoticeDetailsDialog = notice
                    },
                    onOpenAdminPanel = {
                        showAdminPanelFromTop = true
                    }
                )
            }
        },
        bottomBar = {
            Surface(
                color = if (isDark) TongDarkSheet else Color.White,
                border = BorderStroke(
                    0.8.dp,
                    if (isDark) TongCrimsonPrimary.copy(alpha = 0.35f) else CardBorder
                ),
                tonalElevation = 6.dp,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(66.dp)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeTint = if (isDark) TongGoldLight else TongCrimsonPrimary
                    val activePillBg = if (isDark) TongCrimsonPrimary.copy(alpha = 0.32f) else TongCrimsonPrimary.copy(alpha = 0.10f)
                    val inactiveTint = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

                    // 1. Dashboard / Home
                    val isHome = currentScreen == ShopScreen.DASHBOARD
                    TongBottomNavItem(
                        icon = Icons.Default.Home,
                        label = if (language == "bn") "হোম" else "Home",
                        selected = isHome,
                        activeTint = activeTint,
                        inactiveTint = inactiveTint,
                        activePillBg = activePillBg,
                        modifier = Modifier.weight(1f),
                        onClick = { navigateTo(ShopScreen.DASHBOARD) }
                    )

                    // 2. Accounts / হিসাব
                    val isAccounts = currentScreen == ShopScreen.ACCOUNTS
                    TongBottomNavItem(
                        icon = Icons.Default.Calculate,
                        label = if (language == "bn") "হিসাব" else "Accounts",
                        selected = isAccounts,
                        activeTint = activeTint,
                        inactiveTint = inactiveTint,
                        activePillBg = activePillBg,
                        modifier = Modifier.weight(1f),
                        onClick = { navigateTo(ShopScreen.ACCOUNTS) }
                    )

                    // 3. Center Elevated Quick Sale / POS Medallion (Crimson-Maroon + Gold Ring)
                    Box(
                        modifier = Modifier.weight(1.1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            onClick = { navigateTo(ShopScreen.POS) },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(
                                1.8.dp,
                                Brush.linearGradient(listOf(TongGoldLight, TongGold, TongGoldLight))
                            ),
                            shadowElevation = 8.dp,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(TongCrimsonDeep, TongCrimsonDark)
                                        )
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PointOfSale,
                                    contentDescription = "POS Sale",
                                    tint = if (currentScreen == ShopScreen.POS) TongGoldLight else Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // 4. Due Khata / বাকি খাতা
                    val isDue = currentScreen == ShopScreen.DUE_KHATA
                    TongBottomNavItem(
                        icon = Icons.Default.AccountBalanceWallet,
                        label = if (language == "bn") "বাকি খাতা" else "Due",
                        selected = isDue,
                        activeTint = activeTint,
                        inactiveTint = inactiveTint,
                        activePillBg = activePillBg,
                        modifier = Modifier.weight(1f),
                        onClick = { navigateTo(ShopScreen.DUE_KHATA) }
                    )

                    // 5. Settings & More / মেনু
                    val isSettings = currentScreen == ShopScreen.SETTINGS
                    TongBottomNavItem(
                        icon = Icons.Default.Menu,
                        label = if (language == "bn") "মেনু" else "More",
                        selected = isSettings,
                        activeTint = activeTint,
                        inactiveTint = inactiveTint,
                        activePillBg = activePillBg,
                        modifier = Modifier.weight(1f),
                        onClick = { navigateTo(ShopScreen.SETTINGS) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                ShopScreen.DASHBOARD -> {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToPos = { navigateTo(ShopScreen.POS) },
                        onNavigateToStock = { navigateTo(ShopScreen.INVENTORY) },
                        onNavigateToDue = { navigateTo(ShopScreen.DUE_KHATA) },
                        onNavigateToExpenses = { navigateTo(ShopScreen.EXPENSES) },
                        onOpenStockInDialog = { showQuickStockInDialog = true },
                        onOpenAddExpenseDialog = { showQuickAddExpenseDialog = true },
                        onNavigateToAccounts = { navigateTo(ShopScreen.ACCOUNTS) },
                        onNavigateToReports = { navigateTo(ShopScreen.REPORTS) },
                        onNavigateToTailor = { navigateTo(ShopScreen.TAILOR_KHATA) }
                    )
                }
                ShopScreen.POS -> {
                    PosSaleScreen(
                        viewModel = viewModel,
                        onSaleCompleted = {
                            // Automatically triggers invoiceDetails modal
                        }
                    )
                }
                ShopScreen.ACCOUNTS -> {
                    AccountsScreen(
                        viewModel = viewModel,
                        onNavigateToDue = { navigateTo(ShopScreen.DUE_KHATA) },
                        onNavigateToPos = { navigateTo(ShopScreen.POS) }
                    )
                }
                ShopScreen.INVENTORY -> {
                    InventoryScreen(
                        viewModel = viewModel,
                        onNavigateToPos = { navigateTo(ShopScreen.POS) }
                    )
                }
                ShopScreen.DUE_KHATA -> {
                    DueKhataScreen(
                        viewModel = viewModel
                    )
                }
                ShopScreen.EXPENSES -> {
                    ExpenseScreen(
                        viewModel = viewModel
                    )
                }
                ShopScreen.REPORTS -> {
                    ReportsScreen(
                        viewModel = viewModel
                    )
                }
                ShopScreen.SETTINGS -> {
                    SettingsScreen(
                        viewModel = viewModel,
                        onNavigateToAccounts = { navigateTo(ShopScreen.ACCOUNTS) },
                        onNavigateToReports = { navigateTo(ShopScreen.REPORTS) }
                    )
                }
                ShopScreen.TAILOR_KHATA -> {
                    TailorKhataScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    // Global Digital Cash Memo Dialog (if invoice generated)
    invoiceDetails?.let { invoice ->
        InvoiceDialog(
            invoice = invoice,
            currency = shopInfo.currency,
            language = language,
            onDismiss = { viewModel.clearCurrentInvoice() }
        )
    }

    // Quick Stock In Dialog for Dashboard shortcut
    if (showQuickStockInDialog) {
        if (products.isNotEmpty()) {
            StockInDialog(
                product = products.first(),
                allProducts = products,
                currency = shopInfo.currency,
                language = language,
                onDismiss = { showQuickStockInDialog = false },
                onConfirm = { targetProd, qty, buyP, sellP, note ->
                    viewModel.stockIn(targetProd.id, qty, buyP, sellP, note)
                    showQuickStockInDialog = false
                }
            )
        } else {
            AddEditProductDialog(
                product = null,
                currency = shopInfo.currency,
                language = language,
                savedCategories = customCategories,
                onDismiss = { showQuickStockInDialog = false },
                onSave = { newProd ->
                    viewModel.saveProduct(newProd)
                    showQuickStockInDialog = false
                }
            )
        }
    }

    // Quick Expense Dialog for Dashboard shortcut
    if (showQuickAddExpenseDialog) {
        AddExpenseDialog(
            currency = shopInfo.currency,
            language = language,
            categories = expenseCategories,
            onAddCategory = { newCat -> viewModel.addExpenseCategory(newCat) },
            onDeleteCategory = { cat -> viewModel.deleteExpenseCategory(cat) },
            onDismiss = { showQuickAddExpenseDialog = false },
            onSave = { title, category, amount, note ->
                viewModel.addExpense(title, category, amount, note)
                showQuickAddExpenseDialog = false
            }
        )
    }

    // App Permissions Dialog on install / launch
    if (showPermissionDialog) {
        AppPermissionDialog(
            language = language,
            onDismiss = { showPermissionDialog = false },
            onPermissionsResult = { granted ->
                showPermissionDialog = false
            }
        )
    }

    // Automatic App Update Dialog (if new version detected and not yet dismissed)
    if (isUpdateAvailable && !userDismissedUpdateDialog && appUpdateInfo != null) {
        AppUpdateDialog(
            updateInfo = appUpdateInfo,
            currentVersion = viewModel.currentAppVersion,
            language = language,
            onDismiss = { userDismissedUpdateDialog = true }
        )
    }

    // Automatic Admin Notice Dialog (if active broadcast notice and not yet dismissed)
    if (activeNotice != null && !userDismissedNoticeDialog) {
        AppNoticeDialog(
            notice = activeNotice!!,
            language = language,
            onDismiss = { userDismissedNoticeDialog = true }
        )
    }

    // Manual Notice Detail Dialog (when user taps on the top News / Notice Bar or Action Icon)
    if (showNoticeDetailsDialog != null) {
        AppNoticeDialog(
            notice = showNoticeDetailsDialog!!,
            language = language,
            onDismiss = { showNoticeDetailsDialog = null }
        )
    }

    // Admin Panel Dialog opened from top bar or news banner
    if (showAdminPanelFromTop) {
        AdminPanelDialog(
            viewModel = viewModel,
            onDismiss = { showAdminPanelFromTop = false }
        )
    }
}

@Composable
private fun TongBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    activeTint: Color,
    inactiveTint: Color,
    activePillBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) activePillBg else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeTint else inactiveTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) activeTint else inactiveTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

