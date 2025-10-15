package com.example.feliznavidad

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var correo: EditText
    private lateinit var contrasena: EditText
    private lateinit var loginBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        correo = findViewById(R.id.correo)
        contrasena = findViewById(R.id.contrasena)
        loginBtn = findViewById(R.id.login)

        loginBtn.setOnClickListener {
            val user = correo.text.toString().trim()
            val pass = contrasena.text.toString().trim()

            if (user.isNotEmpty() && pass.isNotEmpty()) {
                login(user, pass)
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun login(user: String, pass: String) {
        val client = OkHttpClient()
        val url = "http://192.168.3.13/inventario/php/api_login.php"

        val formBody = FormBody.Builder()
            .add("username", user)
            .add("password", pass)
            .build()

        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.let { responseBody ->
                    val json = JSONObject(responseBody.string())
                    runOnUiThread {
                        if (json.getString("status") == "success") {
                            val nombre = json.getString("nombre_usuario")
                            Toast.makeText(this@MainActivity, "Bienvenido $nombre", Toast.LENGTH_LONG).show()

                            // 👉 Redirigir a DashboardActivity
                            val intent = Intent(this@MainActivity, DashboardActivity::class.java)
                            startActivity(intent)
                            finish() // opcional: evita volver atrás al login
                        } else {
                            Toast.makeText(this@MainActivity, json.getString("message"), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }
}
