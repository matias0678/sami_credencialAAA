package com.infor.sami_credencial

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnIngresar: Button = findViewById(R.id.btnIngresar)

        btnIngresar.setOnClickListener {
            // Ejemplo: ir a otra Activity llamada "MostrarCredencialActivity"
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}