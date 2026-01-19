package com.example.myapplication.ui.weather

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.myapplication.data.repository.CityRepository
import com.example.myapplication.ui.city.CityManagementFragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import com.example.myapplication.R

class WeatherFragment : Fragment() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                getCurrentLocation()
            } else {
                Toast.makeText(context, "需要定位权限才能获取本地天气", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Apply Weather Theme locally if needed, but easier to just use layout background
        val view = inflater.inflate(R.layout.fragment_weather, container, false)
        
        setupHourlyList(view)
        setupDailyList(view)
        setupDetails(view)
        
        view.findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        
        view.findViewById<TextView>(R.id.tv_city).setOnClickListener {
            showAddCityDialog()
        }
        
        checkLocationPermission()
        
        return view
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocation()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        
        // Priority.PRIORITY_HIGH_ACCURACY for best result
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    // Reverse Geocoding to get City Name
                    lifecycleScope.launch {
                        val cityName = getCityName(location.latitude, location.longitude)
                        updateCityUI(cityName)
                    }
                } else {
                    Toast.makeText(context, "无法获取位置信息，请检查定位服务是否开启", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "定位失败: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private suspend fun getCityName(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            // Deprecated in API 33 but works for older versions. For 33+ use listener based API.
            // Keeping simple blocking call for brevity as we are in IO context.
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                // Priority: Locality (City) > SubAdminArea (District) > AdminArea (Province)
                val address = addresses[0]
                return@withContext address.locality ?: address.subAdminArea ?: address.adminArea ?: "未知城市"
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext "定位失败"
    }

    private fun updateCityUI(cityName: String) {
        view?.findViewById<TextView>(R.id.tv_city)?.text = cityName
        // Toast.makeText(context, "已切换到: $cityName", Toast.LENGTH_SHORT).show() // Optional: reduce toast spam
        
        // Add to repository
        if (cityName != "定位失败" && cityName != "未知城市") {
            CityRepository.addCity(cityName)
        }
        
        // TODO: Refresh weather data based on new city
    }

    private fun showAddCityDialog() {
        val input = android.widget.EditText(context)
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("添加城市")
            .setView(input)
            .setPositiveButton("确定") { _, _ ->
                val city = input.text.toString()
                if (city.isNotEmpty()) {
                    CityRepository.addCity(city)
                    updateCityUI(city)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupHourlyList(view: View) {
        val rv = view.findViewById<RecyclerView>(R.id.rv_hourly)
        rv.adapter = HourlyAdapter(getHourlyData())
    }

    private fun setupDailyList(view: View) {
        val rv = view.findViewById<RecyclerView>(R.id.rv_daily)
        rv.adapter = DailyAdapter(getDailyData())
    }

    private fun setupDetails(view: View) {
        // In a real app, bind data dynamically. Here we just use the static layout include
        // but we can find the grid items and set text if needed.
        // For prototype, XML hardcoded values are sufficient as per "UI Polish" requirement.
    }

    private fun getHourlyData() = listOf(
        HourlyItem("12:00", "☀️", "28°"),
        HourlyItem("13:00", "☀️", "29°"),
        HourlyItem("14:00", "⛅", "29°"),
        HourlyItem("15:00", "⛅", "28°"),
        HourlyItem("16:00", "☁️", "27°"),
        HourlyItem("17:00", "☁️", "26°")
    )

    private fun getDailyData() = listOf(
        DailyItem("周一", "☁️", "20°", "28°", 50),
        DailyItem("周二", "🌧️", "18°", "24°", 30),
        DailyItem("周三", "☀️", "22°", "30°", 70),
        DailyItem("周四", "☀️", "23°", "31°", 80),
        DailyItem("周五", "⛅", "21°", "29°", 60)
    )
}

data class HourlyItem(val time: String, val icon: String, val temp: String)
data class DailyItem(val day: String, val icon: String, val low: String, val high: String, val progress: Int)

class HourlyAdapter(private val items: List<HourlyItem>) : RecyclerView.Adapter<HourlyAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val time: TextView = view.findViewById(R.id.tv_time)
        val icon: TextView = view.findViewById(R.id.tv_icon)
        val temp: TextView = view.findViewById(R.id.tv_temp)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = 
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_weather_hourly_item, parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.time.text = item.time
        holder.icon.text = item.icon
        holder.temp.text = item.temp
    }
    override fun getItemCount() = items.size
}

class CityAdapter(private val onCityClick: (String) -> Unit) : RecyclerView.Adapter<CityAdapter.ViewHolder>() {
    private var cities: List<String> = emptyList()

    fun submitList(newCities: List<String>) {
        cities = newCities
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCityName: TextView = view.findViewById(R.id.tv_city_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_city, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val city = cities[position]
        holder.tvCityName.text = city
        holder.itemView.setOnClickListener {
            onCityClick(city)
        }
    }

    override fun getItemCount() = cities.size
}

class DailyAdapter(private val items: List<DailyItem>) : RecyclerView.Adapter<DailyAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val day: TextView = view.findViewById(R.id.tv_day)
        val icon: TextView = view.findViewById(R.id.tv_icon)
        val low: TextView = view.findViewById(R.id.tv_low)
        val high: TextView = view.findViewById(R.id.tv_high)
        val progress: android.widget.ProgressBar = view.findViewById(R.id.pb_temp)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = 
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_weather_daily_item, parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.day.text = item.day
        holder.icon.text = item.icon
        holder.low.text = item.low
        holder.high.text = item.high
        holder.progress.progress = item.progress
    }
    override fun getItemCount() = items.size
}
