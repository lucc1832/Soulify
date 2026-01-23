package com.example.myapplication.ui.breakeven

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entity.Category
import com.example.myapplication.data.entity.Goods
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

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
    
    // Toggles
    private lateinit var btnToggleExpiration: LinearLayout
    private lateinit var tvToggleExpiration: TextView
    private lateinit var btnToggleCost: LinearLayout
    private lateinit var tvToggleCost: TextView
    
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var layoutCategorySection: LinearLayout
    
    private var isCostMode = false // Default to Expiration mode as per screenshot? User said "Expiration... opens automatically". Let's stick to user's flow.
    // Actually user input implies they want clear distinction. I'll default to Expiration (isCostMode=false) or keep as is.
    // Let's keep isCostMode = false (Expiration) as default if that matches the screenshot, but I'll stick to variable init.
    
    private var currentFilterStatus: String? = null // null = All, "using", "archived" (Cost) or "not_expired", "expired" (Expiration)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_breakeven, container, false)
        
        initViews(view)
        setupRecyclerViews(view)
        setupTabs()
        setupTopToggles()
        observeData()
        
        // Init categories if empty (Demo purpose)
        viewModel.initCategories()

        view.findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            // Pass current mode to Dialog
            val type = if (isCostMode) "roi" else "expire"
            val dialog = AddGoodsDialogFragment.newInstance(type)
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
        
        btnToggleExpiration = view.findViewById(R.id.btn_toggle_expiration)
        tvToggleExpiration = view.findViewById(R.id.tv_toggle_expiration)
        btnToggleCost = view.findViewById(R.id.btn_toggle_cost)
        tvToggleCost = view.findViewById(R.id.tv_toggle_cost)
        
        fabAdd = view.findViewById(R.id.fab_add)
        layoutCategorySection = view.findViewById(R.id.layout_category_section)
        
        view.findViewById<TextView>(R.id.tv_manage_categories).setOnClickListener {
            startActivity(Intent(context, CategoryManagementActivity::class.java))
        }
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

        // Swipe to delete
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val item = goodsAdapter.getItem(position)
                viewModel.deleteGoods(item)
                
                Snackbar.make(view, "已删除 ${item.name}", Snackbar.LENGTH_LONG)
                    .setAction("撤销") {
                        viewModel.addGoods(item)
                    }
                    .show()
            }
        }
        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(rvGoods)
    }
    
    private fun setupTopToggles() {
        val updateToggles = {
            val greenColor = ContextCompat.getColor(requireContext(), R.color.cost_green)
            val orangeColor = ContextCompat.getColor(requireContext(), R.color.expire_orange)
            val grayColor = 0xFF999999.toInt()

            if (isCostMode) {
                // Cost Mode (Green)
                tabActive.text = "使用中"
                tabArchived.text = "已归档"
                
                // Toggle Styles
                btnToggleCost.setBackgroundResource(R.drawable.bg_chip_white_rounded)
                tvToggleCost.setTextColor(greenColor) // Green text
                tvToggleCost.typeface = Typeface.DEFAULT_BOLD
                
                btnToggleExpiration.setBackgroundResource(0) // Transparent
                tvToggleExpiration.setTextColor(grayColor) // Gray text
                tvToggleExpiration.typeface = Typeface.DEFAULT
                
                // Theme Colors
                fabAdd.backgroundTintList = android.content.res.ColorStateList.valueOf(greenColor)
                layoutCategorySection.backgroundTintList = android.content.res.ColorStateList.valueOf(greenColor)
                
            } else {
                // Expiration Mode (Orange)
                tabActive.text = "未过期"
                tabArchived.text = "已过期"
                
                // Toggle Styles
                btnToggleExpiration.setBackgroundResource(R.drawable.bg_chip_white_rounded)
                tvToggleExpiration.setTextColor(orangeColor) // Orange text
                tvToggleExpiration.typeface = Typeface.DEFAULT_BOLD
                
                btnToggleCost.setBackgroundResource(0) // Transparent
                tvToggleCost.setTextColor(grayColor) // Gray text
                tvToggleCost.typeface = Typeface.DEFAULT
                
                // Theme Colors
                fabAdd.backgroundTintList = android.content.res.ColorStateList.valueOf(orangeColor)
                layoutCategorySection.backgroundTintList = android.content.res.ColorStateList.valueOf(orangeColor)
            }
            // Propagate mode to adapter
            goodsAdapter.setMode(isCostMode)
            // Re-filter list
            filterGoods()
        }
        
        // Initial state
        isCostMode = false // Start with Expiration
        updateToggles()
        
        btnToggleExpiration.setOnClickListener {
            if (isCostMode) {
                isCostMode = false
                updateToggles()
            }
        }
        
        btnToggleCost.setOnClickListener {
            if (!isCostMode) {
                isCostMode = true
                updateToggles()
            }
        }
    }
    
    private fun setupTabs() {
        val resetTabs = {
            tabAll.setBackgroundResource(0)
            tabActive.setBackgroundResource(0)
            tabArchived.setBackgroundResource(0)
            // Restore padding
            val paddingV = (6 * resources.displayMetrics.density).toInt()
            val paddingH = (12 * resources.displayMetrics.density).toInt()
            tabAll.setPadding(paddingH, paddingV, paddingH, paddingV)
            tabActive.setPadding(paddingH, paddingV, paddingH, paddingV)
            tabArchived.setPadding(paddingH, paddingV, paddingH, paddingV)
            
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
            currentFilterStatus = "active" // Generalized status key
            filterGoods()
        }
        
        tabArchived.setOnClickListener {
            selectTab(tabArchived)
            currentFilterStatus = "archived" // Generalized status key
            filterGoods()
        }
    }

    private fun observeData() {
        viewModel.allGoods.observe(viewLifecycleOwner) { goods ->
            updateHeader(goods)
            goodsAdapter.setAllGoods(goods)
            filterGoods()
            
            // Update list count
            view?.findViewById<TextView>(R.id.tv_list_count)?.text = "全部 · ${goodsAdapter.itemCount} 条"
        }
        
        viewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            categoryAdapter.submitList(categories)
        }
    }
    
    private fun filterGoods() {
        val all = goodsAdapter.getAllGoods()
        
        // 1. Filter by Mode (Type)
        val typeFiltered = if (isCostMode) {
            all.filter { it.type == "roi" }
        } else {
            all.filter { it.type == "expire" }
        }
        
        // 2. Filter by Tab Status
        val finalFiltered = if (currentFilterStatus == null) {
            typeFiltered
        } else {
            typeFiltered.filter { item ->
                if (isCostMode) {
                    // Cost Mode: using vs archived
                    if (currentFilterStatus == "active") item.status == "using"
                    else item.status == "archived"
                } else {
                    // Expiration Mode: Not Expired vs Expired
                    val isExpired = isItemExpired(item)
                    if (currentFilterStatus == "active") !isExpired // "Not Expired"
                    else isExpired // "Expired"
                }
            }
        }
        
        goodsAdapter.submitList(finalFiltered)
        view?.findViewById<TextView>(R.id.tv_list_count)?.text = "全部 · ${finalFiltered.size} 条"
        
        // Update Header Stats based on filtered list (or type filtered list?)
        // Usually stats show overview of the current mode
        updateHeader(typeFiltered) 
    }
    
    private fun isItemExpired(item: Goods): Boolean {
        if (item.expireDate.isNullOrEmpty()) return false
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = dateFormat.parse(item.expireDate) ?: return false
        return Date().after(date)
    }
    
    private fun updateHeader(goods: List<Goods>) {
        if (isCostMode) {
            // Cost Mode Stats
            var totalInvest = 0.0
            var maxDailyCost = 0.0
            var todayAmortization = 0.0
            
            goods.forEach { item ->
                val costResult = BreakevenUtils.calculateCost(item)
                totalInvest += (item.buyPrice ?: 0.0)
                if (costResult.dailyCost > maxDailyCost) maxDailyCost = costResult.dailyCost
                if (item.status == "using") todayAmortization += costResult.dailyCost
            }
            
            tvTotalInvest.text = String.format("¥%.2f", totalInvest)
            tvMaxDailyCost.text = String.format("最高日成本 ¥%.2f/天", maxDailyCost)
            tvTodayAmortization.text = String.format("今日摊销 ¥%.2f", todayAmortization)
            
            // Labels and Visibility
            view?.findViewById<TextView>(R.id.label_total_invest)?.text = "总资产"
            view?.findViewById<LinearLayout>(R.id.layout_today_amort)?.visibility = View.VISIBLE
            
        } else {
            // Expiration Mode Stats
            val totalCount = goods.size
            val expiringSoonCount = goods.count { 
                // Check if expiring in 30 days
                it.expireDate?.let { dateStr ->
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val date = sdf.parse(dateStr)
                    val diff = date.time - System.currentTimeMillis()
                    val days = TimeUnit.MILLISECONDS.toDays(diff)
                    days in 0..30
                } ?: false
            }
             
            tvTotalInvest.text = "${totalCount} 件" // Reusing view for Total Items
            tvMaxDailyCost.text = "30天内将到期 ${expiringSoonCount} 件" // Reusing view for Expiring Soon
            
            // Labels and Visibility
            view?.findViewById<TextView>(R.id.label_total_invest)?.text = "全部物品"
            view?.findViewById<LinearLayout>(R.id.layout_today_amort)?.visibility = View.GONE
        }
    }
}

