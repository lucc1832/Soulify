package com.example.myapplication.ui.breakeven

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.activityViewModels
import com.example.myapplication.R
import com.example.myapplication.data.entity.Goods
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddGoodsDialogFragment : BottomSheetDialogFragment() {

    private val viewModel: BreakevenViewModel by activityViewModels()

    // UI Components
    private lateinit var llTypeExpire: LinearLayout
    private lateinit var llTypeCost: LinearLayout
    private lateinit var ivTypeExpireCheck: ImageView
    private lateinit var ivTypeCostCheck: ImageView

    private lateinit var etName: EditText
    
    private lateinit var llCategory: LinearLayout
    private lateinit var tvCategory: TextView
    
    private lateinit var switchExpire: SwitchCompat
    private lateinit var llExpireDateRow: LinearLayout
    private lateinit var tvExpireDate: TextView
    
    private lateinit var switchPrice: SwitchCompat
    private lateinit var llPriceInputRow: LinearLayout
    private lateinit var etPrice: EditText
    
    private lateinit var tvBuyDate: TextView
    
    private lateinit var llStatusUsing: LinearLayout
    private lateinit var llStatusArchived: LinearLayout
    private lateinit var ivStatusUsingCheck: ImageView
    private lateinit var ivStatusArchivedCheck: ImageView
    
    private lateinit var etChannel: EditText
    
    private lateinit var btnSave: Button

    // State
    private var selectedType = "expire" // "expire" or "roi"
    private var selectedStatus = "using" // "using" or "archived"
    private var selectedCategoryId = "1" // Default
    private var expireDateVal: Calendar? = null
    private var buyDateVal: Calendar = Calendar.getInstance()

    companion object {
        fun newInstance(initialType: String): AddGoodsDialogFragment {
            val args = Bundle()
            args.putString("initial_type", initialType)
            val fragment = AddGoodsDialogFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_goods, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Handle arguments
        arguments?.getString("initial_type")?.let { type ->
            selectedType = type
        }
        
        initViews(view)
        setupListeners()
        updateTypeUI()
        updateStatusUI()
        updateDatesUI()
        
        // Apply logic based on initial type
        if (selectedType == "roi") {
            switchPrice.isChecked = true
            switchExpire.isChecked = false
            llPriceInputRow.visibility = View.VISIBLE
            llExpireDateRow.visibility = View.GONE
        } else {
            // expire
            switchPrice.isChecked = false
            switchExpire.isChecked = true
            llPriceInputRow.visibility = View.GONE
            llExpireDateRow.visibility = View.VISIBLE
        }
    }

    private fun initViews(view: View) {
        llTypeExpire = view.findViewById(R.id.ll_type_expire)
        llTypeCost = view.findViewById(R.id.ll_type_cost)
        ivTypeExpireCheck = view.findViewById(R.id.iv_type_expire_check)
        ivTypeCostCheck = view.findViewById(R.id.iv_type_cost_check)

        etName = view.findViewById(R.id.et_name)
        
        llCategory = view.findViewById(R.id.ll_category)
        tvCategory = view.findViewById(R.id.tv_category)
        
        switchExpire = view.findViewById(R.id.switch_expire)
        llExpireDateRow = view.findViewById(R.id.ll_expire_date_row)
        tvExpireDate = view.findViewById(R.id.tv_expire_date)
        
        switchPrice = view.findViewById(R.id.switch_price)
        llPriceInputRow = view.findViewById(R.id.ll_price_input_row)
        etPrice = view.findViewById(R.id.et_price)
        
        tvBuyDate = view.findViewById(R.id.tv_buy_date)
        
        llStatusUsing = view.findViewById(R.id.ll_status_using)
        llStatusArchived = view.findViewById(R.id.ll_status_archived)
        ivStatusUsingCheck = view.findViewById(R.id.iv_status_using_check)
        ivStatusArchivedCheck = view.findViewById(R.id.iv_status_archived_check)
        
        etChannel = view.findViewById(R.id.et_channel)
        
        btnSave = view.findViewById(R.id.btn_save)
    }

    private fun setupListeners() {
        // Type Selection
        llTypeExpire.setOnClickListener {
            selectedType = "expire"
            updateTypeUI()
        }
        llTypeCost.setOnClickListener {
            selectedType = "roi"
            updateTypeUI()
            // If ROI is selected, Price should default to ON
            switchPrice.isChecked = true
            llPriceInputRow.visibility = View.VISIBLE
        }

        // Category (Mock selection for now)
        llCategory.setOnClickListener {
            // TODO: Show category picker
            Toast.makeText(context, "选择分类功能待开发", Toast.LENGTH_SHORT).show()
        }

        // Expire Switch
        switchExpire.setOnCheckedChangeListener { _, isChecked ->
            llExpireDateRow.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        // Expire Date Picker
        tvExpireDate.setOnClickListener {
            showDatePicker(expireDateVal ?: Calendar.getInstance()) { cal ->
                expireDateVal = cal
                updateDatesUI()
            }
        }
        
        // Price Switch
        switchPrice.setOnCheckedChangeListener { _, isChecked ->
            llPriceInputRow.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        // Buy Date Picker
        tvBuyDate.setOnClickListener {
            showDatePicker(buyDateVal) { cal ->
                buyDateVal = cal
                updateDatesUI()
            }
        }

        // Status Selection
        llStatusUsing.setOnClickListener {
            selectedStatus = "using"
            updateStatusUI()
        }
        llStatusArchived.setOnClickListener {
            selectedStatus = "archived"
            updateStatusUI()
        }

        // Save Button
        btnSave.setOnClickListener {
            saveGoods()
        }
    }
    
    private fun showDatePicker(initialDate: Calendar, onDateSelected: (Calendar) -> Unit) {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance()
                cal.set(year, month, dayOfMonth)
                onDateSelected(cal)
            },
            initialDate.get(Calendar.YEAR),
            initialDate.get(Calendar.MONTH),
            initialDate.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun updateTypeUI() {
        if (selectedType == "expire") {
            ivTypeExpireCheck.setImageResource(R.drawable.ic_check_circle_filled)
            ivTypeCostCheck.setImageResource(R.drawable.ic_circle_outline)
        } else {
            ivTypeExpireCheck.setImageResource(R.drawable.ic_circle_outline)
            ivTypeCostCheck.setImageResource(R.drawable.ic_check_circle_filled)
        }
    }

    private fun updateStatusUI() {
        if (selectedStatus == "using") {
            ivStatusUsingCheck.setImageResource(R.drawable.ic_check_circle_filled)
            ivStatusArchivedCheck.setImageResource(R.drawable.ic_circle_outline)
        } else {
            ivStatusUsingCheck.setImageResource(R.drawable.ic_circle_outline)
            ivStatusArchivedCheck.setImageResource(R.drawable.ic_check_circle_filled)
        }
    }
    
    private fun updateDatesUI() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        tvBuyDate.text = dateFormat.format(buyDateVal.time)
        
        if (expireDateVal != null) {
            tvExpireDate.text = dateFormat.format(expireDateVal!!.time)
            tvExpireDate.setTextColor(0xFF333333.toInt())
        } else {
            tvExpireDate.text = "请选择日期 >"
            tvExpireDate.setTextColor(0xFF666666.toInt())
        }
    }

    private fun saveGoods() {
        val name = etName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(context, "请输入物品名称", Toast.LENGTH_SHORT).show()
            return
        }

        val expireEnabled = switchExpire.isChecked
        val expireDateStr = if (expireEnabled && expireDateVal != null) {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(expireDateVal!!.time)
        } else {
            null
        }
        
        val priceEnabled = switchPrice.isChecked
        val price = if (priceEnabled) {
            etPrice.text.toString().toDoubleOrNull()
        } else {
            null
        }
        
        val buyDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(buyDateVal.time)
        val channel = etChannel.text.toString().trim()

        val goods = Goods(
            name = name,
            type = selectedType,
            categoryId = selectedCategoryId,
            expireEnabled = expireEnabled,
            expireDate = expireDateStr,
            buyDate = buyDateStr,
            buyPrice = price,
            roiCycleDays = 365, // Default for now, maybe add input later
            status = selectedStatus,
            channel = channel
        )

        viewModel.addGoods(goods)
        dismiss()
        Toast.makeText(context, "已添加: $name", Toast.LENGTH_SHORT).show()
    }
}