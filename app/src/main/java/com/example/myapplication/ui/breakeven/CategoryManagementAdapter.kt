package com.example.myapplication.ui.breakeven

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entity.Category

class CategoryManagementAdapter(
    private val onDelete: (Category) -> Unit,
    private val onMoveUp: (Category, Int) -> Unit,
    private val onMoveDown: (Category, Int) -> Unit
) : RecyclerView.Adapter<CategoryManagementAdapter.ViewHolder>() {

    private var categories: List<Category> = emptyList()
    private var isSortMode: Boolean = false

    fun submitList(list: List<Category>) {
        categories = list
        notifyDataSetChanged()
    }

    fun setSortMode(enabled: Boolean) {
        isSortMode = enabled
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_management, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = categories[position]
        holder.bind(category, position, categories.size)
    }

    override fun getItemCount(): Int = categories.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_category_name)
        private val btnUp: ImageView = itemView.findViewById(R.id.btn_sort_up)
        private val btnDown: ImageView = itemView.findViewById(R.id.btn_sort_down)
        private val btnDelete: TextView = itemView.findViewById(R.id.btn_delete)

        fun bind(category: Category, position: Int, size: Int) {
            tvName.text = category.name

            // Visibility logic for arrows
            if (isSortMode) {
                if (position == 0) {
                    btnUp.visibility = View.INVISIBLE
                } else {
                    btnUp.visibility = View.VISIBLE
                }

                if (position == size - 1) {
                    btnDown.visibility = View.INVISIBLE
                } else {
                    btnDown.visibility = View.VISIBLE
                }
            } else {
                btnUp.visibility = View.GONE
                btnDown.visibility = View.GONE
            }

            btnUp.setOnClickListener { onMoveUp(category, position) }
            btnDown.setOnClickListener { onMoveDown(category, position) }
            btnDelete.setOnClickListener { onDelete(category) }
        }
    }
}