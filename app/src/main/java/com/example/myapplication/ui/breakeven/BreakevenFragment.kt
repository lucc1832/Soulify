package com.example.myapplication.ui.breakeven

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entity.Category
import com.example.myapplication.data.entity.Goods
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Locale

class BreakevenFragment : Fragment() {

    private val viewModel: BreakevenViewModel by viewModels()
    private lateinit var goodsAdapter: GoodsAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    
    // Header Views
    private lateinit var tvTotalInvest: TextView
    private lateinit var tvMaxDailyCost: TextView
    private lateinit var tvTodayAmortization: TextView
    
    // Tabs
    private lateinit var tabAll: TextView
    private lateinit var tabActive: TextView
    private lateinit var tabArchived: TextView
    
    private var currentFilterStatus: String? = null // null = All, "using", "archived"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_breakeven, container, false)
        
        initViews(view)
        setupRecyclerViews(view)
        setupTabs()
        observeData()
        
        // Init categories if empty (Demo purpose)
        viewModel.initCategories()

        view.findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            val dialog = AddGoodsDialogFragment()
            dialog.show(parentFragmentManager, "AddGoodsDialog")
        }

        return view
    }
    
    private fun initViews(view: View) {
        tvTotalInvest = view.findViewById(R.id.tv_total_invest)
        tvMaxDailyCost = view.findViewById(R.id.tv_max_daily_cost)
        tvTodayAmortization = view.findViewById(R.id.tv_today_amortization)
        
        tabAll = view.findViewById(R.id.tab_all)
        tabActive = view.findViewById(R.id.tab_active)
        tabArchived = view.findViewById(R.id.tab_archived)
    }

    private fun setupRecyclerViews(view: View) {
        // Categories
        val rvCategories = view.findViewById<RecyclerView>(R.id.rv_categories)
        rvCategories.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        categoryAdapter = CategoryAdapter { category ->
            // Filter by category TODO
            Toast.makeText(context, "Selected: ${category.name}", Toast.LENGTH_SHORT).show()
        }
        rvCategories.adapter = categoryAdapter

        // Goods
        val rvGoods = view.findViewById<RecyclerView>(R.id.rv_goods)
        rvGoods.layoutManager = LinearLayoutManager(context)
        goodsAdapter = GoodsAdapter()
        rvGoods.adapter = goodsAdapter
    }
    
    private fun setupTabs() {
        val resetTabs = {
            tabAll.setBackgroundResource(0)
            tabActive.setBackgroundResource(0)
            tabArchived.setBackgroundResource(0)
            tabAll.setTextColor(0xCCFFFFFF.toInt()) // Transparent White
            tabActive.setTextColor(0xCCFFFFFF.toInt())
            tabArchived.setTextColor(0xCCFFFFFF.toInt())
        }
        
        val selectTab = { tab: TextView ->
            resetTabs()
            tab.setBackgroundResource(R.drawable.bg_chip_white_rounded)
            tab.setTextColor(0xFF333333.toInt()) // Black
        }
        
        // Initial state
        selectTab(tabAll)

        tabAll.setOnClickListener {
            selectTab(tabAll)
            currentFilterStatus = null
            filterGoods()
        }
        
        tabActive.setOnClickListener {
            selectTab(tabActive)
            currentFilterStatus = "using"
            filterGoods()
        }
        
        tabArchived.setOnClickListener {
            selectTab(tabArchived)
            currentFilterStatus = "archived"
            filterGoods()
        }
    }

    private fun observeData() {
        viewModel.allGoods.observe(viewLifecycleOwner) { goods ->
            updateHeader(goods)
            goodsAdapter.setAllGoods(goods)
            filterGoods()
            
            // Update list count
            view?.findViewById<TextView>(R.id.tv_list_count)?.text = "全部 · ${goods.size} 条"
        }
        
        viewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            categoryAdapter.submitList(categories)
        }
    }
    
    private fun filterGoods() {
        val all = goodsAdapter.getAllGoods()
        val filtered = if (currentFilterStatus == null) {
            all
        } else {
            all.filter { it.status == currentFilterStatus }
        }
        goodsAdapter.submitList(filtered)
    }
    
    private fun updateHeader(goods: List<Goods>) {
        var totalInvest = 0.0
        var maxDailyCost = 0.0
        var todayAmortization = 0.0
        
        goods.forEach { item ->
            val costResult = BreakevenUtils.calculateCost(item)
            
            // Total Invest logic: sum of all buy prices
            totalInvest += (item.buyPrice ?: 0.0)
            
            // Max Daily Cost logic
            if (costResult.dailyCost > maxDailyCost) {
                maxDailyCost = costResult.dailyCost
            }
            
            // Today Amortization: sum of daily cost of "using" items
            if (item.status == "using") {
                todayAmortization += costResult.dailyCost
            }
        }
        
        tvTotalInvest.text = String.format("¥%.2f", totalInvest)
        tvMaxDailyCost.text = String.format("最高日成本 ¥%.2f/天", maxDailyCost)
        tvTodayAmortization.text = String.format("今日摊销 ¥%.2f", todayAmortization)
    }
}

