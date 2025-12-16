package com.example.modul6presensi

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Activity ini bertanggung jawab untuk menampilkan riwayat data presensi yang telah dikirimkan.
 * Data riwayat diterima melalui Intent dan ditampilkan dalam sebuah TextView.
 */
class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // Inisialisasi TextView untuk menampilkan data riwayat
        val tvHistoryData: TextView = findViewById(R.id.tvHistoryData)

        // Ambil data riwayat (dalam bentuk ArrayList<String>) dari Intent yang memulai activity ini.
        val historyList = intent.getStringArrayListExtra("history_data")

        // Periksa apakah data riwayat ada dan tidak kosong.
        if (historyList != null && historyList.isNotEmpty()) {
            // Jika ada, gabungkan semua entri riwayat menjadi satu string,
            // dengan setiap entri dipisahkan oleh baris baru.
            val historyText = historyList.joinToString("\n")
            tvHistoryData.text = historyText
        } else {
            // Jika tidak ada data riwayat, tampilkan pesan default.
            tvHistoryData.text = "Belum ada riwayat presensi."
        }
    }
}
