package com.example.toxicfitness

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.toxicfitness.repository.Repository
import com.example.toxicfitness.viewmodel.ApiTestViewModel
import com.example.toxicfitness.viewmodel.ApiTestViewModelFactory

class ApiTestActivity : AppCompatActivity() {

    private val repository = Repository()
    private val viewModel: ApiTestViewModel by viewModels {
        ApiTestViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_test)

        val tvResult = findViewById<TextView>(R.id.tvResult)
        val btnTestApi = findViewById<Button>(R.id.btnTestApi)

        btnTestApi.setOnClickListener {
            tvResult.text = "Testing API connection..."
            viewModel.testApiConnection { result ->
                tvResult.text = result
            }
        }
    }
}
