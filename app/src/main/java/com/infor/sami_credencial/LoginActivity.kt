package com.infor.sami_credencial

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.regex.Pattern

class LoginActivity : AppCompatActivity() {

    public lateinit var tipDoc: Spinner
    public lateinit var etUsuario: EditText
    public lateinit var etPassword: EditText
    public lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        tipDoc = findViewById(R.id.tipDoc)
        etUsuario = findViewById(R.id.etUsuario)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)

        // Adaptador del spinner con los valores del array
        ArrayAdapter.createFromResource(
            this,
            R.array.tipos_documento,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            tipDoc.adapter = adapter
        }

        btnLogin.setOnClickListener {
            val tipoDoc = tipDoc.selectedItem.toString()
            val usuario = etUsuario.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (usuario.isNotEmpty() && password.isNotEmpty()) {
                val executor = Executors.newSingleThreadExecutor()
                executor.execute {
                    makeDigestAuthRequest(usuario, password, tipoDoc)
                }
            } else {
                Log.e("LoginActivity", "Faltan datos")
            }
        }
    }

    private fun makeDigestAuthRequest(usuario: String, password: String, tipoDoc: String) {
        val username = "informatica"
        val passApi = "Circulo_Infoapi_info-2020"
        val urlString = "http://cmatanza.duckdns.org:81/afiapi/g/numdoc/$usuario/tipdoc/$tipoDoc"

        try {
            val url = URL(urlString)

            val conn1 = url.openConnection() as HttpURLConnection
            conn1.requestMethod = "GET"
            val responseCode1 = conn1.responseCode

            if (responseCode1 == 401) {
                val authHeader = conn1.getHeaderField("WWW-Authenticate")

                if (authHeader != null && authHeader.startsWith("Digest")) {
                    val authParams = parseAuthHeader(authHeader)

                    val uri = url.path
                    val method = "GET"
                    val realm = authParams["realm"] ?: return
                    val nonce = authParams["nonce"] ?: return
                    val qop = authParams["qop"] ?: "auth"
                    val opaque = authParams["opaque"]
                    val nc = "00000001"
                    val cnonce = "abcdef123456"

                    val ha1 = md5("$username:$realm:$passApi")
                    val ha2 = md5("$method:$uri")
                    val response = md5("$ha1:$nonce:$nc:$cnonce:$qop:$ha2")

                    val authHeaderValue = buildString {
                        append("Digest ")
                        append("username=\"$username\", ")
                        append("realm=\"$realm\", ")
                        append("nonce=\"$nonce\", ")
                        append("uri=\"$uri\", ")
                        append("qop=$qop, ")
                        append("nc=$nc, ")
                        append("cnonce=\"$cnonce\", ")
                        append("response=\"$response\"")
                        if (opaque != null) append(", opaque=\"$opaque\"")
                    }

                    val conn2 = url.openConnection() as HttpURLConnection
                    conn2.requestMethod = "GET"
                    conn2.setRequestProperty("Authorization", authHeaderValue)

                    val responseCode2 = conn2.responseCode
                    val reader = BufferedReader(InputStreamReader(
                        if (responseCode2 in 200..299)
                            conn2.inputStream
                        else
                            conn2.errorStream
                    ))
                    val responseText = reader.readText()
                    reader.close()

                    Log.d("DigestAuth", "Código: $responseCode2")
                    Log.d("DigestAuth", "Respuesta: $responseText")

                    val intent = Intent(this@LoginActivity, MostrarCredencialActivity::class.java)
                    intent.putExtra("respuesta_api", responseText)
                    intent.putExtra("usuario_ingresado", usuario)
                    intent.putExtra("tipo_doc_ingresado", tipoDoc)

                    runOnUiThread {
                        startActivity(intent)
                    }
                }
            }

        } catch (e: Exception) {
            Log.e("DigestAuth", "Error: ${e.message}")
        }
    }

    private fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun parseAuthHeader(header: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val pattern = Pattern.compile("(\\w+)=\"([^\"]*)\"")
        val matcher = pattern.matcher(header)
        while (matcher.find()) {
            map[matcher.group(1)] = matcher.group(2)
        }
        return map
    }
}
