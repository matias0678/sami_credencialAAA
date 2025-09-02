package com.infor.sami_credencial


import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MostrarCredencialActivity : AppCompatActivity() {
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mostrar_credencial)

//        val textView = findViewById<TextView>(R.id.textViewRespuesta)
        progressBar = findViewById(R.id.progressBarTimer)

        val tvNombre = findViewById<TextView>(R.id.textViewNombre)
        val tvTipDoc = findViewById<TextView>(R.id.textViewTipDoc)
        val tvNumDoc = findViewById<TextView>(R.id.textViewNumDoc)
        val tvNumero = findViewById<TextView>(R.id.textViewNumero)
        val tvPlan = findViewById<TextView>(R.id.textViewPlan)
        val tvBaja = findViewById<TextView>(R.id.textViewBaja)

        // Configurar el máximo de la barra (15 segundos)
        progressBar.max = 15000
        // Recuperar el JSON desde el Intent
        val respuesta = intent.getStringExtra("respuesta_api")

        if (respuesta != null) {
            try {
                val json = JSONObject(respuesta)
                val data = json.getJSONObject("data")
                val credencial = data.getJSONObject("credencial")

                val nombre = credencial.getString("nombre")
                val tipDoc = credencial.getString("tipdoc")
                val numDoc = credencial.getString("numdoc")
                val numero = credencial.getString("numero")
                val plan = credencial.getString("plan_nombre")
                val baja = credencial.getString("fecha_baja_html")

                tvNombre.text = "$nombre"
                tvTipDoc.text = "$tipDoc"
                tvNumDoc.text = "$numDoc"
                tvNumero.text = "$numero"
                tvPlan.text = "$plan"
                if(baja == ""){
                    tvBaja.text = "Activo"
                }else{
                    tvBaja.text = "Inactivo"
                }

                // Iniciar el temporizador , desactivado mientras se desarrolla la app
                //startTimer()
            } catch (e: Exception) {
                tvNumero.text = "Error al parsear JSON"
                tvNombre.text = e.message
            }
        } else {
            tvNumero.text = "No se recibió respuesta"
            tvNombre.text = ""
        }

    }
    private fun startTimer() {
        object : CountDownTimer(15000, 100) { // 15 seg, tick cada 1 seg
            override fun onTick(millisUntilFinished: Long) {
                // Actualizar la barra
                progressBar.progress = millisUntilFinished.toInt()
            }

            override fun onFinish() {
                // Cuando termine, la barra queda en 0
                progressBar.progress = 0

                // Volver a la Activity principal
                // finish()
            }
        }.start()
    }
}
