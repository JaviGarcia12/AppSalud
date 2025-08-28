// app/src/main/java/com/example/appentreno1/data/local/dao/SuenoDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.appentreno1.data.local.entity.SuenoEntity

@Dao
interface SuenoDao {
    @Query("SELECT * FROM sueno WHERE date = :date LIMIT 1")
    suspend fun getSuenoForDate(date: Long): SuenoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(sueno: SuenoEntity)
}
