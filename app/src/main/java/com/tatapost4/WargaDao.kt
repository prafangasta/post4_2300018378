package com.tatapost4

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface WargaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: Warga)

    @Update
    fun update(warga: Warga)

    @Delete
    fun delete(warga: Warga)

    @Query("SELECT * FROM warga ORDER BY id ASC")
    fun getAllWarga(): LiveData<List<Warga>>

    @Query("DELETE FROM warga WHERE id = (SELECT MAX(id) FROM warga)")
    fun deleteLastData()

    @Query("DELETE FROM warga")
    fun deleteAll()

    @Query("SELECT * FROM warga ORDER BY id DESC LIMIT 1")
    fun getLastWarga(): Warga?
}