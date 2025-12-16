package com.example.modul6presensi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.TimePicker
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : AppCompatActivity() {

    private lateinit var etDate: TextInputEditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var timePicker: TimePicker
    private lateinit var btnSubmit: Button
    private lateinit var btnHistory: Button // Tombol baru

    // Variabel untuk menyimpan data
    private var selectedDateInMillis: Long = System.currentTimeMillis()
    // List untuk menyimpan semua data presensi yang disubmit (BARU)
    private val attendanceHistoryList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi semua komponen
        etDate = findViewById(R.id.etDate)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        timePicker = findViewById(R.id.timePicker)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnHistory = findViewById(R.id.btnHistory) // Inisialisasi tombol riwayat

        // Setup UI
        setupSpinner()
        setupDatePicker()
        handleBackButton()

        // Listener untuk tombol submit
        btnSubmit.setOnClickListener {
            // Proses data dan tampilkan dialog
            processAndShowConfirmation()
        }

        // Listener untuk tombol riwayat (BARU)
        btnHistory.setOnClickListener {
            // Buat Intent untuk membuka HistoryActivity
            val intent = Intent(this, HistoryActivity::class.java).apply {
                // Kirim list riwayat ke activity berikutnya
                putStringArrayListExtra("history_data", attendanceHistoryList)
            }
            startActivity(intent)
        }
    }

    private fun setupDatePicker() {
        etDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Pilih Tanggal")
                .setSelection(selectedDateInMillis)
                .build()

            datePicker.show(supportFragmentManager, "MATERIAL_DATE_PICKER")

            datePicker.addOnPositiveButtonClickListener { selection ->
                val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                utc.timeInMillis = selection
                val localTime = Calendar.getInstance()
                localTime.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DATE))

                selectedDateInMillis = localTime.timeInMillis
                val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                etDate.setText(format.format(Date(selectedDateInMillis)))
            }
        }
    }

    private fun setupSpinner() {
        // ... (kode setupSpinner Anda tidak berubah)
        ArrayAdapter.createFromResource(
            this, R.array.kategori_kehadiran, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerCategory.adapter = adapter
        }
    }

    private fun processAndShowConfirmation() {
        // Format tanggal untuk ditampilkan
        val dateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        val selectedDate = dateFormatter.format(Date(selectedDateInMillis))

        // Mengambil waktu yang dipilih
        val hour = timePicker.hour
        val minute = timePicker.minute
        val selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)

        // Mengambil kategori yang dipilih
        val selectedCategory = spinnerCategory.selectedItem.toString()

        // Gabungkan data menjadi satu string (BARU)
        val attendanceEntry = "- $selectedDate ($selectedTime): $selectedCategory"

        // Tambahkan data baru ke list riwayat (BARU)
        attendanceHistoryList.add(attendanceEntry)

        // Tampilkan dialog konfirmasi (sekarang menggunakan data yang sudah diformat)
        showConfirmationDialog(selectedDate, selectedTime, selectedCategory)
    }

    private fun showConfirmationDialog(date: String, time: String, category: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.custom_dialog_info, null)
        // ... (kode untuk mengambil tvInfoDate, tvInfoTime, dll. dari dialogView)

        val tvInfoDate: TextView = dialogView.findViewById(R.id.tvInfoDate)
        val tvInfoTime: TextView = dialogView.findViewById(R.id.tvInfoTime)
        val tvInfoCategory: TextView = dialogView.findViewById(R.id.tvInfoCategory)
        val btnClose: Button = dialogView.findViewById(R.id.btnClose)

        tvInfoDate.text = "Tanggal Presensi: $date"
        tvInfoTime.text = "Waktu Presensi: $time"
        tvInfoCategory.text = "Kategori: $category"

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun handleBackButton() {
        // ... (kode handleBackButton Anda tidak berubah)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle("Konfirmasi Keluar")
                    .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                    .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                    .setPositiveButton("Ya, Keluar") { _, _ -> finish() }
                    .show()
            }
        })
    }
}