class GoodsAdapter : RecyclerView.Adapter<GoodsAdapter.ViewHolder>() {
    private var allGoods: List<Goods> = emptyList()
    private var displayList: List<Goods> = emptyList()
    private var isCostMode = false

    fun setAllGoods(list: List<Goods>) {
        allGoods = list
    }
    
    fun getAllGoods() = allGoods

    fun submitList(newList: List<Goods>) {
        displayList = newList
        notifyDataSetChanged()
    }
    
    fun setMode(isCost: Boolean) {
        isCostMode = isCost
        notifyDataSetChanged()
    }
    
    fun getItem(position: Int): Goods {
        return displayList[position]
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_name)
        val tvPrice: TextView = view.findViewById(R.id.tv_price)
        val tvDailyCost: TextView = view.findViewById(R.id.tv_daily_cost)
        val pbProgress: android.widget.ProgressBar = view.findViewById(R.id.pb_progress)
        val tvProgressText: TextView = view.findViewById(R.id.tv_progress_text)
        
        // Right Box
        val layoutDaysUsed: LinearLayout = view.findViewById(R.id.layout_days_used)
        val tvDaysUsed: TextView = view.findViewById(R.id.tv_days_used)
        val tvDaysUsedLabel: TextView = layoutDaysUsed.getChildAt(1) as TextView // Hacky but works if index 1 is label
        
