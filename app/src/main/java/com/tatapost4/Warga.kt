package com.tatapost4

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "warga")
data class Warga(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,

    @ColumnInfo(name = "nama")
    var nama: String,

    @ColumnInfo(name = "nik")
    var nik: String,

    @ColumnInfo(name = "kabupaten")
    var kabupaten: String,

    @ColumnInfo(name = "kecamatan")
    var kecamatan: String,

    @ColumnInfo(name = "desa")
    var desa: String,

    @ColumnInfo(name = "rt")
    var rt: String,

    @ColumnInfo(name = "rw")
    var rw: String,

    @ColumnInfo(name = "jenis_kelamin")
    var jenisKelamin: String,

    @ColumnInfo(name = "status_pernikahan")
    var statusPernikahan: String
)
