package com.ryangr0.fintechstarter.client.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ryangr0.fintechstarter.client.api.PaymentResponse
import com.ryangr0.fintechstarter.client.platform.platformName

@Composable
fun App(viewModel: ClientAppViewModel = viewModel { ClientAppViewModel() }) {
    val uiState by viewModel.uiState.collectAsState()

    FintechConsole(
        uiState = uiState,
        actions = ClientUiActions(
            updateBaseUrl = viewModel::updateBaseUrl,
            updateDebtorAccountId = viewModel::updateDebtorAccountId,
            updateCreditorAccountId = viewModel::updateCreditorAccountId,
            updateAmount = viewModel::updateAmount,
            updateCurrency = viewModel::updateCurrency,
            updateIdempotencyKey = viewModel::updateIdempotencyKey,
            updatePaymentId = viewModel::updatePaymentId,
            refreshIdempotencyKey = viewModel::refreshIdempotencyKey,
            useDesktopLocalBaseUrl = viewModel::useDesktopLocalBaseUrl,
            useAndroidEmulatorBaseUrl = viewModel::useAndroidEmulatorBaseUrl,
            useLanBaseUrl = viewModel::useLanBaseUrl,
            checkHealth = viewModel::checkHealth,
            createPayment = viewModel::createPayment,
            fetchPayment = viewModel::fetchPayment,
        ),
    )
}

@Composable
private fun FintechConsole(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    var selectedSection by rememberSaveable { mutableStateOf(DashboardSection.Overview) }

    MaterialTheme(
        colorScheme = fintechColorScheme,
        typography = fintechTypography,
    ) {
        Scaffold(
            topBar = { FintechTopAppBar(uiState = uiState) },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                val expandedLayout = maxWidth >= 1080.dp

                if (expandedLayout) {
                    ExpandedDashboard(
                        uiState = uiState,
                        actions = actions,
                    )
                } else {
                    CompactDashboard(
                        uiState = uiState,
                        actions = actions,
                        selectedSection = selectedSection,
                        onSectionSelected = { selectedSection = it },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FintechTopAppBar(uiState: ClientUiState) {
    TopAppBar(
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Fintech Operations Console",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Material 3 client on ${platformName()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        actions = {
            StatusBadge(
                label = if (uiState.isBusy) "Running" else "Ready",
                active = uiState.isBusy,
            )
        },
    )
}

@Composable
private fun ExpandedDashboard(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1.08f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                SummaryCard(
                    uiState = uiState,
                    actions = actions,
                )
            }
            item {
                ConnectionCard(
                    uiState = uiState,
                    actions = actions,
                )
            }
            item {
                RequestEditorCard(
                    uiState = uiState,
                    actions = actions,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(0.92f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item { SnapshotCard(uiState = uiState) }
            item { ActivityCard(uiState = uiState) }
        }
    }
}

@Composable
private fun CompactDashboard(
    uiState: ClientUiState,
    actions: ClientUiActions,
    selectedSection: DashboardSection,
    onSectionSelected: (DashboardSection) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            SummaryCard(
                uiState = uiState,
                actions = actions,
            )
        }
        item {
            SectionSelectorRow(
                selectedSection = selectedSection,
                onSectionSelected = onSectionSelected,
            )
        }
        when (selectedSection) {
            DashboardSection.Overview -> overviewItems(uiState = uiState, actions = actions)
            DashboardSection.Request -> requestItems(uiState = uiState, actions = actions)
            DashboardSection.Activity -> activityItems(uiState = uiState)
        }
    }
}

private fun LazyListScope.overviewItems(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    item {
        ConnectionCard(
            uiState = uiState,
            actions = actions,
        )
    }
    item { SnapshotCard(uiState = uiState) }
}

private fun LazyListScope.requestItems(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    item {
        ConnectionCard(
            uiState = uiState,
            actions = actions,
        )
    }
    item {
        RequestEditorCard(
            uiState = uiState,
            actions = actions,
        )
    }
}

private fun LazyListScope.activityItems(uiState: ClientUiState) {
    item { SnapshotCard(uiState = uiState) }
    item { ActivityCard(uiState = uiState) }
}

@Composable
private fun SummaryCard(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Payment orchestration",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Run health checks, create authorizations, and inspect the latest payment state from a shared Material 3 control surface.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            MetricGrid(
                uiState = uiState,
                modifier = Modifier.fillMaxWidth(),
            )

            if (uiState.isBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            ActionButtons(
                uiState = uiState,
                actions = actions,
            )
        }
    }
}

