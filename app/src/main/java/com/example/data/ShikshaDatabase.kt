package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface ShikshaDao {

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM enrollments ORDER BY updatedAtMillis DESC")
    fun observeEnrollments(): Flow<List<EnrollmentEntity>>

    @Query("SELECT * FROM enrollments WHERE courseId = :courseId LIMIT 1")
    suspend fun getEnrollmentById(courseId: String): EnrollmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEnrollment(enrollment: EnrollmentEntity)

    @Query("DELETE FROM enrollments WHERE courseId = :courseId")
    suspend fun deleteEnrollment(courseId: String)

    @Query("SELECT * FROM study_notes ORDER BY updatedAtMillis DESC")
    fun observeNotes(): Flow<List<StudyNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNoteEntity)

    @Query(
        "UPDATE study_notes SET title = :title, subject = :subject, content = :content, updatedAtMillis = :updatedAtMillis WHERE id = :id"
    )
    suspend fun updateNote(
        id: Long,
        title: String,
        subject: String,
        content: String,
        updatedAtMillis: Long
    )

    @Query("DELETE FROM study_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("SELECT * FROM quiz_attempts ORDER BY createdAtMillis DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    // --- Cloud Materials (Cloudinary Videos, PDFs, Images) ---

    @Query("SELECT * FROM cloud_materials ORDER BY createdAtMillis DESC")
    fun observeCloudMaterials(): Flow<List<CloudMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCloudMaterial(material: CloudMaterialEntity): Long

    @Query("DELETE FROM cloud_materials WHERE id = :id")
    suspend fun deleteCloudMaterial(id: Long)

    // --- Custom Batches ---

    @Query("SELECT * FROM custom_courses ORDER BY createdAtMillis DESC")
    fun observeCustomCourses(): Flow<List<CustomCourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomCourse(course: CustomCourseEntity)

    @Query("DELETE FROM custom_courses WHERE id = :id")
    suspend fun deleteCustomCourse(id: String)

    // --- Custom Quizzes ---

    @Query("SELECT * FROM custom_quizzes ORDER BY createdAtMillis DESC")
    fun observeCustomQuizzes(): Flow<List<CustomQuizEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuiz(quiz: CustomQuizEntity)

    @Query("DELETE FROM custom_quizzes WHERE id = :id")
    suspend fun deleteCustomQuiz(id: String)
}

@Database(
    entities = [
        UserProfileEntity::class,
        EnrollmentEntity::class,
        StudyNoteEntity::class,
        QuizAttemptEntity::class,
        CloudMaterialEntity::class,
        CustomCourseEntity::class,
        CustomQuizEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ShikshaDatabase : RoomDatabase() {
    abstract fun shikshaDao(): ShikshaDao

    companion object {
        @Volatile
        private var INSTANCE: ShikshaDatabase? = null

        fun getInstance(context: Context): ShikshaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShikshaDatabase::class.java,
                    "shikshapath_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