class CategoryAdapter(private val onClick: (Category) -> Unit) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {
    private var list: List<Category> = emptyList()
    private var selectedPosition = 0 // Default "All" or first

    fun submitList(newList: List<Category>) {
        list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_category_name)
        val tvCount: TextView = view.findViewById(R.id.tv_count)
        
        fun bind(category: Category, position: Int) {
            tvName.text = "${category.name} >"
            tvCount.text = "${(position + 1) * 2}" // Mock count for now
            // tvName.isSelected = (position == selectedPosition) // No visual selection needed for categories in screenshot, they are just links
            
            itemView.setOnClickListener {
                // val previous = selectedPosition
                // selectedPosition = position
                // notifyItemChanged(previous)
                // notifyItemChanged(selectedPosition)
                onClick(category)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_breakeven_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position], position)
    }

    override fun getItemCount() = list.size
}

class GoodsAdapter : RecyclerView.Adapter<GoodsAdapter.ViewHolder>() {
    private var allGoods: List<Goods> = emptyList()
    private var displayList: List<Goods> = emptyList()

    fun setAllGoods(list: List<Goods>) {
        allGoods = list
    }
    
    fun getAllGoods() = allGoods

    fun submitList(newList: List<Goods>) {
        displayList = newList
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_name)
        val tvPrice: TextView = view.findViewById(R.id.tv_price)
        val tvDailyCost: TextView = view.findViewById(R.id.tv_daily_cost)
        val pbProgress: android.widget.ProgressBar = view.findViewById(R.id.pb_progress)
        val tvProgressText: TextView = view.findViewById(R.id.tv_progress_text)
        val tvDaysUsed: TextView = view.findViewById(R.id.tv_days_used)
        val tvEstimatedDate: TextView = view.findViewById(R.id.tv_estimated_date)
        
        val tvTagCategory: TextView = view.findViewById(R.id.tv_tag_category)
        val tvTagStatus: TextView = view.findViewById(R.id.tv_tag_status)
        val tvBuyDate: TextView = view.findViewById(R.id.tv_buy_date)
        val tvRoiDate: TextView = view.findViewById(R.id.tv_roi_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_breakeven_goods, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = displayList[position]
        val cost = BreakevenUtils.calculateCost(item)
        
        holder.tvName.text = item.name
        holder.tvPrice.text = String.format("¥%.2f", item.buyPrice ?: 0.0)
        holder.tvDailyCost.text = String.format("¥%.2f/天", cost.dailyCost)
        
        holder.pbProgress.progress = cost.progress
        holder.tvProgressText.text = "回本进度: ${cost.progress}%"
        
        holder.tvDaysUsed.text = "${cost.daysUsed}"
        holder.tvEstimatedDate.text = "💡 预计回本 ${cost.breakEvenDate}"
        
        // New fields
        holder.tvTagCategory.text = "电子设备" // TODO: Map category ID to name
        holder.tvTagStatus.text = if (item.status == "using") "使用中" else "归档"
        holder.tvTagStatus.setTextColor(if (item.status == "using") 0xFFFF9800.toInt() else 0xFF999999.toInt())
        holder.tvTagStatus.setBackgroundResource(if (item.status == "using") R.drawable.bg_tag_orange else R.drawable.bg_tag_green) // Reuse green for archive or create gray
        
        holder.tvBuyDate.text = "📅 ${item.buyDate}"
        
        // Calculate ROI date (Buy Date + ROI Cycle)
        holder.tvRoiDate.text = "⏳ 推算到期 ${cost.estimatedEndDate}"
    }

    override fun getItemCount() = displayList.size
}
