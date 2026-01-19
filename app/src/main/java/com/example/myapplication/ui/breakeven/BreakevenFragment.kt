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
import com.example.myapplication.data.entity.Goods
import com.google.android.material.floatingactionbutton.FloatingActionButton

class BreakevenFragment : Fragment() {

    private val viewModel: BreakevenViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_breakeven, container, false)
        val rv = view.findViewById<RecyclerView>(R.id.rv_goods)
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add)

        rv.layoutManager = LinearLayoutManager(context)
        val adapter = GoodsAdapter()
        rv.adapter = adapter

        viewModel.allGoods.observe(viewLifecycleOwner) { goods ->
            adapter.submitList(goods)
        }
        
        // Init categories if empty
        viewModel.initCategories()

        fab.setOnClickListener {
            // Demo: Add a mock item directly for now, later implement AddGoodsFragment
            val mock = Goods(
                name = "Test Item ${System.currentTimeMillis() % 100}",
                type = "roi",
                categoryId = "1",
                expireEnabled = false,
                expireDate = null,
                buyDate = "2024-01-01",
                buyPrice = 299.0,
                roiCycleDays = 365
            )
            viewModel.addGoods(mock)
            Toast.makeText(context, "Added mock item", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}

class GoodsAdapter : RecyclerView.Adapter<GoodsAdapter.ViewHolder>() {
    private var list: List<Goods> = emptyList()

    fun submitList(newList: List<Goods>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_name)
        val price: TextView = view.findViewById(R.id.tv_price)
        val date: TextView = view.findViewById(R.id.tv_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_goods, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.name.text = item.name
        holder.price.text = if (item.buyPrice != null) "¥${item.buyPrice}" else "No Price"
        holder.date.text = item.buyDate
    }

    override fun getItemCount() = list.size
}
