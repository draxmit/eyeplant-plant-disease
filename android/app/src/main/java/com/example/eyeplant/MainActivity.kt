package com.example.eyeplant

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var ll : LinearLayout;
    private lateinit var img : ImageView;
    private lateinit var TVTitle : TextView;
    private lateinit var TVmascotchat : TextView
    private lateinit var chat : ImageView;
    private lateinit var mascot : ImageView;
    private lateinit var button : Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        ll  = findViewById(R.id.screen)
        img = findViewById(R.id.Logo)
        TVTitle = findViewById(R.id.title)
        TVmascotchat = findViewById(R.id.chat_mascot)
        chat = findViewById(R.id.chat)
        mascot = findViewById(R.id.mascot)
        button = findViewById(R.id.next);
        ll.setOnClickListener{
            val fadeOut = ObjectAnimator.ofFloat(ll, View.ALPHA, 1f, 0f)
            val fadeOut2 = ObjectAnimator.ofFloat(img, View.ALPHA, 1f, 0f)
            val fadeOut3 = ObjectAnimator.ofFloat(TVTitle, View.ALPHA, 1f, 0f)

            AnimatorSet().apply {
                playTogether(fadeOut, fadeOut2, fadeOut3)
                duration = 500
                start()
            }

            ll.isEnabled = false;
            ll.isClickable = false
            button.isEnabled = true;

            val fadeIn = ObjectAnimator.ofFloat(button, View.ALPHA, 0f, 1f)
            val fadeIn2 = ObjectAnimator.ofFloat(TVmascotchat, View.ALPHA, 0f, 1f)
            val fadeIn3 = ObjectAnimator.ofFloat(chat, View.ALPHA, 0f, 1f)
            val fadeIn4 = ObjectAnimator.ofFloat(button, View.ALPHA, 0f, 1f)
            val fadeIn5 = ObjectAnimator.ofFloat(mascot, View.ALPHA, 0f, 1f)

            AnimatorSet().apply {
                playTogether(fadeIn, fadeIn2,
                    fadeIn3,
                    fadeIn4, fadeIn5)
                duration = 500
                start()
            }
        }
        button.setOnClickListener{
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}