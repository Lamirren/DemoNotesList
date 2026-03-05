package com.example.noteslist

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val button = findViewById<Button>(R.id.button_true)
        val image = findViewById<ImageView>(R.id.image)

        button.setOnClickListener {
            image.visibility = if (image.isVisible) View.GONE else View.VISIBLE
        }
    }
}