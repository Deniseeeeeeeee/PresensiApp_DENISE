package com.example.presensiapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.presensiapp.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val cal = Calendar.getInstance()
    private var selectedDateString: String = ""
    private var selectedTimeString: String = ""

    @SuppressLint("DefaultLocale")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup spinner status
        val statuses = resources.getStringArray(R.array.status_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = adapter

        // DatePicker init
        val dp = binding.datePicker
        dp.init(dp.year, dp.month, dp.dayOfMonth) { _: DatePicker, year: Int, month: Int, day: Int ->
            val m = month + 1
            selectedDateString = String.format("%02d/%02d/%04d", day, m, year)
        }
        selectedDateString = String.format("%02d/%02d/%04d", dp.dayOfMonth, dp.month + 1, dp.year)

        // TimePicker init
        val tp = binding.timePicker
        tp.setIs24HourView(false)
        selectedTimeString = formatTime(tp.hour, tp.minute)

        tp.setOnTimeChangedListener { _: TimePicker, h: Int, m: Int ->
            selectedTimeString = formatTime(h, m)
        }

        // Tombol Submit
        binding.btnSubmit.setOnClickListener {
            val dp2 = binding.datePicker
            selectedDateString = String.format("%02d/%02d/%04d", dp2.dayOfMonth, dp2.month + 1, dp2.year)

            val h = tp.hour
            val m = tp.minute
            selectedTimeString = formatTime(h, m)

            val status = binding.spinnerStatus.selectedItem?.toString() ?: ""
            val ket = binding.etKeterangan.text.toString().trim()

            if (status.isEmpty()) {
                Toast.makeText(this, "Pilih status dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val now = Date()
            val sdf = SimpleDateFormat("dd MMMM yyyy hh:mm a", Locale("id", "ID"))
            val resultText = "Presensi berhasil $selectedDateString pada $selectedTimeString\n" +
                    "Recorded at ${sdf.format(now)}\n" +
                    "Status: $status\n" +
                    "Keterangan: ${if (ket.isEmpty()) "-" else ket}"
            binding.tvResult.text = resultText

            Toast.makeText(this, "Presensi tersimpan", Toast.LENGTH_SHORT).show()
        }

        // Tombol Exit
        binding.btnExit.setOnClickListener {
            showExitDialog()
        }

        // Back press dialog
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitDialog()
            }
        })
    }

    private fun showExitDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Konfirmasi Keluar")
        builder.setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
        builder.setCancelable(false)
        builder.setPositiveButton("Ya") { _, _ ->
            finish()
        }
        builder.setNegativeButton("Tidak") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    private fun formatTime(hour: Int, minute: Int): String {
        val displayHour = if (hour % 12 == 0) 12 else hour % 12
        val amPm = if (hour >= 12) "PM" else "AM"
        return String.format("%02d:%02d %s", displayHour, minute, amPm)
    }
}
