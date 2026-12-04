package com.veya.app.ui.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.share.ParsedShareReceipt
import com.veya.app.data.share.ShareIntake
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

data class ShareConfirmUiState(
    val amountDigits: String = "",
    val payee: String = "",
    val date: LocalDate = LocalDate.now(),
    val upiReference: String? = null,
    val accounts: List<AccountEntity> = emptyList(),
    val accountId: String? = null,
    val canSave: Boolean = false,
    val saved: Boolean = false,
)

@HiltViewModel
class ShareConfirmViewModel @Inject constructor(
    private val shareIntake: ShareIntake,
    private val transactionDao: TransactionDao,
    accountDao: AccountDao,
) : ViewModel() {

    private val form = MutableStateFlow(Form())
    private val saved = MutableStateFlow(false)

    private data class Form(
        val amountDigits: String = "",
        val payee: String = "",
        val date: LocalDate = LocalDate.now(),
        val upiReference: String? = null,
        val accountId: String? = null,
        val seeded: Boolean = false,
    )

    init {
        shareIntake.pending.value?.let { seed(it) }
    }

    val state = combine(
        form,
        saved,
        accountDao.observeAll(),
    ) { current, isSaved, accounts ->
        val accountId = current.accountId ?: accounts.firstOrNull()?.id
        val amount = current.amountDigits.toBigDecimalOrNull()
        ShareConfirmUiState(
            amountDigits = current.amountDigits,
            payee = current.payee,
            date = current.date,
            upiReference = current.upiReference,
            accounts = accounts,
            accountId = accountId,
            canSave = amount != null &&
                amount.signum() > 0 &&
                current.payee.isNotBlank() &&
                accountId != null,
            saved = isSaved,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShareConfirmUiState())

    fun seedFromIntake() {
        shareIntake.consume()?.let { seed(it) }
    }

    private fun seed(parsed: ParsedShareReceipt) {
        form.value = Form(
            amountDigits = parsed.amount?.setScale(2, RoundingMode.HALF_UP)?.toPlainString().orEmpty(),
            payee = parsed.payee.orEmpty(),
            date = parsed.date ?: LocalDate.now(),
            upiReference = parsed.upiReference,
            seeded = true,
        )
    }

    fun setAmount(v: String) = form.update {
        it.copy(amountDigits = v.filter { ch -> ch.isDigit() || ch == '.' })
    }

    fun setPayee(v: String) = form.update { it.copy(payee = v) }
    fun setAccount(id: String) = form.update { it.copy(accountId = id) }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val current = form.value
            val amount = current.amountDigits.toBigDecimalOrNull()?.setScale(2, RoundingMode.HALF_UP)
                ?: return@launch
            val accountId = current.accountId ?: return@launch
            if (current.payee.isBlank()) return@launch
            val now = Instant.now()
            val id = UUID.randomUUID().toString()
            val merchant = current.payee.trim()
            val ref = current.upiReference
            transactionDao.upsert(
                TransactionEntity(
                    id = id,
                    accountId = accountId,
                    date = current.date,
                    amount = amount,
                    direction = TxDirection.Debit,
                    rawNarration = merchant,
                    cleanMerchant = merchant,
                    source = TxSource.Share,
                    reference = ref,
                    referenceNamespace = ref?.let { "upi" },
                    dedupeHash = "share|$accountId|${current.date}|$amount|$merchant|${ref.orEmpty()}|$id",
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            shareIntake.clear()
            saved.value = true
            onSaved()
        }
    }

    fun dismiss() {
        shareIntake.clear()
    }
}
