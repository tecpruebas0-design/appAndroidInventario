package com.example.feliznavidad

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class EditarProductoActivity : AppCompatActivity() {

    private lateinit var etCodigo: EditText
    private lateinit var etNombre: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etPrecioCompra: EditText
    private lateinit var etPrecioVenta: EditText
    private lateinit var etStock: EditText
    private lateinit var etStockMinimo: EditText
    private lateinit var btnActualizar: Button

    private var idProducto: Int = 0
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_producto)

        // Referencias
        etCodigo = findViewById(R.id.etCodigo)
        etNombre = findViewById(R.id.etNombre)
        etDescripcion = findViewById(R.id.etDescripcion)
        etPrecioCompra = findViewById(R.id.etPrecioCompra)
        etPrecioVenta = findViewById(R.id.etPrecioVenta)
        etStock = findViewById(R.id.etStock)
        etStockMinimo = findViewById(R.id.etStockMinimo)
        btnActualizar = findViewById(R.id.btnActualizar)

        // Obtener datos enviados desde Dashboard
        idProducto = intent.getIntExtra("id_producto", 0)
        etCodigo.setText(intent.getStringExtra("codigo_barra"))
        etNombre.setText(intent.getStringExtra("nombre_producto"))
        etDescripcion.setText(intent.getStringExtra("descripcion"))
        etPrecioCompra.setText(intent.getDoubleExtra("precio_compra", 0.0).toString())
        etPrecioVenta.setText(intent.getDoubleExtra("precio_venta", 0.0).toString())
        etStock.setText(intent.getIntExtra("stock_actual", 0).toString())
        etStockMinimo.setText(intent.getIntExtra("stock_minimo", 0).toString())

        btnActualizar.setOnClickListener {
            actualizarProducto()
        }
    }

    private fun actualizarProducto() {
        val url = "http://192.168.3.13/inventario/php/api_actualizar_producto.php"

        val formBody = FormBody.Builder()
            .add("id_producto", idProducto.toString())
            .add("codigo_barra", etCodigo.text.toString())
            .add("nombre_producto", etNombre.text.toString())
            .add("descripcion", etDescripcion.text.toString())
            .add("precio_compra", etPrecioCompra.text.toString())
            .add("precio_venta", etPrecioVenta.text.toString())
            .add("stock_actual", etStock.text.toString())
            .add("stock_minimo", etStockMinimo.text.toString())
            .build()

        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@EditarProductoActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@EditarProductoActivity, "Producto actualizado correctamente", Toast.LENGTH_SHORT).show()
                        finish() // volver al dashboard
                    } else {
                        Toast.makeText(this@EditarProductoActivity, "Error: $body", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}
