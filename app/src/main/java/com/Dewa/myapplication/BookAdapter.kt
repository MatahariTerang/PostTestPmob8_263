package com.Dewa.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.Dewa.myapplication.databinding.ItemBookBinding

class BookAdapter(
    private val books: MutableList<Book>,
    private val onEdit: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
    private val onToggleDone: (Book, Boolean) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    inner class BookViewHolder(val binding: ItemBookBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(book: Book) {
            binding.tvTitle.text = book.title
            binding.tvDes.text = book.description?.ifEmpty { "-" }
            binding.tvRelease.text = book.releaseDate

            // checkbox icon selection
            if (book.done) {
                binding.checkboxIcon.setImageResource(R.drawable.ic_checkbox_checked)
            } else {
                binding.checkboxIcon.setImageResource(R.drawable.ic_checkbox_unchecked)
            }

            // checkbox toggle
            binding.checkboxIcon.setOnClickListener {
                val newDone = !book.done
                onToggleDone(book, newDone)
            }

            // edit on whole card click
            binding.root.setOnClickListener {
                onEdit(book)
            }

            // delete button
            binding.btnDelete.setOnClickListener {
                onDelete(book)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) = holder.bind(books[position])

    override fun getItemCount(): Int = books.size

    fun updateList(newList: List<Book>) {
        books.clear()
        books.addAll(newList)
        notifyDataSetChanged()
    }
}
