package com.sap.codelab.repository

import androidx.room.Room
import android.content.Context
import androidx.annotation.WorkerThread
import com.sap.codelab.data.repository.GeofenceRepositoryImpl
import com.sap.codelab.domain.repository.GeofenceRepository
import com.sap.codelab.model.Memo
import com.sap.codelab.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DATABASE_NAME: String = "codelab"

/**
 * The repository is used to retrieve data from a data source.
 */
internal object Repository : IMemoRepository {

    private lateinit var database: Database
    private lateinit var geofenceRepository: GeofenceRepository


    fun initialize(applicationContext: Context) {
        database = Room.databaseBuilder(applicationContext, Database::class.java, DATABASE_NAME)
            .addMigrations(Database.MIGRATION_1_2)
            .build()

        geofenceRepository = GeofenceRepositoryImpl(applicationContext)

    }

    @WorkerThread
    override fun saveMemo(memo: Memo) {
        database.getMemoDao().insert(memo)
    }

    @WorkerThread
    suspend fun saveMemoWithGeofence(memo: Memo): Long {
        return withContext(Dispatchers.IO) {
            val memoId = database.getMemoDao().insertAndGetId(memo)

            // If this is a location reminder, create geofence
            if (memo.reminderLatitude != null && memo.reminderLongitude != null) {
                val reminder = com.sap.codelab.domain.model.LocationReminder(
                    id = "memo_${memoId}_${System.currentTimeMillis()}",
                    memoId = memoId,
                    latitude = memo.reminderLatitude!!,
                    longitude = memo.reminderLongitude!!,
                    radiusMeters = 200f, // 200 meter radius as per requirements
                    locationName = memo.locationName ?: "Unknown location",
                    memoTitle = memo.title,
                    memoDescription = memo.description
                )

                geofenceRepository.createLocationReminder(reminder)
            }

            memoId
        }
    }

    @WorkerThread
    override fun getOpen(): List<Memo> = database.getMemoDao().getOpen()

    @WorkerThread
    override fun getAll(): List<Memo> = database.getMemoDao().getAll()

    @WorkerThread
    override fun getMemoById(id: Long): Memo = database.getMemoDao().getMemoById(id)


    @WorkerThread
    suspend fun deleteMemoWithGeofence(memo: Memo) {
        withContext(Dispatchers.IO) {
            if (memo.reminderLatitude != null && memo.reminderLongitude != null) {
                // Remove geofence if it exists
                val reminderId = "memo_${memo.id}_*" // Would need to store this properly
                geofenceRepository.removeLocationReminder(reminderId)
            }
            database.getMemoDao().delete(memo)
        }
    }

    @WorkerThread
    suspend fun markMemoAsDone(memoId: Long) {
        withContext(Dispatchers.IO) {
            val memo = database.getMemoDao().getMemoById(memoId)
            if (memo != null && !memo.isDone) {
                memo.isDone = true
                database.getMemoDao().update(memo)
                
                // TODO: Remove geofence since memo is completed
                // This would require storing geofence IDs properly and implementing removal logic
            }
        }
    }
}