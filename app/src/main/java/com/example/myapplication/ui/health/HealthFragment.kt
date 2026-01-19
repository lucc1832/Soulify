package com.example.myapplication.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myapplication.R

class HealthFragment : Fragment() {
    private val viewModel: HealthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_health, container, false)
        val chart = view.findViewById<TrendChartView>(R.id.chart_view)
        val etWeight = view.findViewById<EditText>(R.id.et_weight)
        val btnRecord = view.findViewById<Button>(R.id.btn_record)
        val btnSwitch = view.findViewById<Button>(R.id.btn_switch_user)
        val tvBmi = view.findViewById<TextView>(R.id.tv_bmi)

        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            btnSwitch.text = "Current: $user (Switch)"
            
            viewModel.getRecords(user).observe(viewLifecycleOwner) { records ->
                chart.setData(records)
                
                if (records.isNotEmpty()) {
                    val last = records.last()
                    // Mock height 175cm for demo
                    val bmi = viewModel.calculateBmi(last.weight, 175.0)
                    tvBmi.text = String.format("BMI: %.1f (Based on 175cm)", bmi)
                }
            }
        }

        btnRecord.setOnClickListener {
            val w = etWeight.text.toString().toDoubleOrNull()
            if (w != null) {
                viewModel.addRecord(w, "normal")
                etWeight.text.clear()
                Toast.makeText(context, "Recorded!", Toast.LENGTH_SHORT).show()
            }
        }

        btnSwitch.setOnClickListener {
            viewModel.switchUser()
        }

        return view
    }
}
