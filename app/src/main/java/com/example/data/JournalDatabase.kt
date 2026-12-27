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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

@Entity(tableName = "daily_entries")
data class DailyEntryEntity(
    @PrimaryKey val date: String,
    val loaQJson: String,
    val loaJournal: String,
    val loaTouched: Boolean,
    val fearWhat: String,
    val fearReality: String,
    val fearAvoid: String,
    val fearUncomf: String,
    val fearWorry: String,
    val fearRating: Int,
    val fearFaced: String,
    val fearTouched: Boolean,
    val mindQJson: String,
    val mindRating: Int,
    val mindTouched: Boolean,
    val learningsJson: String,
    val achievementsJson: String,
    val learnSkill: String,
    val learnTask: String,
    val learnBig: String,
    val learnMistakeLesson: String,
    val learnGoal: String,
    val grat1: String,
    val grat2: String,
    val grat3: String,
    val gratPerson: String,
    val gratGranted: String,
    val gratMoment: String,
    val gratWhy: String,
    val diaryHow: String,
    val diaryBest: String,
    val diarySelf: String,
    val diaryIntent: String,
    val diaryFree: String,
    val diaryUpdatedAt: String,
)

private fun encodeIntList(list: List<Int>): String = JSONArray(list).toString()
private fun decodeIntList(json: String, expectedSize: Int, defaultVal: Int = 5): List<Int> {
    return try {
        val arr = JSONArray(json)
        List(expectedSize) { i -> if (i < arr.length()) arr.optInt(i, defaultVal).coerceIn(1, 10) else defaultVal }
    } catch (_: Exception) {
        List(expectedSize) { defaultVal }
    }
}

private fun encodeStringList(list: List<String>): String = JSONArray(list).toString()
private fun decodeStringList(json: String): List<String> {
    return try {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i, "").trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

fun DailyEntry.toEntity(): DailyEntryEntity = DailyEntryEntity(
    date = date,
    loaQJson = encodeIntList(loaQ),
    loaJournal = loaJournal,
    loaTouched = loaTouched,
    fearWhat = fearWhat,
    fearReality = fearReality,
    fearAvoid = fearAvoid,
    fearUncomf = fearUncomf,
    fearWorry = fearWorry,
    fearRating = fearRating,
    fearFaced = fearFaced,
    fearTouched = fearTouched,
    mindQJson = encodeIntList(mindQ),
    mindRating = mindRating,
    mindTouched = mindTouched,
    learningsJson = encodeStringList(learnings),
    achievementsJson = encodeStringList(achievements),
    learnSkill = learnSkill,
    learnTask = learnTask,
    learnBig = learnBig,
    learnMistakeLesson = learnMistakeLesson,
    learnGoal = learnGoal,
    grat1 = grat1,
    grat2 = grat2,
    grat3 = grat3,
    gratPerson = gratPerson,
    gratGranted = gratGranted,
    gratMoment = gratMoment,
    gratWhy = gratWhy,
    diaryHow = diaryHow,
    diaryBest = diaryBest,
    diarySelf = diarySelf,
    diaryIntent = diaryIntent,
    diaryFree = diaryFree,
    diaryUpdatedAt = diaryUpdatedAt,
)

fun DailyEntryEntity.toDomain(): DailyEntry = DailyEntry(
    date = date,
    loaQ = decodeIntList(loaQJson, 6),
    loaJournal = loaJournal,
    loaTouched = loaTouched,
    fearWhat = fearWhat,
    fearReality = fearReality,
    fearAvoid = fearAvoid,
    fearUncomf = fearUncomf,
    fearWorry = fearWorry,
    fearRating = fearRating.coerceIn(1, 10),
    fearFaced = fearFaced,
    fearTouched = fearTouched,
    mindQ = decodeIntList(mindQJson, 5),
    mindRating = mindRating.coerceIn(1, 10),
    mindTouched = mindTouched,
    learnings = decodeStringList(learningsJson),
    achievements = decodeStringList(achievementsJson),
    learnSkill = learnSkill,
    learnTask = learnTask,
    learnBig = learnBig,
    learnMistakeLesson = learnMistakeLesson,
    learnGoal = learnGoal,
    grat1 = grat1,
    grat2 = grat2,
    grat3 = grat3,
    gratPerson = gratPerson,
    gratGranted = gratGranted,
    gratMoment = gratMoment,
    gratWhy = gratWhy,
    diaryHow = diaryHow,
    diaryBest = diaryBest,
    diarySelf = diarySelf,
    diaryIntent = diaryIntent,
    diaryFree = diaryFree,
    diaryUpdatedAt = diaryUpdatedAt,
)

@Dao
interface DailyEntryDao {
    @Query("SELECT * FROM daily_entries ORDER BY date DESC")
    fun observeAll(): Flow<List<DailyEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DailyEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<DailyEntryEntity>)

    @Query("DELETE FROM daily_entries WHERE date = :date")
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM daily_entries")
    suspend fun deleteAll()
}

@Database(entities = [DailyEntryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dailyEntryDao(): DailyEntryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "my_better_self.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class JournalRepository(private val dao: DailyEntryDao) {
    val allEntries: Flow<Map<String, DailyEntry>> = dao.observeAll().map { list ->
        list.associate { it.date to it.toDomain() }
    }

    suspend fun saveEntry(entry: DailyEntry) {
        dao.upsert(entry.toEntity())
    }

    suspend fun saveAll(entries: List<DailyEntry>) {
        dao.upsertAll(entries.map { it.toEntity() })
    }

    suspend fun deleteDate(date: String) {
        dao.deleteByDate(date)
    }

    suspend fun wipeAll() {
        dao.deleteAll()
    }
}
