package com.example.myapplication.ui.portal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.ui.weather.WeatherFragment
import com.example.myapplication.ui.breakeven.BreakevenFragment
import com.example.myapplication.ui.anniversary.AnniversaryFragment
import com.example.myapplication.ui.kitchen.KitchenFragment
import com.example.myapplication.ui.health.HealthFragment

data class PortalItem(
    val icon: String,
    val title: String,
    val desc: String,
    val isEnabled: Boolean = true
)

class PortalFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_portal, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view)
        
        recyclerView.layoutManager = GridLayoutManager(context, 2)
        recyclerView.adapter = PortalAdapter(getPortalItems()) { item ->
            val fragment = when (item.title) {
                "到期 & 使用成本" -> BreakevenFragment()
                "天气预报" -> WeatherFragment()
                "纪念日" -> AnniversaryFragment()
                "我的厨房" -> KitchenFragment()
                "身体记录" -> HealthFragment()
                else -> null
            }
            
            if (fragment != null) {
                parentFragmentManager.beginTransaction()
                    .setCustomAnimations(
                        R.anim.slide_in_right, R.anim.slide_out_left,
                        R.anim.slide_in_left, R.anim.slide_out_right
                    )
                    .add(R.id.nav_host_fragment, fragment)
                    .addToBackStack(null)
                    .commit()
            } else if (item.isEnabled) {
                Toast.makeText(context, "Clicked: ${item.title}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "即将上线", Toast.LENGTH_SHORT).show()
            }
        }
        
        return view
    }

    private fun getPortalItems(): List<PortalItem> {
        return listOf(
            PortalItem("📌", "到期 & 使用成本", "管理物品、到期提醒、使用成本"),
            PortalItem("🌤️", "天气预报", "查看实时天气与未来预报"),
            PortalItem("💛", "纪念日", "情绪时间线与陪伴"),
            PortalItem("🍳", "我的厨房", "点餐 / 菜谱 / 订单"),
            PortalItem("⚖️", "身体记录", "长期记录与自我关照"),
            PortalItem("🧾", "记账", "即将上线", false),
            PortalItem("✨", "更多模块", "后续你想加什么都能放这", false)
        )
    }
}

class PortalAdapter(
    private val items: List<PortalItem>,
    private val onItemClick: (PortalItem) -> Unit
) : RecyclerView.Adapter<PortalAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tv_icon)
        val tvTitle: TextView = view.findViewById(R.id.tv_title)
        val tvDesc: TextView = view.findViewById(R.id.tv_desc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_portal_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvIcon.text = item.icon
        holder.tvTitle.text = item.title
        holder.tvDesc.text = item.desc
        
        holder.itemView.alpha = if (item.isEnabled) 1.0f else 0.5f
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = items.size
}
