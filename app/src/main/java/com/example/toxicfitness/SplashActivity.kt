package com.example.toxicfitness

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Always start from LaunchScreen for testing
        startActivity(Intent(this, LaunchScreen::class.java))
        finish()
    }
}
