package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "widgets")
data class WidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val specJson: String,
    val chatHistoryJson: String = "[]",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface WidgetDao {
    @Query("SELECT * FROM widgets ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeAll(): Flow<List<WidgetEntity>>

    @Query("SELECT * FROM widgets WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WidgetEntity?

    @Query("SELECT * FROM widgets ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<WidgetEntity>

    @Query("SELECT COUNT(*) FROM widgets")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WidgetEntity): Long

    @Update
    suspend fun update(entity: WidgetEntity)

    @Query("DELETE FROM widgets WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(entities = [WidgetEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun widgetDao(): WidgetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "widgetforge.db"
                ).build().also { INSTANCE = it }
            }
    }
}
