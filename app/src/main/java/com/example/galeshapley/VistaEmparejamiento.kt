package com.example.galeshapley

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

/**
 * Dibuja el emparejamiento como gráfica bipartita: los hombres en una
 * columna a la izquierda (azul), las mujeres en otra a la derecha (rosa)
 * y una línea por cada pareja. La etiqueta sobre cada línea indica el
 * lugar que cada uno ocupa en la lista de preferencias del otro:
 * "lugar para el hombre / lugar para la mujer".
 */
class VistaEmparejamiento(context: Context) : View(context) {

    private var parejas: Map<Int, Int> = emptyMap()
    private var prefHombres: List<List<Int>> = emptyList()
    private var prefMujeres: List<List<Int>> = emptyList()

    fun mostrar(
        parejas: Map<Int, Int>,
        prefHombres: List<List<Int>>,
        prefMujeres: List<List<Int>>
    ) {
        this.parejas = parejas
        this.prefHombres = prefHombres
        this.prefMujeres = prefMujeres
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val densidad = resources.displayMetrics.density
        val n = parejas.size

        if (n == 0) {
            val pinturaAviso = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.GRAY
                textSize = 15f * densidad
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "Ejecuta el algoritmo para ver el emparejamiento",
                width / 2f,
                height / 2f,
                pinturaAviso
            )
            return
        }

        val radio = 20f * densidad
        val xHombres = width * 0.22f
        val xMujeres = width * 0.78f
        val margenY = radio + 28f * densidad
        val pasoY = if (n > 1) (height - 2 * margenY) / (n - 1) else 0f
        fun y(i: Int): Float = if (n > 1) margenY + i * pasoY else height / 2f

        val pinturaLinea = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 136, 229)
            strokeWidth = 3f * densidad
        }
        val pinturaNodoH = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 136, 229)
        }
        val pinturaNodoM = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(236, 64, 122)
        }
        val pinturaTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f * densidad
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val pinturaEtiqueta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 13f * densidad
            textAlign = Paint.Align.CENTER
        }
        val pinturaTitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 16f * densidad
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        canvas.drawText("Hombres", xHombres, 20f * densidad, pinturaTitulo)
        canvas.drawText("Mujeres", xMujeres, 20f * densidad, pinturaTitulo)

        // Aristas del emparejamiento con su etiqueta.
        for ((h, m) in parejas) {
            canvas.drawLine(xHombres, y(h), xMujeres, y(m), pinturaLinea)
            val lugarParaHombre = prefHombres[h].indexOf(m) + 1
            val lugarParaMujer = prefMujeres[m].indexOf(h) + 1
            val mx = (xHombres + xMujeres) / 2f
            val my = (y(h) + y(m)) / 2f
            canvas.drawText(
                "$lugarParaHombre / $lugarParaMujer",
                mx,
                my - 4f * densidad,
                pinturaEtiqueta
            )
        }

        // Nodos de hombres y mujeres.
        for (h in 0 until n) {
            canvas.drawCircle(xHombres, y(h), radio, pinturaNodoH)
            canvas.drawText("H${h + 1}", xHombres, y(h) + 5f * densidad, pinturaTexto)
        }
        for (m in 0 until n) {
            canvas.drawCircle(xMujeres, y(m), radio, pinturaNodoM)
            canvas.drawText("M${m + 1}", xMujeres, y(m) + 5f * densidad, pinturaTexto)
        }
    }
}
