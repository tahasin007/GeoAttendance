package com.android.geoattendance.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficeLocationDao {
    @Query("SELECT * FROM office_location WHERE id = 1")
    fun observe(): Flow<OfficeLocationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(location: OfficeLocationEntity)
}
