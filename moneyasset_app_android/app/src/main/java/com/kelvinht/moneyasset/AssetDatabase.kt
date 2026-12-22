package com.kelvinht.moneyasset

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update

@Entity(tableName = "assets")
data class Asset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val balance: Long,
)

@Entity(
    tableName = "ledger",
    foreignKeys = [
        ForeignKey(entity = Asset::class, parentColumns = ["id"], childColumns = ["assetId"]),
        ForeignKey(entity = Asset::class, parentColumns = ["id"], childColumns = ["targetId"]),
    ],
    indices = [Index("assetId"), Index("targetId")],
)
data class LedgerEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: Long,
    val targetId: Long? = null,
    val type: String,
    val amount: Long,
    val createdAt: Long,
)

@Dao
interface AssetDao {
    @Query("SELECT * FROM assets ORDER BY id")
    suspend fun assets(): List<Asset>

    @Query("SELECT * FROM assets WHERE id = :id")
    suspend fun asset(id: Long): Asset?

    @Query("SELECT COALESCE(SUM(balance), 0) FROM assets")
    suspend fun total(): Long

    @Query("SELECT * FROM ledger ORDER BY id DESC LIMIT 20")
    suspend fun recentEntries(): List<LedgerEntry>

    @Insert
    suspend fun insertAsset(asset: Asset): Long

    @Update
    suspend fun updateAsset(asset: Asset)

    @Insert
    suspend fun insertEntry(entry: LedgerEntry)
}

@Database(entities = [Asset::class, LedgerEntry::class], version = 1, exportSchema = false)
abstract class AssetDatabase : RoomDatabase() {
    abstract fun dao(): AssetDao

    companion object {
        @Volatile
        private var instance: AssetDatabase? = null

        fun get(context: Context): AssetDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AssetDatabase::class.java,
                    "moneyasset.db",
                ).build().also { instance = it }
            }
    }
}