@Composable
private fun MetricGrid(
    uiState: ClientUiState,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val wideMetrics = maxWidth >= 720.dp

        if (wideMetrics) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MetricCard(
                        label = "Status",
                        value = if (uiState.isBusy) "Executing" else "Standing by",
                        supporting = "Shared ViewModel request pipeline",
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        label = "Target",
                        value = targetModeLabel(uiState.baseUrl),
                        supporting = uiState.baseUrl,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MetricCard(
                        label = "Latest payment",
                        value = uiState.lastPayment?.status ?: "No snapshot",
                        supporting = uiState.lastPayment?.id?.take(12) ?: "Authorize or fetch to populate",
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        label = "Activity log",
                        value = uiState.logEntries.size.toString(),
                        supporting = "Latest 30 events retained",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    label = "Status",
                    value = if (uiState.isBusy) "Executing" else "Standing by",
                    supporting = "Shared ViewModel request pipeline",
                )
                MetricCard(
                    label = "Target",
                    value = targetModeLabel(uiState.baseUrl),
                    supporting = uiState.baseUrl,
                )
                MetricCard(
                    label = "Latest payment",
                    value = uiState.lastPayment?.status ?: "No snapshot",
                    supporting = uiState.lastPayment?.id?.take(12) ?: "Authorize or fetch to populate",
                )
                MetricCard(
                    label = "Activity log",
                    value = uiState.logEntries.size.toString(),
                    supporting = "Latest 30 events retained",
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    supporting: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ActionButtons(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val wideButtons = maxWidth >= 720.dp

        if (wideButtons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = actions.checkHealth,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Health")
                }
                Button(
                    onClick = actions.createPayment,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Authorize")
                }
                FilledTonalButton(
                    onClick = actions.fetchPayment,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Fetch")
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = actions.checkHealth,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Health")
                }
                Button(
                    onClick = actions.createPayment,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Authorize")
                }
                FilledTonalButton(
                    onClick = actions.fetchPayment,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Fetch")
                }
            }
        }
    }
}

@Composable
private fun SectionSelectorRow(
    selectedSection: DashboardSection,
    onSectionSelected: (DashboardSection) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DashboardSection.entries.forEach { section ->
            FilterChip(
                selected = selectedSection == section,
                onClick = { onSectionSelected(section) },
                label = { Text(section.label) },
            )
        }
    }
}

@Composable
private fun ConnectionCard(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "Connection",
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = uiState.baseUrl,
                onValueChange = actions.updateBaseUrl,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Backend base URL") },
                supportingText = {
                    Text("Use 10.0.2.2 for the Android emulator, localhost for desktop or adb reverse, and a LAN IP for Wi-Fi device testing.")
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterChip(
                    selected = "10.0.2.2" in uiState.baseUrl,
                    onClick = actions.useAndroidEmulatorBaseUrl,
                    label = { Text("Emulator") },
                )
                FilterChip(
                    selected = "localhost" in uiState.baseUrl || "127.0.0.1" in uiState.baseUrl,
                    onClick = actions.useDesktopLocalBaseUrl,
                    label = { Text("USB reverse") },
                )
                FilterChip(
                    selected = !uiState.baseUrl.contains("10.0.2.2") &&
                        !uiState.baseUrl.contains("localhost") &&
                        !uiState.baseUrl.contains("127.0.0.1"),
                    onClick = actions.useLanBaseUrl,
                    label = { Text("LAN") },
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = "Keep the target visible and explicit. It reduces avoidable mistakes when switching between desktop, emulator, and physical-device testing.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RequestEditorCard(
    uiState: ClientUiState,
    actions: ClientUiActions,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Payment request",
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = uiState.debtorAccountId,
                onValueChange = actions.updateDebtorAccountId,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Debtor account ID") },
            )

            OutlinedTextField(
                value = uiState.creditorAccountId,
                onValueChange = actions.updateCreditorAccountId,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Creditor account ID") },
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wideMoneyRow = maxWidth >= 620.dp

                if (wideMoneyRow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            value = uiState.amount,
                            onValueChange = actions.updateAmount,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("Amount") },
                            supportingText = { Text("Decimal amount greater than zero") },
                        )
                        OutlinedTextField(
                            value = uiState.currency,
                            onValueChange = actions.updateCurrency,
                            modifier = Modifier.width(140.dp),
                            singleLine = true,
                            label = { Text("Currency") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            supportingText = { Text("ISO 4217") },
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = uiState.amount,
                            onValueChange = actions.updateAmount,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Amount") },
                            supportingText = { Text("Decimal amount greater than zero") },
                        )
                        OutlinedTextField(
                            value = uiState.currency,
                            onValueChange = actions.updateCurrency,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Currency") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            supportingText = { Text("ISO 4217") },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.idempotencyKey,
                onValueChange = actions.updateIdempotencyKey,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Idempotency key") },
                supportingText = { Text("Reuse the same key only when you intend replay-safe create semantics") },
                trailingIcon = {
                    TextButton(onClick = actions.refreshIdempotencyKey) {
                        Text("Refresh")
                    }
                },
            )

            OutlinedTextField(
                value = uiState.paymentId,
                onValueChange = actions.updatePaymentId,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Payment ID") },
                supportingText = { Text("Used by the fetch action") },
            )
        }
    }
}

