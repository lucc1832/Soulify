package com.example.myapplication.ui.city

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.repository.CityRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class CityManagementFragment : Fragment() {

    private lateinit var adapter: CityManagementAdapter
    private lateinit var rvCities: RecyclerView
    private lateinit var btnEdit: TextView
    private lateinit var bottomPanel: View
    private lateinit var btnDelete: TextView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var tvTitle: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_city_management, container, false)
        
        initView(view)
        setupRecyclerView()
        observeData()
        
        return view
    }

    private fun initView(view: View) {
        rvCities = view.findViewById(R.id.rv_city_list)
        btnEdit = view.findViewById(R.id.btn_edit_action)
        bottomPanel = view.findViewById(R.id.bottom_panel)
        btnDelete = view.findViewById(R.id.btn_delete)
        fabAdd = view.findViewById(R.id.fab_add)
        tvTitle = view.findViewById(R.id.tv_title)
        
        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnEdit.setOnClickListener {
            toggleEditMode()
        }
        
        btnDelete.setOnClickListener {
            deleteSelectedCities()
        }
        
        fabAdd.setOnClickListener {
            showAddCityDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = CityManagementAdapter { city ->
            // Set current city and go back
            CityRepository.setCurrentCity(city)
            parentFragmentManager.popBackStack()
        }
        rvCities.layoutManager = LinearLayoutManager(context)
        rvCities.adapter = adapter
        
        // Swipe to delete
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                // We need to get the city name from the adapter's data source...
                // Ideally adapter exposes data or we check Repository.
                // Since repository is source of truth:
                val cityToDelete = CityRepository.addedCities.value.getOrNull(position)
                if (cityToDelete != null) {
                     CityRepository.removeCity(cityToDelete)
                     Toast.makeText(context, "已删除 $cityToDelete", Toast.LENGTH_SHORT).show()
                } else {
                    // Refresh if index error
                    adapter.notifyItemChanged(position)
                }
            }
        })
        itemTouchHelper.attachToRecyclerView(rvCities)
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                CityRepository.addedCities.collect { cities ->
                    adapter.submitList(cities)
                    updateTitle(cities.size)
                }
            }
        }
    }

    private fun toggleEditMode() {
        val isEditing = !adapter.isEditing
        adapter.isEditing = isEditing
        
        if (isEditing) {
            btnEdit.text = "取消" // Should implement "Select All" here if following WXML fully, but "Cancel" is standard toggle
            bottomPanel.visibility = View.VISIBLE
            fabAdd.visibility = View.GONE
        } else {
            btnEdit.text = "编辑"
            bottomPanel.visibility = View.GONE
            fabAdd.visibility = View.VISIBLE
        }
        updateTitle(CityRepository.addedCities.value.size)
    }

    private fun updateTitle(count: Int) {
        if (adapter.isEditing) {
            tvTitle.text = "选择城市" // Update with count if tracked
        } else {
            tvTitle.text = "城市管理"
        }
    }
    
    private fun deleteSelectedCities() {
        val selected = adapter.getSelectedCities()
        if (selected.isNotEmpty()) {
            CityRepository.removeCities(selected)
            toggleEditMode() // Exit edit mode
            Toast.makeText(context, "已删除 ${selected.size} 个城市", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showAddCityDialog() {
        val input = EditText(context)
        AlertDialog.Builder(requireContext())
            .setTitle("添加城市")
            .setView(input)
            .setPositiveButton("确定") { _, _ ->
                val city = input.text.toString()
                if (city.isNotEmpty()) {
                    CityRepository.addCity(city)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
