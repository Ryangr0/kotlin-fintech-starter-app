package com.ryangr0.fintechstarter.adapter.inbound.http

import com.ryangr0.fintechstarter.application.port.DomainEventPublisher
import com.ryangr0.fintechstarter.application.port.LedgerRepository
import com.ryangr0.fintechstarter.application.port.PaymentRepository
import com.ryangr0.fintechstarter.application.port.TransactionRunner
import com.ryangr0.fintechstarter.application.service.AuthorizePaymentHandler
import com.ryangr0.fintechstarter.application.service.GetPaymentQuery
import com.ryangr0.fintechstarter.domain.model.IdempotencyKey
import com.ryangr0.fintechstarter.domain.model.Payment
import com.ryangr0.fintechstarter.domain.model.PaymentId
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class PaymentControllerTest {
    private lateinit var repository: InMemoryPaymentRepository
    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        repository = InMemoryPaymentRepository()
        val clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC)
        val controller =
            PaymentController(
                authorizePayment =
                    AuthorizePaymentHandler(
                        payments = repository,
                        ledger = RecordingLedgerRepository(),
                        events = RecordingDomainEventPublisher(),
                        transactions =
                            object : TransactionRunner {
                                override fun <T> inTransaction(block: () -> T): T = block()
                            },
                        clock = clock,
                    ),
                getPayment = GetPaymentQuery(repository),
            )
        val validator = LocalValidatorFactoryBean().apply { afterPropertiesSet() }

        mockMvc =
            MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(ApiExceptionHandler())
                .setValidator(validator)
                .build()
    }

    @Test
    fun `creates a payment and exposes location`() {
        mockMvc
            .perform(
                post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", "demo-key-12345678")
                    .content(validCreatePaymentJson()),
            ).andExpect(status().isCreated)
            .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern("/payments/.+")))
            .andExpect(jsonPath("$.status").value("AUTHORIZED"))
            .andExpect(jsonPath("$.amount").value("10.00"))
            .andExpect(jsonPath("$.currency").value("EUR"))
    }

    @Test
    fun `replays duplicate payment for the same idempotency key`() {
        val idempotencyKey = "demo-key-12345678"

        mockMvc
            .perform(
                post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", idempotencyKey)
                    .content(validCreatePaymentJson()),
            ).andExpect(status().isCreated)

        mockMvc
            .perform(
                post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", idempotencyKey)
                    .content(validCreatePaymentJson()),
            ).andExpect(status().isOk)
            .andExpect(header().string("Idempotent-Replay", "true"))
            .andExpect(jsonPath("$.status").value("AUTHORIZED"))
    }

    @Test
    fun `returns bad request when idempotency key is missing`() {
        mockMvc
            .perform(
                post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(validCreatePaymentJson()),
            ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("bad_request"))
            .andExpect(jsonPath("$.message").value("Idempotency-Key header is required"))
    }

    @Test
    fun `returns validation details for malformed request body`() {
        mockMvc
            .perform(
                post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", "demo-key-12345678")
                    .content(
                        """
                        {
                          "debtorAccountId": "11111111-1111-1111-1111-111111111111",
                          "creditorAccountId": "22222222-2222-2222-2222-222222222222",
                          "amount": "0.00",
                          "currency": "eu"
                        }
                        """.trimIndent(),
                    ),
            ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("validation_failed"))
            .andExpect(jsonPath("$.details.amount").exists())
            .andExpect(jsonPath("$.details.currency").exists())
    }

    @Test
    fun `returns payment by id`() {
        val created = repository.insertAuthorized(idempotencyKey = IdempotencyKey("fetch-key-12345678"))

        mockMvc
            .perform(get("/payments/${created.id.value}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(created.id.value.toString()))
            .andExpect(jsonPath("$.status").value("AUTHORIZED"))
    }

    @Test
    fun `returns not found for unknown payment`() {
        mockMvc
            .perform(get("/payments/11111111-1111-1111-1111-111111111111"))
            .andExpect(status().isNotFound)
    }

    private fun validCreatePaymentJson(): String =
        """
        {
          "debtorAccountId": "11111111-1111-1111-1111-111111111111",
          "creditorAccountId": "22222222-2222-2222-2222-222222222222",
          "amount": "10.00",
          "currency": "EUR"
        }
        """.trimIndent()
}

private class InMemoryPaymentRepository : PaymentRepository {
    private val byId = linkedMapOf<PaymentId, Payment>()
    private val idempotency = linkedMapOf<IdempotencyKey, PaymentId>()

    override fun findById(id: PaymentId): Payment? = byId[id]

    override fun findByIdempotencyKey(idempotencyKey: IdempotencyKey): Payment? =
        idempotency[idempotencyKey]
            ?.let(byId::get)

    override fun insert(
        payment: Payment,
        idempotencyKey: IdempotencyKey,
    ): Payment {
        byId[payment.id] = payment
        idempotency[idempotencyKey] = payment.id
        return payment
    }

    override fun update(payment: Payment): Payment {
        byId[payment.id] = payment
        return payment
    }

    fun insertAuthorized(idempotencyKey: IdempotencyKey): Payment {
        val now = Instant.parse("2026-01-01T00:00:00Z")
        val requested =
            Payment.request(
                debtor =
                    com.ryangr0.fintechstarter.domain.model.AccountId
                        .parse("11111111-1111-1111-1111-111111111111"),
                creditor =
                    com.ryangr0.fintechstarter.domain.model.AccountId
                        .parse("22222222-2222-2222-2222-222222222222"),
                amount =
                    com.ryangr0.fintechstarter.domain.model.Money
                        .of("10.00", "EUR"),
                now = now,
            )
        val inserted = insert(requested, idempotencyKey)
        return update(inserted.authorize(now))
    }
}

private class RecordingLedgerRepository : LedgerRepository {
    override fun appendAuthorization(payment: Payment) = Unit
}

private class RecordingDomainEventPublisher : DomainEventPublisher {
    override fun publish(event: Any) = Unit
}
