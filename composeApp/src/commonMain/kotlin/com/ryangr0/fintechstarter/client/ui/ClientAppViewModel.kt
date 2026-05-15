package com.ryangr0.fintechstarter.client.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ryangr0.fintechstarter.client.api.ApiCallResult
import com.ryangr0.fintechstarter.client.api.CreatePaymentRequest
import com.ryangr0.fintechstarter.client.api.PaymentResponse
import com.ryangr0.fintechstarter.client.api.PaymentsApiClient
import com.ryangr0.fintechstarter.client.platform.defaultBaseUrl
import com.ryangr0.fintechstarter.client.platform.newIdempotencyKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClientUiState(
    val baseUrl: String = defaultBaseUrl(),
    val debtorAccountId: String = "11111111-1111-1111-1111-111111111111",
    val creditorAccountId: String = "22222222-2222-2222-2222-222222222222",
    val amount: String = "10.00",
    val currency: String = "EUR",
    val idempotencyKey: String = newIdempotencyKey(),
    val paymentId: String = "",
    val lastPayment: PaymentResponse? = null,
    val logEntries: List<LogEntry> = emptyList(),
    val isBusy: Boolean = false,
)

data class LogEntry(
    val title: String,
    val detail: String,
    val tone: LogTone,
)

enum class LogTone {
    Neutral,
    Success,
    Failure,
}

class ClientAppViewModel(
    private val clientFactory: (String) -> PaymentsApiClient = ::PaymentsApiClient,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ClientUiState())
    val uiState = _uiState.asStateFlow()

    fun updateBaseUrl(value: String) = mutate { copy(baseUrl = value) }

    fun updateDebtorAccountId(value: String) = mutate { copy(debtorAccountId = value) }

    fun updateCreditorAccountId(value: String) = mutate { copy(creditorAccountId = value) }

    fun updateAmount(value: String) = mutate { copy(amount = value) }

    fun updateCurrency(value: String) = mutate { copy(currency = value.uppercase()) }

    fun updateIdempotencyKey(value: String) = mutate { copy(idempotencyKey = value) }

    fun updatePaymentId(value: String) = mutate { copy(paymentId = value) }

    fun refreshIdempotencyKey() = mutate { copy(idempotencyKey = newIdempotencyKey()) }

    fun useDesktopLocalBaseUrl() = applyBaseUrlPreset(
        url = "http://localhost:8080",
        detail = "Using localhost. Best for desktop or Android over adb reverse.",
    )

    fun useAndroidEmulatorBaseUrl() = applyBaseUrlPreset(
        url = "http://10.0.2.2:8080",
        detail = "Using the Android emulator bridge at 10.0.2.2.",
    )

    fun useLanBaseUrl() = applyBaseUrlPreset(
        url = "http://192.168.1.10:8080",
        detail = "Using a sample LAN address. Replace it with this workstation's real IP when testing over Wi-Fi.",
    )

    fun checkHealth() {
        submit("Checking backend health") { client ->
            client.health()
        }
    }

    fun createPayment() {
        submit("Creating payment") { client ->
            client.createPayment(
                request = CreatePaymentRequest(
                    debtorAccountId = _uiState.value.debtorAccountId,
                    creditorAccountId = _uiState.value.creditorAccountId,
                    amount = _uiState.value.amount,
                    currency = _uiState.value.currency,
                ),
                idempotencyKey = _uiState.value.idempotencyKey,
            )
        }
    }

    fun fetchPayment() {
        submit("Fetching payment") { client ->
            client.getPayment(_uiState.value.paymentId)
        }
    }

    private fun applyBaseUrlPreset(
        url: String,
        detail: String,
    ) {
        mutate { copy(baseUrl = url) }
        appendLog(
            title = "Connection preset",
            detail = detail,
            tone = LogTone.Neutral,
        )
    }

    private fun submit(
        title: String,
        operation: suspend (PaymentsApiClient) -> ApiCallResult<*>,
    ) {
        if (_uiState.value.isBusy) {
            return
        }

        appendLog(
            title = title,
            detail = "Request started",
            tone = LogTone.Neutral,
        )
        mutate { copy(isBusy = true) }

        viewModelScope.launch {
            val baseUrl = _uiState.value.baseUrl.trim()
            val result = try {
                operation(clientFactory(baseUrl))
            } catch (throwable: Throwable) {
                ApiCallResult.Failure(
                    message = throwable.message ?: "Unexpected client failure.",
                    cause = throwable,
                )
            }

            renderResult(title, result)
            mutate { copy(isBusy = false) }
        }
    }

    private fun renderResult(
        title: String,
        result: ApiCallResult<*>,
    ) {
        when (result) {
            is ApiCallResult.Success<*> -> renderSuccess(title, result)
            is ApiCallResult.Failure -> renderFailure(title, result)
        }
    }

    private fun renderSuccess(
        title: String,
        result: ApiCallResult.Success<*>,
    ) {
        val replay = result.headers["idempotent-replay"]?.firstOrNull()
        when (val value = result.value) {
            is PaymentResponse -> {
                mutate {
                    copy(
                        lastPayment = value,
                        paymentId = value.id,
                    )
                }
                appendLog(
                    title = title,
                    detail = buildString {
                        append("HTTP ${result.statusCode} | ${value.status} | ${value.amount} ${value.currency}")
                        if (replay != null) {
                            append(" | replay=$replay")
                        }
                    },
                    tone = LogTone.Success,
                )
            }

            is String -> appendLog(
                title = title,
                detail = "HTTP ${result.statusCode} | $value",
                tone = LogTone.Success,
            )

            else -> appendLog(
                title = title,
                detail = "HTTP ${result.statusCode}",
                tone = LogTone.Success,
            )
        }
    }

    private fun renderFailure(
        title: String,
        result: ApiCallResult.Failure,
    ) {
        val detail = buildString {
            append(result.message)
            if (result.statusCode != null) {
                append(" | HTTP ${result.statusCode}")
            }
            if (result.errorCode != null) {
                append(" | ${result.errorCode}")
            }
            if (result.details.isNotEmpty()) {
                append(" | ")
                append(
                    result.details.entries.joinToString { entry ->
                        "${entry.key}: ${entry.value}"
                    },
                )
            }
        }

        appendLog(
            title = title,
            detail = detail,
            tone = LogTone.Failure,
        )
    }

    private fun appendLog(
        title: String,
        detail: String,
        tone: LogTone,
    ) {
        mutate {
            val updatedEntries = (listOf(LogEntry(title = title, detail = detail, tone = tone)) + logEntries)
                .take(30)
            copy(logEntries = updatedEntries)
        }
    }

    private fun mutate(transform: ClientUiState.() -> ClientUiState) {
        _uiState.update { currentState ->
            currentState.transform()
        }
    }
}
