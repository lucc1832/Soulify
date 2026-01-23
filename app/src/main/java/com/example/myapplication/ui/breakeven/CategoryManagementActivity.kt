package com.example.myapplication.ui.breakeven

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entity.Category
import java.util.UUID

class CategoryManagementActivity : AppCompatActivity() {

    private lateinit var viewModel: BreakevenViewModel
    private lateinit var adapter: CategoryManagementAdapter
    private var currentCategories: List<Category> = emptyList()
    private var isSortMode = false
    private lateinit var btnSort: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_management)

        viewModel = ViewModelProvider(this).get(BreakevenViewModel::class.java)

        setupRecyclerView()
        setupButtons()
        observeData()
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rv_categories)
        adapter = CategoryManagementAdapter(
            onDelete = { category -> showDeleteConfirmation(category) },
            onMoveUp = { category, position -> moveCategory(position, -1) },
            onMoveDown = { category, position -> moveCategory(position, 1) }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private fun setupButtons() {
        findViewById<ImageView>(R.id.btn_back)?.setOnClickListener { finish() }
        
        btnSort = findViewById(R.id.btn_complete_sort)
        btnSort.text = "排序" // Initial state
        
        btnSort.setOnClickListener {
            isSortMode = !isSortMode
            adapter.setSortMode(isSortMode)
            
            if (isSortMode) {
                btnSort.text = "完成排序"
                btnSort.setBackgroundColor(0xFF00b894.toInt()) // Green for active
                btnSort.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btnSort.text = "排序"
                btnSort.setBackgroundColor(0xFFE0E0E0.toInt()) // Gray for inactive
                btnSort.setTextColor(0xFF333333.toInt())
            }
        }

        findViewById<Button>(R.id.btn_add_category).setOnClickListener {
            showAddCategoryDialog()
        }
    }

    private fun observeData() {
        viewModel.allCategories.observe(this) { categories ->
            currentCategories = categories
            adapter.submitList(categories)
        }
    }

    private fun showAddCategoryDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_category, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_category_name)
        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btn_save)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // Make background transparent for rounded corners if needed, but standard dialog is fine for now
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isNotEmpty()) {
                val maxSort = currentCategories.maxOfOrNull { it.sort } ?: 0
                val newCategory = Category(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    sort = maxSort + 1
                )
                viewModel.addCategory(newCategory)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "请输入分类名称", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun showDeleteConfirmation(category: Category) {
        AlertDialog.Builder(this)
            .setTitle("删除分类")
            .setMessage("确定要删除分类“${category.name}”吗？")
            .setPositiveButton("删除") { _, _ ->
                viewModel.deleteCategory(category)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun moveCategory(position: Int, direction: Int) {
        val newPosition = position + direction
        if (newPosition in currentCategories.indices) {
            val list = currentCategories.toMutableList()
            // Swap
            val item1 = list[position]
            val item2 = list[newPosition]
            
            // Swap sort values
            val sort1 = item1.sort
            val sort2 = item2.sort
            
            val newItem1 = item1.copy(sort = sort2)
            val newItem2 = item2.copy(sort = sort1)
            
            viewModel.updateCategory(newItem1)
            viewModel.updateCategory(newItem2)
        }
    }
}