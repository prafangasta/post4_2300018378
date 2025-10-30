package com.tatapost4

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.tatapost4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbWarga: DatabaseWarga
    private lateinit var wargaDao: WargaDao
    private lateinit var appExecutors: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbWarga = DatabaseWarga.getDatabase(this)
        wargaDao = dbWarga.wargaDao()
        appExecutors = AppExecutor()

        val statusOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatus.adapter = spinnerAdapter

        wargaDao.getAllWarga().observe(this@MainActivity, Observer { list ->
            val wargaList = if (list.isEmpty()) {
                listOf("Belum ada data warga yang tersimpan.")
            } else {
                list.mapIndexed { index, w ->
                    "${index + 1}. ${w.nama} (${w.jenisKelamin}) - ${w.statusPernikahan}\n" +
                            "NIK: ${w.nik}\n" +
                            "Alamat: RT ${w.rt}/RW ${w.rw}, ${w.desa}, ${w.kecamatan}, ${w.kabupaten}"
                }
            }
            binding.lvWarga.adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_list_item_1,
                wargaList
            )
        })

        with(binding) {
            btnSimpan.setOnClickListener {
                val nama = etNama.text.toString().trim()
                val nik = etNik.text.toString().trim()
                val kabupaten = etKabupaten.text.toString().trim()
                val kecamatan = etKecamatan.text.toString().trim()
                val desa = etDesa.text.toString().trim()
                val rt = etRT.text.toString().trim()
                val rw = etRW.text.toString().trim()
                val jenisKelamin = when (rgJenisKelamin.checkedRadioButtonId) {
                    rbLaki.id -> "Laki-Laki"
                    rbPerempuan.id -> "Perempuan"
                    else -> ""
                }
                val statusPernikahan = spStatus.selectedItem.toString()

                if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() ||
                    desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || jenisKelamin.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Semua data wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (!nik.matches(Regex("\\d{16}"))) {
                    Toast.makeText(this@MainActivity, "NIK harus 16 digit angka!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (!rt.matches(Regex("\\d+")) || !rw.matches(Regex("\\d+"))) {
                    Toast.makeText(this@MainActivity, "RT dan RW harus angka!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val warga = Warga(
                    nama = nama,
                    nik = nik,
                    kabupaten = kabupaten,
                    kecamatan = kecamatan,
                    desa = desa,
                    rt = rt,
                    rw = rw,
                    jenisKelamin = jenisKelamin,
                    statusPernikahan = statusPernikahan
                )

                appExecutors.diskIO.execute {
                    wargaDao.insert(warga)
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    }
                }

                etNama.text.clear()
                etNik.text.clear()
                etKabupaten.text.clear()
                etKecamatan.text.clear()
                etDesa.text.clear()
                etRT.text.clear()
                etRW.text.clear()
                rgJenisKelamin.clearCheck()
                spStatus.setSelection(0)
            }

            btnReset.setOnClickListener {
                appExecutors.diskIO.execute {
                    val lastWarga = wargaDao.getLastWarga()
                    if (lastWarga != null) {
                        wargaDao.delete(lastWarga)
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "Data terakhir dihapus!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "Tidak ada data untuk dihapus.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}