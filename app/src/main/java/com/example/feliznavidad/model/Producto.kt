package com.example.feliznavidad.model

data class Producto(
    val id_producto: Int,
    val codigo_barra: String,
    val nombre_producto: String,
    val descripcion: String?, // ahora incluimos la descripción
    val precio_compra: Double? = null,
    val precio_venta: Double,
    val stock_actual: Int,
    val stock_minimo: Int
)
