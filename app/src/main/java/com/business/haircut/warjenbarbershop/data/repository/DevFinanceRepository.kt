package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.model.LedgerTransaction
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DevFinanceRepository(
    private val sqlApiClient: SqlApiClient? = null
) : FinanceRepository {

    private val _transactions = MutableStateFlow<List<LedgerTransaction>>(emptyList())
    override val transactions: StateFlow<List<LedgerTransaction>> = _transactions.asStateFlow()

    private val _availableBalance = MutableStateFlow(0.0)
    override val availableBalance: StateFlow<Double> = _availableBalance.asStateFlow()

    override suspend fun logTransaction(
        barberId: String,
        grossAmount: Double,
        tipAmount: Double,
        method: PaymentMethod
    ) {
        val loggedAt = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        _transactions.update { current ->
            current + LedgerTransaction("tx-${current.size + 1}", barberId, grossAmount, tipAmount, method, loggedAt)
        }
        _availableBalance.update { it + grossAmount + tipAmount }
        sqlApiClient?.insertLedgerTransaction(barberId, grossAmount, tipAmount, method)
    }

    override suspend fun dispatchPayout(destination: String): Result<Double> {
        val dispatched = _availableBalance.value
        _availableBalance.value = 0.0
        return Result.success(dispatched)
    }

    override fun clearCache() {
        _transactions.value = emptyList()
        _availableBalance.value = 0.0
    }
}
