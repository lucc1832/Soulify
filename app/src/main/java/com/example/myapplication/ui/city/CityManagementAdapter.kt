package com.example.myapplication.ui.city

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class CityManagementAdapter(
    private val onCityClick: (String) -> Unit
) : RecyclerView.Adapter<CityManagementAdapter.CityViewHolder>() {

    private var cities: List<String> = emptyList()
    var isEditing: Boolean = false
        set(value) {
            field = value
            if (!value) selectedIndices.clear()
            notifyDataSetChanged()
        }

    val selectedIndices = mutableSetOf<Int>()

    fun submitList(newCities: List<String>) {
        cities = newCities
        notifyDataSetChanged()
    }
    
    fun toggleSelection(position: Int) {
        if (selectedIndices.contains(position)) {
            selectedIndices.remove(position)
        } else {
            selectedIndices.add(position)
        }
        notifyItemChanged(position)
    }

    fun selectAll() {
        if (selectedIndices.size == cities.size) {
            selectedIndices.clear()
        } else {
            for (i in cities.indices) {
                selectedIndices.add(i)
            }
        }
        notifyDataSetChanged()
    }
    
    fun getSelectedCities(): List<String> {
        return selectedIndices.map { cities[it] }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city_card, parent, false)
        return CityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val city = cities[position]
        holder.bind(city, position)
    }

    override fun getItemCount() = cities.size

    inner class CityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCityName: TextView = itemView.findViewById(R.id.tv_city_name)
        private val tvTemp: TextView = itemView.findViewById(R.id.tv_temp)
        private val tvWeatherDesc: TextView = itemView.findViewById(R.id.tv_weather_desc)
        private val layoutCheckbox: FrameLayout = itemView.findViewById(R.id.layout_checkbox)
        private val ivCheckbox: ImageView = itemView.findViewById(R.id.iv_checkbox)
        private val tvLocationBadge: TextView = itemView.findViewById(R.id.tv_location_badge)

        fun bind(city: String, position: Int) {
            tvCityName.text = city
            
            // Mock data for now, real data integration would go here
            tvTemp.text = "${(20..30).random()}°"
            tvWeatherDesc.text = listOf("晴", "多云", "阴", "小雨").random()

            // Show location badge for the first item (simulating current location)
            // Or if we had a flag in the data model. For now, let's assume first item is "current" if needed.
            // But usually current location is dynamic. The user request WXML had "current location" badge logic.
            // We'll just show it for the first item as a placeholder logic or check exact string.
            if (position == 0) {
                 tvLocationBadge.visibility = View.VISIBLE
            } else {
                 tvLocationBadge.visibility = View.GONE
            }

            if (isEditing) {
                layoutCheckbox.visibility = View.VISIBLE
                if (selectedIndices.contains(position)) {
                    ivCheckbox.setImageResource(android.R.drawable.checkbox_on_background)
                } else {
                    ivCheckbox.setImageResource(android.R.drawable.checkbox_off_background)
                }
                
                itemView.setOnClickListener {
                    toggleSelection(position)
                }
            } else {
                layoutCheckbox.visibility = View.GONE
                itemView.setOnClickListener {
                    onCityClick(city)
                }
            }
        }
    }
}
