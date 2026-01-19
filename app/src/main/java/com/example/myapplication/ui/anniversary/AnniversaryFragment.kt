package com.example.myapplication.ui.anniversary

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
import com.example.myapplication.data.entity.AnniversaryEvent
import com.example.myapplication.utils.DateUtils
import com.example.myapplication.utils.EmotionUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton

class AnniversaryFragment : Fragment() {
    private val viewModel: AnniversaryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_anniversary, container, false)
        val rv = view.findViewById<RecyclerView>(R.id.rv_events)
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add)

        rv.layoutManager = LinearLayoutManager(context)
        val adapter = AnniversaryAdapter()
        rv.adapter = adapter

        viewModel.allEvents.observe(viewLifecycleOwner) { events ->
            adapter.submitList(events)
        }

        fab.setOnClickListener {
            // Mock add
            val event = AnniversaryEvent(
                title = "New Year",
                date = "2027-01-01",
                isImportant = true
            )
            viewModel.addEvent(event)
            Toast.makeText(context, "Added Event", Toast.LENGTH_SHORT).show()
        }
        
        return view
    }
}

class AnniversaryAdapter : RecyclerView.Adapter<AnniversaryAdapter.ViewHolder>() {
    private var list: List<AnniversaryEvent> = emptyList()

    fun submitList(newList: List<AnniversaryEvent>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tv_event_title)
        val date: TextView = view.findViewById(R.id.tv_event_date)
        val days: TextView = view.findViewById(R.id.tv_days)
        val emotion: TextView = view.findViewById(R.id.tv_emotion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_anniversary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.title.text = item.title
        holder.date.text = item.date
        
        val days = DateUtils.calcEventDays(item.date)
        holder.days.text = "$days Days"
        holder.emotion.text = EmotionUtils.getEventEmotion(days)
    }

    override fun getItemCount() = list.size
}
