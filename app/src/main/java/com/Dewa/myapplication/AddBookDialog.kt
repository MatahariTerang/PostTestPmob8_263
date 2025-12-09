package com.Dewa.myapplication

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.Dewa.myapplication.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {
    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        dialogBinding.editTextRelease.setOnClickListener {
            val cal = Calendar.getInstance()
            val dp = DatePickerDialog(context, { _, y, m, d ->
                val c = Calendar.getInstance(); c.set(y, m, d)
                val f = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                dialogBinding.editTextRelease.setText(f.format(c.time))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
            dp.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Tambah Task")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { _, _ ->
                val title = dialogBinding.editTextTitleBook.text.toString().trim()
                val date = dialogBinding.editTextRelease.text.toString().trim()
                val desc = dialogBinding.editTextdesBook.text.toString().trim()

                if (title.isEmpty() || date.isEmpty()) {
                    Toast.makeText(context, "Judul dan tanggal wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val id = booksRef.push().key ?: return@setPositiveButton
                val book = Book(id = id, title = title, releaseDate = date, description = desc, done = false)
                booksRef.child(id).setValue(book)
                    .addOnSuccessListener { Toast.makeText(context, "Task ditambahkan", Toast.LENGTH_SHORT).show() }
                    .addOnFailureListener { Toast.makeText(context, "Gagal menambah", Toast.LENGTH_SHORT).show() }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}