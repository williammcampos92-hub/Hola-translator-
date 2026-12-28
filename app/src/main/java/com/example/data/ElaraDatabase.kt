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
import com.example.model.AvatarEmotion
import com.example.model.TranslationTurn
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "translations")
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceText: String,
    val sourceLanguage: String,
    val translatedText: String,
    val targetLanguage: String,
    val phoneticGuide: String,
    val formality: String,
    val nuanceTip: String,
    val encouragement: String,
    val emotion: String,
    val isBookmarked: Boolean,
    val timestampMs: Long
) {
    fun toDomain(): TranslationTurn = TranslationTurn(
        id = id,
        sourceText = sourceText,
        sourceLanguage = sourceLanguage,
        translatedText = translatedText,
        targetLanguage = targetLanguage,
        phoneticGuide = phoneticGuide,
        formality = formality,
        nuanceTip = nuanceTip,
        encouragement = encouragement,
        emotion = AvatarEmotion.fromAiLabel(emotion),
        isBookmarked = isBookmarked,
        timestampMs = timestampMs
    )
}

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val lessonTitle: String,
    val bestAccuracy: Int,
    val bestFluency: Int,
    val attemptsCount: Int,
    val completed: Boolean,
    val lastPracticedMs: Long
)

@Entity(tableName = "weak_sounds")
data class WeakSoundEntity(
    @PrimaryKey val soundLabel: String,
    val hitCount: Int,
    val lastTip: String,
    val exampleWord: String,
    val updatedMs: Long
)

@Dao
interface ElaraDao {
    @Query("SELECT * FROM translations ORDER BY timestampMs DESC LIMIT 120")
    fun observeHistory(): Flow<List<TranslationEntity>>

    @Query("SELECT * FROM translations WHERE isBookmarked = 1 ORDER BY timestampMs DESC")
    fun observeBookmarks(): Flow<List<TranslationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslation(entity: TranslationEntity): Long

    @Query("UPDATE translations SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun updateBookmark(id: Long, bookmarked: Boolean)

    @Query("DELETE FROM translations WHERE id = :id")
    suspend fun deleteTranslation(id: Long)

    @Query("SELECT * FROM lesson_progress ORDER BY lastPracticedMs DESC")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM weak_sounds ORDER BY hitCount DESC, updatedMs DESC LIMIT 10")
    fun observeWeakSounds(): Flow<List<WeakSoundEntity>>

    @Query("SELECT * FROM weak_sounds WHERE soundLabel = :label LIMIT 1")
    suspend fun getWeakSound(label: String): WeakSoundEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeakSound(entity: WeakSoundEntity)
}

@Database(
    entities = [
        TranslationEntity::class,
        LessonProgressEntity::class,
        WeakSoundEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ElaraDatabase : RoomDatabase() {
    abstract fun elaraDao(): ElaraDao

    companion object {
        @Volatile
        private var INSTANCE: ElaraDatabase? = null

        fun getInstance(context: Context): ElaraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ElaraDatabase::class.java,
                    "elara_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
