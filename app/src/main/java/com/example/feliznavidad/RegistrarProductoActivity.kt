package com.example.feliznavidad

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class RegistrarProductoActivity : AppCompatActivity() {

    private lateinit var etCodigo: EditText
    private lateinit var etNombre: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etPrecioCompra: EditText
    private lateinit var etPrecioVenta: EditText
    private lateinit var etStockActual: EditText
    private lateinit var etStockMinimo: EditText
    private lateinit var btnRegistrar: Button

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registrar_producto)

        // Inicializar campos
        etCodigo = findViewById(R.id.etCodigo)
        etNombre = findViewById(R.id.etNombre)
        etDescripcion = findViewById(R.id.etDescripcion)
        etPrecioCompra = findViewById(R.id.etPrecioCompra)
        etPrecioVenta = findViewById(R.id.etPrecioVenta)
        etStockActual = findViewById(R.id.etStockActual)
        etStockMinimo = findViewById(R.id.etStockMinimo)
        btnRegistrar = findViewById(R.id.btnRegistrarProducto)

        btnRegistrar.setOnClickListener {
            val codigo = etCodigo.text.toString().trim()
            val nombre = etNombre.text.toString().trim()
            val descripcion = etDescripcion.text.toString().trim()
            val precioCompra = etPrecioCompra.text.toString().trim()
            val precioVenta = etPrecioVenta.text.toString().trim()
            val stockActual = etStockActual.text.toString().trim()
            val stockMinimo = etStockMinimo.text.toString().trim()

            if (nombre.isEmpty() || precioCompra.isEmpty() || precioVenta.isEmpty() || stockActual.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos obligatorios", Toast.LENGTH_SHORT).show()
            } else {
                registrarProducto(
                    codigo,
                    nombre,
                    descripcion,
                    precioCompra,
                    precioVenta,
                    stockActual,
                    stockMinimo
                )
            }
        }
    }

    private fun registrarProducto(
        codigo: String,
        nombre: String,
        descripcion: String,
        precioCompra: String,
        precioVenta: String,
        stockActual: String,
        stockMinimo: String
    ) {
        val url = "http://192.168.3.13/inventario/php/api_registrar_producto.php"

        val formBody = FormBody.Builder()
            .add("codigo_barra", codigo)
            .add("nombre_producto", nombre)
            .add("descripcion", descripcion)
            .add("precio_compra", precioCompra)
            .add("precio_venta", precioVenta)
            .add("stock_actual", stockActual)
            .add("stock_minimo", if (stockMinimo.isEmpty()) "10" else stockMinimo)
            .build()

        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@RegistrarProductoActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.let { responseBody ->
                    val json = org.json.JSONObject(responseBody.string())
                    runOnUiThread {
                        if (json.getString("status") == "success") {
                            Toast.makeText(this@RegistrarProductoActivity, json.getString("message"), Toast.LENGTH_LONG).show()
                            limpiarCampos()
                        } else {
                            Toast.makeText(this@RegistrarProductoActivity, json.getString("message"), Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        })
    }

    private fun limpiarCampos() {
        etCodigo.text.clear()
        etNombre.text.clear()
        etDescripcion.text.clear()
        etPrecioCompra.text.clear()
        etPrecioVenta.text.clear()
        etStockActual.text.clear()
        etStockMinimo.text.clear()
    }
}
