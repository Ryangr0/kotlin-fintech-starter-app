package com.ryangr0.fintechstarter.client.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ryangr0.fintechstarter.client.platform.platformName
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun App(viewModel: ClientAppViewModel = viewModel { ClientAppViewModel() }) {
    val uiState by viewModel.uiState.collectAsState()

    MaterialTheme(
        colorScheme = fintechColorScheme,
        typography = MaterialTheme.typography,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF7F2E8),
                                Color(0xFFF1E0C6),
                                Color(0xFFD8E2DC),
                            ),
                        ),
                    ),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(20.dp),
                ) {
                    val isWide = maxWidth >= 960.dp

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = "Fintech Starter Client",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Compose Multiplatform workbench for ${platformName()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                        )

                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                ControlPanel(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    modifier = Modifier.weight(1.1f),
                                )
                                InsightsPanel(
                                    uiState = uiState,
                                    modifier = Modifier.weight(0.9f),
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                ControlPanel(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                InsightsPanel(
                                    uiState = uiState,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlPanel(
    uiState: ClientUiState,
    viewModel: ClientAppViewModel,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
        shape = RoundedCornerShape(28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                eyebrow = "Workbench",
                title = "Exercise the payment API from one shared client",
            )
            OutlinedTextField(
                value = uiState.baseUrl,
                onValueChange = viewModel::updateBaseUrl,
                label = { Text("Backend base URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = uiState.debtorAccountId,
                onValueChange = viewModel::updateDebtorAccountId,
                label = { Text("Debtor account ID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = uiState.creditorAccountId,
                onValueChange = viewModel::updateCreditorAccountId,
                label = { Text("Creditor account ID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = uiState.amount,
                    onValueChange = viewModel::updateAmount,
                    label = { Text("Amount") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = uiState.currency,
                    onValueChange = viewModel::updateCurrency,
                    label = { Text("Currency") },
                    modifier = Modifier.width(140.dp),
                    singleLine = true,
                )
            }
            OutlinedTextField(
                value = uiState.idempotencyKey,
                onValueChange = viewModel::updateIdempotencyKey,
                label = { Text("Idempotency key") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    TextButton(onClick = viewModel::refreshIdempotencyKey) {
                        Text("Regenerate")
                    }
                },
            )
            OutlinedTextField(
                value = uiState.paymentId,
                onValueChange = viewModel::updatePaymentId,
                label = { Text("Payment ID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = viewModel::checkHealth,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Check backend health")
                }
                Button(
                    onClick = viewModel::createPayment,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Create payment")
                }
                Button(
                    onClick = viewModel::fetchPayment,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Fetch payment")
                }
            }
        }
    }
}

@Composable
private fun InsightsPanel(
    uiState: ClientUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12343B)),
            shape = RoundedCornerShape(28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (uiState.isBusy) "Request in flight" else "Ready",
                    color = Color(0xFFFFE8B6),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = uiState.lastPayment?.let { payment ->
                        "Latest payment ${payment.id.take(8)}... is ${payment.status}."
                    } ?: "No payment snapshot yet. Create or fetch a payment to populate this panel.",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "The same shared Compose screen runs on desktop and Android. Base URLs default per platform so desktop uses localhost while Android points to the emulator bridge.",
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        uiState.lastPayment?.let { payment ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(28.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(
                        eyebrow = "Snapshot",
                        title = "Last payment payload",
                    )
                    KeyValueRow("ID", payment.id)
                    KeyValueRow("Status", payment.status)
                    KeyValueRow("Debtor", payment.debtorAccountId)
                    KeyValueRow("Creditor", payment.creditorAccountId)
                    KeyValueRow("Amount", "${payment.amount} ${payment.currency}")
                    KeyValueRow("Created", payment.createdAt)
                    KeyValueRow("Updated", payment.updatedAt)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
            shape = RoundedCornerShape(28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SectionHeader(
                    eyebrow = "Response log",
                    title = "Recent client activity",
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.logEntries.isEmpty()) {
                        item {
                            Text(
                                text = "No activity yet. Start with a health check or create a payment.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        items(uiState.logEntries) { entry ->
                            LogEntryCard(entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    eyebrow: String,
    title: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun KeyValueRow(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = FontFamily.Monospace,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LogEntryCard(entry: LogEntry) {
    val accent = when (entry.tone) {
        LogTone.Neutral -> Color(0xFF355C7D)
        LogTone.Success -> Color(0xFF2A9D8F)
        LogTone.Failure -> Color(0xFFC44536)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = entry.detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private val fintechColorScheme = MaterialTheme.colorScheme.copy(
    primary = Color(0xFF0F766E),
    secondary = Color(0xFF7C5C2B),
    tertiary = Color(0xFF355C7D),
    surface = Color(0xFFFFFBF5),
    background = Color(0xFFF7F2E8),
)

@Preview
@Composable
private fun AppPreview() {
    App(viewModel = ClientAppViewModel())
}