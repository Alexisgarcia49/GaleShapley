package com.example.galeshapley

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

/**
 * Interfaz de la app: se escriben las listas de preferencias de hombres y
 * mujeres (una línea por persona, números del 1 al n separados por espacios)
 * y se ejecuta el algoritmo de Gale-Shapley mostrando cada paso.
 */
class MainActivity : Activity() {

    private lateinit var entradaHombres: EditText
    private lateinit var entradaMujeres: EditText
    private lateinit var entradaN: EditText
    private lateinit var vista: VistaEmparejamiento
    private lateinit var resultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val raiz = LinearLayout(this)
        raiz.orientation = LinearLayout.VERTICAL
        val pad = dp(16)
        raiz.setPadding(pad, pad, pad, pad)

        raiz.addView(titulo("Algoritmo de Gale-Shapley"))
        raiz.addView(
            texto(
                "Emparejamiento estable: los hombres proponen según sus preferencias " +
                    "y las mujeres aceptan o rechazan según las suyas. Escribe una línea " +
                    "por persona con los números del 1 al n en orden de preferencia, " +
                    "separados por espacios."
            )
        )

        raiz.addView(texto("Preferencias de los hombres (una línea por hombre):"))
        entradaHombres = areaTexto("2 3 4 1\n4 3 2 1\n4 2 3 1\n2 4 3 1")
        raiz.addView(entradaHombres)

        raiz.addView(texto("Preferencias de las mujeres (una línea por mujer):"))
        entradaMujeres = areaTexto("1 2 4 3\n2 3 1 4\n4 1 2 3\n1 2 4 3")
        raiz.addView(entradaMujeres)

        val botonEjecutar = Button(this)
        botonEjecutar.text = "Ejecutar Gale-Shapley"
        botonEjecutar.setOnClickListener { ejecutar() }
        raiz.addView(botonEjecutar)

        raiz.addView(texto("Generar preferencias aleatorias con n ="))
        entradaN = EditText(this)
        entradaN.inputType = InputType.TYPE_CLASS_NUMBER
        entradaN.setText("5")
        raiz.addView(entradaN)

        val botonAleatorio = Button(this)
        botonAleatorio.text = "Generar aleatorias"
        botonAleatorio.setOnClickListener { generarAleatorias() }
        raiz.addView(botonAleatorio)

        vista = VistaEmparejamiento(this)
        vista.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(320)
        )
        raiz.addView(vista)

        resultado = texto("")
        raiz.addView(resultado)

        val scroll = ScrollView(this)
        scroll.addView(raiz)
        setContentView(scroll)
    }

    private fun ejecutar() {
        val prefHombres = leerPreferencias(entradaHombres.text.toString())
        val prefMujeres = leerPreferencias(entradaMujeres.text.toString())
        if (prefHombres == null || prefMujeres == null ||
            prefHombres.size != prefMujeres.size
        ) {
            Toast.makeText(
                this,
                "Revisa las preferencias: cada línea debe contener los números " +
                    "del 1 al n sin repetir, y debe haber el mismo número de " +
                    "hombres y de mujeres.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val res = galeShapley(prefHombres, prefMujeres)
        vista.mostrar(res.parejas, prefHombres, prefMujeres)
        vista.layoutParams.height = maxOf(dp(320), prefHombres.size * dp(64))
        vista.requestLayout()
        val sb = StringBuilder()
        sb.append("Pasos del algoritmo:\n")
        for (paso in res.pasos) {
            sb.append("• ").append(paso).append("\n")
        }
        sb.append("\nEmparejamiento estable final:\n")
        for ((h, m) in res.parejas) {
            sb.append("Hombre ${h + 1}  ↔  Mujer ${m + 1}\n")
        }
        resultado.text = sb.toString()
    }

    private fun generarAleatorias() {
        val n = entradaN.text.toString().toIntOrNull()
        if (n == null || n < 1 || n > 50) {
            Toast.makeText(this, "Escribe un valor de n entre 1 y 50.", Toast.LENGTH_LONG).show()
            return
        }
        fun preferenciasAleatorias(): String {
            val sb = StringBuilder()
            repeat(n) {
                val permutacion = (1..n).shuffled(Random)
                sb.append(permutacion.joinToString(" ")).append("\n")
            }
            return sb.toString().trim()
        }
        entradaHombres.setText(preferenciasAleatorias())
        entradaMujeres.setText(preferenciasAleatorias())
        resultado.text = ""
    }

    /**
     * Lee las preferencias escritas (números del 1 al n) y las convierte a
     * índices desde 0. Devuelve null si alguna línea no es una permutación
     * válida de 1..n.
     */
    private fun leerPreferencias(textoEntrada: String): List<List<Int>>? {
        val lineas = textoEntrada.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lineas.isEmpty()) return null
        val n = lineas.size
        val preferencias = mutableListOf<List<Int>>()
        for (linea in lineas) {
            val numeros = linea.split(Regex("[\\s,]+"))
                .filter { it.isNotEmpty() }
                .map { it.toIntOrNull() ?: return null }
            if (numeros.size != n || numeros.toSet() != (1..n).toSet()) return null
            preferencias.add(numeros.map { it - 1 })
        }
        return preferencias
    }

    // ---------- Ayudantes para construir la interfaz ----------

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    private fun titulo(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 22f
        tv.setPadding(0, 0, 0, dp(8))
        return tv
    }

    private fun texto(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 16f
        tv.setPadding(0, dp(8), 0, dp(4))
        return tv
    }

    private fun areaTexto(contenido: String): EditText {
        val et = EditText(this)
        et.setText(contenido)
        et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        et.minLines = 4
        et.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return et
    }
}
