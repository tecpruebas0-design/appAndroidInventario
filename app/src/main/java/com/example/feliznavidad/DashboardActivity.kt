package com.example.feliznavidad

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.feliznavidad.adapter.ProductoAdapter
import com.example.feliznavidad.model.Producto
import okhttp3.*
import okhttp3.FormBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class DashboardActivity : AppCompatActivity(), ProductoAdapter.OnItemClickListener {

    private lateinit var recyclerProductos: RecyclerView
    private lateinit var btnRegistrarProducto: Button
    private val listaProductos = mutableListOf<Producto>()
    private lateinit var adapter: ProductoAdapter

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        recyclerProductos = findViewById(R.id.recyclerProductos)
        btnRegistrarProducto = findViewById(R.id.btnAbrirRegistrarProducto)

        recyclerProductos.layoutManager = LinearLayoutManager(this)
        adapter = ProductoAdapter(listaProductos, this) // Pasamos this porque implementa OnItemClickListener
        recyclerProductos.adapter = adapter

        btnRegistrarProducto.setOnClickListener {
            val intent = Intent(this, RegistrarProductoActivity::class.java)
            startActivity(intent)
        }

        obtenerProductos()
    }

    override fun onResume() {
        super.onResume()
        // Refrescar la lista al regresar
        obtenerProductos()
    }

    private fun obtenerProductos() {
        val url = "http://192.168.3.13/inventario/php/api_obtener_productos.php"
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@DashboardActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (body != null) {
                    try {
                        val json = JSONObject(body)
                        listaProductos.clear()

                        val productosJson: JSONArray = json.getJSONArray("productos")
                        for (i in 0 until productosJson.length()) {
                            val p = productosJson.getJSONObject(i)
                            val producto = Producto(
                                id_producto = p.getInt("id_producto"),
                                codigo_barra = p.getString("codigo_barra"),
                                nombre_producto = p.getString("nombre_producto"),
                                descripcion = p.optString("descripcion", ""), // Incluimos descripción
                                precio_compra = p.optDouble("precio_compra", 0.0),
                                precio_venta = p.getDouble("precio_venta"),
                                stock_actual = p.getInt("stock_actual"),
                                stock_minimo = p.getInt("stock_minimo")
                            )
                            listaProductos.add(producto)
                        }

                        runOnUiThread {
                            adapter.notifyDataSetChanged()
                        }

                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this@DashboardActivity, "Error al procesar datos", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }

    // 🟢 Evento al presionar EDITAR
    override fun onEditarClick(producto: Producto) {
        val intent = Intent(this, EditarProductoActivity::class.java)
        intent.putExtra("id_producto", producto.id_producto)
        intent.putExtra("codigo_barra", producto.codigo_barra)
        intent.putExtra("nombre_producto", producto.nombre_producto)
        intent.putExtra("descripcion", producto.descripcion ?: "")
        intent.putExtra("precio_compra", producto.precio_compra ?: 0.0)
        intent.putExtra("precio_venta", producto.precio_venta)
        intent.putExtra("stock_actual", producto.stock_actual)
        intent.putExtra("stock_minimo", producto.stock_minimo)
        startActivity(intent)
    }

    // 🔴 Evento al presionar ELIMINAR con confirmación
    override fun onEliminarClick(producto: Producto) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Eliminar Producto")
        builder.setMessage("¿Estás seguro de que deseas eliminar \"${producto.nombre_producto}\"?")
        builder.setPositiveButton("Sí") { dialog, _ ->
            val url = "http://192.168.3.13/inventario/php/api_eliminar_producto.php"
            val formBody = FormBody.Builder()
                .add("id_producto", producto.id_producto.toString())
                .build()

            val request = Request.Builder()
                .url(url)
                .post(formBody)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this@DashboardActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful) {
                            Toast.makeText(this@DashboardActivity, "Producto eliminado", Toast.LENGTH_SHORT).show()
                            obtenerProductos()
                        } else {
                            Toast.makeText(this@DashboardActivity, "Error al eliminar: $body", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            })
            dialog.dismiss()
        }
        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }
}
