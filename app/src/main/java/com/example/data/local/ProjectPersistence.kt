package com.example.data.local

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
import com.example.data.model.VideoProject
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val updatedAt: Long,
    val durationMs: Long,
    val clipCount: Int,
    val thumbnailUri: String?,
    val payloadJson: String
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class EditorDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: EditorDatabase? = null

        fun getInstance(context: Context): EditorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EditorDatabase::class.java,
                    "sajidur_pro_editor.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class ProjectRepository(private val dao: ProjectDao) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(VideoProject::class.java)

    val projects: Flow<List<VideoProject>> = dao.observeAll().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    suspend fun saveProject(project: VideoProject) {
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val entity = ProjectEntity(
            id = updated.id,
            title = updated.title,
            updatedAt = updated.updatedAt,
            durationMs = updated.totalDurationMs,
            clipCount = updated.clips.size,
            thumbnailUri = updated.clips.firstOrNull()?.uri,
            payloadJson = adapter.toJson(updated)
        )
        dao.upsert(entity)
    }

    suspend fun loadProject(id: String): VideoProject? {
        val entity = dao.getById(id) ?: return null
        return runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
    }

    suspend fun deleteProject(id: String) {
        dao.deleteById(id)
    }
}
