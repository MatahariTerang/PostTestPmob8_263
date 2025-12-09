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

class EditBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book
) {
    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        dialogBinding.editTextTitleBook.setText(book.title)
        dialogBinding.editTextdesBook.setText(book.description)
        dialogBinding.editTextRelease.setText(book.releaseDate)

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
            .setTitle("Edit Task")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val newTitle = dialogBinding.editTextTitleBook.text.toString().trim()
                val newDate = dialogBinding.editTextRelease.text.toString().trim()
                val newDesc = dialogBinding.editTextdesBook.text.toString().trim()

                if (newTitle.isEmpty() || newDate.isEmpty()) {
                    Toast.makeText(context, "Judul dan tanggal wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val map = mapOf<String, Any?>(
                    "title" to newTitle,
                    "releaseDate" to newDate,
                    "description" to newDesc
                )

                val id = book.id ?: return@setPositiveButton
                booksRef.child(id).updateChildren(map)
                    .addOnSuccessListener { Toast.makeText(context, "Terupdate", Toast.LENGTH_SHORT).show() }
                    .addOnFailureListener { Toast.makeText(context, "Gagal update", Toast.LENGTH_SHORT).show() }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}