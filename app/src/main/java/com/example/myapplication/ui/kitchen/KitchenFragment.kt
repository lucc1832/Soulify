package com.example.myapplication.ui.kitchen

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entity.Dish

class KitchenFragment : Fragment() {
    private val viewModel: KitchenViewModel by viewModels()
    private val categories = listOf(
        "hot" to "热菜", "cold" to "凉菜", "soup" to "汤羹", 
        "staple" to "主食", "hotpot" to "火锅"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_kitchen, container, false)
        val rvCat = view.findViewById<RecyclerView>(R.id.rv_categories)
        val rvDish = view.findViewById<RecyclerView>(R.id.rv_dishes)

        // Categories
        rvCat.layoutManager = LinearLayoutManager(context)
        rvCat.adapter = CategoryAdapter(categories) { catId ->
            viewModel.setCategory(catId)
        }

        // Dishes
        rvDish.layoutManager = LinearLayoutManager(context)
        val dishAdapter = DishAdapter()
        rvDish.adapter = dishAdapter

        viewModel.currentDishes.observe(viewLifecycleOwner) { list ->
            dishAdapter.submitList(list)
        }
        
        viewModel.initMocks()
        
        return view
    }
}

class CategoryAdapter(
    private val items: List<Pair<String, String>>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {
    
    private var selectedPos = 0

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_cat_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_kitchen_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (id, name) = items[position]
        holder.name.text = name
        
        if (selectedPos == position) {
            holder.itemView.setBackgroundColor(Color.WHITE)
            holder.name.setTextColor(Color.parseColor("#6b5cff"))
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#F0F0F0"))
            holder.name.setTextColor(Color.BLACK)
        }

        holder.itemView.setOnClickListener {
            val prev = selectedPos
            selectedPos = holder.adapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedPos)
            onClick(id)
        }
    }

    override fun getItemCount() = items.size
}

class DishAdapter : RecyclerView.Adapter<DishAdapter.ViewHolder>() {
    private var list: List<Dish> = emptyList()

    fun submitList(newList: List<Dish>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_dish_name)
        val desc: TextView = view.findViewById(R.id.tv_dish_desc)
        val price: TextView = view.findViewById(R.id.tv_dish_price)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_kitchen_dish, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.name.text = item.name
        holder.desc.text = item.description
        holder.price.text = "¥${item.price}"
    }

    override fun getItemCount() = list.size
}
