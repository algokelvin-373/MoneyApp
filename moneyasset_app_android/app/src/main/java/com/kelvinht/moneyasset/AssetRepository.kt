package com.kelvinht.moneyasset

import androidx.room.withTransaction

data class AssetSnapshot(
    val assets: List<Asset>,
    val total: Long,
    val entries: List<LedgerEntry>,
)

class AssetRepository(private val database: AssetDatabase) {
    private val dao = database.dao()

    suspend fun snapshot(): AssetSnapshot =
        database.withTransaction {
            AssetSnapshot(dao.assets(), dao.total(), dao.recentEntries())
        }

    suspend fun add(
        name: String,
        category: AssetCategory,
        opening: Long,
    ): Long =
        database.withTransaction {
            val validName = BalanceRules.name(name)
            BalanceRules.amount(opening, allowZero = true)
            BalanceRules.increase(dao.total(), opening)
            val id = dao.insertAsset(Asset(name = validName, category = category.name, balance = opening))
            record(id, EntryType.OPENING, opening)
            id
        }

    suspend fun deposit(
        id: Long,
        amount: Long,
    ) {
        database.withTransaction {
            BalanceRules.amount(amount)
            val asset = requireAsset(id)
            BalanceRules.increase(dao.total(), amount)
            dao.updateAsset(asset.copy(balance = BalanceRules.increase(asset.balance, amount)))
            record(id, EntryType.DEPOSIT, amount)
        }
    }

    suspend fun withdraw(
        id: Long,
        amount: Long,
    ) {
        database.withTransaction {
            val asset = requireAsset(id)
            dao.updateAsset(asset.copy(balance = BalanceRules.decrease(asset.balance, amount)))
            record(id, EntryType.WITHDRAW, amount)
        }
    }

    suspend fun transfer(
        from: Long,
        to: Long,
        amount: Long,
    ) {
        database.withTransaction {
            if (from == to) throw LedgerException(Violation.SAME_ASSET)
            val source = requireAsset(from)
            val target = requireAsset(to)
            val sourceBalance = BalanceRules.decrease(source.balance, amount)
            val targetBalance = BalanceRules.increase(target.balance, amount)
            dao.updateAsset(source.copy(balance = sourceBalance))
            dao.updateAsset(target.copy(balance = targetBalance))
            record(from, EntryType.TRANSFER, amount, to)
        }
    }

    private suspend fun requireAsset(id: Long): Asset = dao.asset(id) ?: throw LedgerException(Violation.MISSING)

    private suspend fun record(
        id: Long,
        type: EntryType,
        amount: Long,
        target: Long? = null,
    ) {
        dao.insertEntry(
            LedgerEntry(
                assetId = id,
                targetId = target,
                type = type.name,
                amount = amount,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}