        val tvEstimatedDate: TextView = view.findViewById(R.id.tv_estimated_date)
        
        val tvTagCategory: TextView = view.findViewById(R.id.tv_tag_category)
        val tvTagStatus: TextView = view.findViewById(R.id.tv_tag_status)
        val tvBuyDate: TextView = view.findViewById(R.id.tv_buy_date)
        val tvRoiDate: TextView = view.findViewById(R.id.tv_roi_date)
        
        val vStatusBar: View = view.findViewById(R.id.v_status_bar)
        val layoutPriceCost: View = view.findViewById(R.id.layout_price_cost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_breakeven_goods, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = displayList[position]
        
        holder.tvName.text = item.name
        holder.tvTagCategory.text = "默认分类" // Placeholder
        
        if (isCostMode) {
            // === COST MODE ===
            val cost = BreakevenUtils.calculateCost(item)
            
            holder.vStatusBar.visibility = View.GONE
            holder.layoutPriceCost.visibility = View.VISIBLE
            
            holder.tvPrice.text = String.format("¥%.2f", item.buyPrice ?: 0.0)
            holder.tvDailyCost.text = String.format("¥%.2f/天", cost.dailyCost)
            holder.pbProgress.progress = cost.progress
            holder.tvProgressText.text = "回本进度: ${cost.progress}%"
            
            holder.tvDaysUsed.text = "${cost.daysUsed}"
            holder.tvDaysUsedLabel.text = "使用天数"
            holder.tvDaysUsed.setTextColor(0xFF00b894.toInt())
            
            holder.tvBuyDate.visibility = View.VISIBLE
            holder.tvBuyDate.text = "📅 ${item.buyDate}"
            
            holder.tvRoiDate.visibility = View.VISIBLE
            holder.tvRoiDate.text = "⏳ 推算到期 ${cost.estimatedEndDate}"
            holder.tvRoiDate.setTextColor(0xFF999999.toInt())
            
            holder.tvEstimatedDate.visibility = View.VISIBLE
            holder.tvEstimatedDate.text = "💡 预计回本 ${cost.breakEvenDate}"
            
            // Status Tag
            holder.tvTagStatus.visibility = View.VISIBLE
            holder.tvTagStatus.text = if (item.status == "using") "使用中" else "归档"
            holder.tvTagStatus.setTextColor(if (item.status == "using") 0xFFFF9800.toInt() else 0xFF999999.toInt())
            holder.tvTagStatus.setBackgroundResource(if (item.status == "using") R.drawable.bg_tag_orange else R.drawable.bg_tag_green)

        } else {
            // === EXPIRATION MODE ===
            holder.vStatusBar.visibility = View.VISIBLE
            holder.layoutPriceCost.visibility = View.GONE
            
            holder.tvEstimatedDate.visibility = View.GONE
            
            // Dates
            holder.tvBuyDate.visibility = View.VISIBLE
            holder.tvBuyDate.text = "购买日 ${item.buyDate}"
            
            holder.tvRoiDate.visibility = View.VISIBLE
            holder.tvRoiDate.text = "有效期至 ${item.expireDate ?: "未设置"}"
            holder.tvRoiDate.setTextColor(0xFF666666.toInt()) // Normal color
            
            // Tag
            holder.tvTagStatus.text = "未分类" // Or actual category
            holder.tvTagStatus.setTextColor(0xFF00b894.toInt())
            holder.tvTagStatus.setBackgroundResource(R.drawable.bg_tag_green)
            
            // Remaining Days Calculation
            val remainingDays = calculateRemainingDays(item.expireDate)
            holder.tvDaysUsed.text = "$remainingDays"
            holder.tvDaysUsedLabel.text = "剩余天数"
            
            if (remainingDays < 0) {
                 holder.tvDaysUsed.text = "已过期"
                 holder.tvDaysUsed.textSize = 14f
            } else {
                 holder.tvDaysUsed.textSize = 28f
            }
        }
    }
    
    private fun calculateRemainingDays(expireDateStr: String?): Long {
        if (expireDateStr.isNullOrEmpty()) return 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            val expireDate = sdf.parse(expireDateStr)
            val now = Date()
            val diff = expireDate.time - now.time
            TimeUnit.MILLISECONDS.toDays(diff)
        } catch (e: Exception) {
            0
        }
    }

    override fun getItemCount() = displayList.size
}
