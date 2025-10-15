package com.example.feliznavidad.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.feliznavidad.R
import com.example.feliznavidad.model.Producto

class ProductoAdapter(
    private val productos: List<Producto>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    interface OnItemClickListener {
        fun onEditarClick(producto: Producto)
        fun onEliminarClick(producto: Producto)
    }

    inner class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombreProducto)
        val tvCodigo: TextView = itemView.findViewById(R.id.tvCodigo)
        val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        val tvStock: TextView = itemView.findViewById(R.id.tvStock)

        val btnEditar: Button = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = productos[position]

        holder.tvNombre.text = producto.nombre_producto
        holder.tvCodigo.text = "Código: ${producto.codigo_barra}"
        holder.tvPrecio.text = "Precio: $${String.format("%.2f", producto.precio_venta)}"
        holder.tvStock.text = "Stock: ${producto.stock_actual}"

        holder.btnEditar.setOnClickListener { listener.onEditarClick(producto) }
        holder.btnEliminar.setOnClickListener { listener.onEliminarClick(producto) }
    }

    override fun getItemCount(): Int = productos.size
}
