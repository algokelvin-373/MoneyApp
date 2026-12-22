package com.kelvinht.moneyasset

enum class AssetCategory {
    BANK,
    CASH,
    WALLET,
    DEPOSIT,
    GOLD,
    INVESTMENT,
    OTHER,
}

enum class EntryType {
    OPENING,
    DEPOSIT,
    WITHDRAW,
    TRANSFER,
}

enum class Violation {
    NAME,
    AMOUNT,
    INSUFFICIENT,
    LIMIT,
    MISSING,
    SAME_ASSET,
}

class LedgerException(val violation: Violation) : IllegalArgumentException(violation.name)

object BalanceRules {
    const val MAX_TOTAL = 9_000_000_000_000_000L

    fun name(value: String): String {
        val trimmed = value.trim()
        if (trimmed.isEmpty() || trimmed.length > 60) throw LedgerException(Violation.NAME)
        return trimmed
    }

    fun parseAmount(
        value: String,
        allowZero: Boolean = false,
    ): Long {
        val trimmed = value.trim()
        val parsed = trimmed.takeIf { it.matches(Regex("[0-9]+")) }?.toLongOrNull()
        if (parsed == null) throw LedgerException(Violation.AMOUNT)
        return amount(parsed, allowZero)
    }

    fun amount(
        value: Long,
        allowZero: Boolean = false,
    ): Long {
        if (value < 0L || (!allowZero && value == 0L) || value > MAX_TOTAL) {
            throw LedgerException(Violation.AMOUNT)
        }
        return value
    }

    fun increase(
        balance: Long,
        value: Long,
    ): Long {
        amount(value, allowZero = true)
        if (balance < 0 || balance > MAX_TOTAL - value) throw LedgerException(Violation.LIMIT)
        return balance + value
    }

    fun decrease(
        balance: Long,
        value: Long,
    ): Long {
        amount(value)
        if (balance < value) throw LedgerException(Violation.INSUFFICIENT)
        return balance - value
    }
}
