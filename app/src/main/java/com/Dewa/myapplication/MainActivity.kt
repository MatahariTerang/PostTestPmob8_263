package com.Dewa.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.Dewa.myapplication.databinding.ActivityMainBinding
import com.Dewa.myapplication.databinding.EmptyStateBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var booksRef: DatabaseReference
    private lateinit var adapter: BookAdapter
    private val booksList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        adapter = BookAdapter(booksList,
            onEdit = { book -> EditBookDialog(this, booksRef, book).show() },
            onDelete = { book -> deleteBook(book) },
            onToggleDone = { book, done -> toggleDone(book, done) }
        )
        binding.rvBooks.adapter = adapter

        booksRef = FirebaseDatabase.getInstance().getReference("books")
        fetchData()

        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, booksRef).show()
        }
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Book>()
                for (child in snapshot.children) {
                    val book = child.getValue(Book::class.java)
                    if (book != null) list.add(book)
                }
                // sort by date if you want; for now keep insertion order
                booksList.clear()
                booksList.addAll(list)
                adapter.updateList(booksList)

                if (booksList.isEmpty()) {
                    binding.emptyView.root.visibility = View.VISIBLE
                    binding.rvBooks.visibility = View.GONE
                } else {
                    binding.emptyView.root.visibility = View.GONE
                    binding.rvBooks.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteBook(book: Book) {
        val id = book.id ?: return
        booksRef.child(id).removeValue()
            .addOnSuccessListener { Toast.makeText(this, "Task dihapus", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { Toast.makeText(this, "Gagal hapus", Toast.LENGTH_SHORT).show() }
    }

    private fun toggleDone(book: Book, done: Boolean) {
        val id = book.id ?: return
        booksRef.child(id).child("done").setValue(done)
            .addOnSuccessListener { /* sukses */ }
            .addOnFailureListener { Toast.makeText(this, "Gagal update status", Toast.LENGTH_SHORT).show() }
    }
}