@Composable
private fun SnapshotCard(uiState: ClientUiState) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Latest payment snapshot",
                style = MaterialTheme.typography.headlineSmall,
            )

            AnimatedContent(targetState = uiState.lastPayment, label = "payment-snapshot") { payment ->
                if (payment == null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(
                            text = "No payment response has been captured yet. Run authorize or fetch to populate this panel.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SnapshotField(label = "Payment ID", value = payment.id, monospace = true)
                        SnapshotField(label = "Status", value = payment.status)
                        SnapshotField(label = "Debtor", value = payment.debtorAccountId, monospace = true)
                        SnapshotField(label = "Creditor", value = payment.creditorAccountId, monospace = true)
                        SnapshotField(label = "Amount", value = "${payment.amount} ${payment.currency}")
                        SnapshotField(label = "Created", value = payment.createdAt, monospace = true)
                        SnapshotField(label = "Updated", value = payment.updatedAt, monospace = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotField(
    label: String,
    value: String,
    monospace: Boolean = false,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            )
        }
    }
}

@Composable
private fun ActivityCard(uiState: ClientUiState) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Recent activity",
                style = MaterialTheme.typography.headlineSmall,
            )

            if (uiState.logEntries.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = "No activity yet. Start with Health, Authorize, or Fetch to seed the timeline.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                uiState.logEntries.forEachIndexed { index, entry ->
                    ActivityRow(entry = entry)
                    if (index != uiState.logEntries.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRow(entry: LogEntry) {
    ListItem(
        headlineContent = {
            Text(
                text = entry.detail,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        overlineContent = {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        trailingContent = {
            StatusBadge(
                label = entry.tone.name,
                active = entry.tone == LogTone.Success,
                error = entry.tone == LogTone.Failure,
            )
        },
    )
}

@Composable
private fun StatusBadge(
    label: String,
    active: Boolean,
    error: Boolean = false,
) {
    val containerColor = when {
        error -> MaterialTheme.colorScheme.errorContainer
        active -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        error -> MaterialTheme.colorScheme.onErrorContainer
        active -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier.size(8.dp),
                color = contentColor,
                shape = CircleShape,
            ) {}
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

private fun targetModeLabel(baseUrl: String): String = when {
    "10.0.2.2" in baseUrl -> "Emulator"
    "localhost" in baseUrl || "127.0.0.1" in baseUrl -> "Localhost"
    else -> "LAN or remote"
}

private enum class DashboardSection(val label: String) {
    Overview("Overview"),
    Request("Request"),
    Activity("Activity"),
}

private data class ClientUiActions(
    val updateBaseUrl: (String) -> Unit = {},
    val updateDebtorAccountId: (String) -> Unit = {},
    val updateCreditorAccountId: (String) -> Unit = {},
    val updateAmount: (String) -> Unit = {},
    val updateCurrency: (String) -> Unit = {},
    val updateIdempotencyKey: (String) -> Unit = {},
    val updatePaymentId: (String) -> Unit = {},
    val refreshIdempotencyKey: () -> Unit = {},
    val useDesktopLocalBaseUrl: () -> Unit = {},
    val useAndroidEmulatorBaseUrl: () -> Unit = {},
    val useLanBaseUrl: () -> Unit = {},
    val checkHealth: () -> Unit = {},
    val createPayment: () -> Unit = {},
    val fetchPayment: () -> Unit = {},
)

private val fintechColorScheme = lightColorScheme(
    primary = Color(0xFF0057D8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E2FF),
    onPrimaryContainer = Color(0xFF001944),
    secondary = Color(0xFF5A5D72),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE1F9),
    onSecondaryContainer = Color(0xFF171B2C),
    tertiary = Color(0xFF02677D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB3EBFF),
    onTertiaryContainer = Color(0xFF001F27),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color.White,
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF7F9FC),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFE0E2EC),
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C6CF),
)

private val fintechTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
    ),
    labelMedium = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
    ),
)

@Preview
@Composable
private fun AppPreview() {
    FintechConsole(
        uiState = ClientUiState(
            lastPayment = PaymentResponse(
                id = "944a24bd-15cd-42b2-b7be-fd08a34a123c",
                debtorAccountId = "11111111-1111-1111-1111-111111111111",
                creditorAccountId = "22222222-2222-2222-2222-222222222222",
                amount = "10.00",
                currency = "EUR",
                status = "AUTHORIZED",
                createdAt = "2026-05-14T22:58:35Z",
                updatedAt = "2026-05-14T22:58:35Z",
            ),
            paymentId = "944a24bd-15cd-42b2-b7be-fd08a34a123c",
            logEntries = listOf(
                LogEntry(
                    title = "Creating payment",
                    detail = "HTTP 201 | AUTHORIZED | 10.00 EUR",
                    tone = LogTone.Success,
                ),
                LogEntry(
                    title = "Connection preset",
                    detail = "Using localhost. Best for desktop or Android over adb reverse.",
                    tone = LogTone.Neutral,
                ),
            ),
        ),
        actions = ClientUiActions(),
    )
}
