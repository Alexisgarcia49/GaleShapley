package com.example.galeshapley

import java.util.ArrayDeque

/**
 * Resultado del algoritmo de Gale-Shapley.
 *
 * @param parejas mapa hombre -> mujer (índices desde 0).
 * @param pasos descripción paso a paso de las propuestas, aceptaciones y rechazos.
 */
data class ResultadoGaleShapley(
    val parejas: Map<Int, Int>,
    val pasos: List<String>
)

/**
 * Algoritmo de Gale-Shapley (emparejamiento estable), con los hombres proponiendo.
 *
 * @param prefHombres prefHombres[h] es la lista de mujeres (índices 0..n-1)
 *                    en orden de preferencia del hombre h.
 * @param prefMujeres prefMujeres[m] es la lista de hombres (índices 0..n-1)
 *                    en orden de preferencia de la mujer m.
 *
 * El emparejamiento resultante es estable: no existe una pareja (h, m) que no
 * estén juntos y que ambos se prefieran sobre sus parejas actuales. Además es
 * el óptimo para los hombres entre todos los emparejamientos estables.
 */
fun galeShapley(
    prefHombres: List<List<Int>>,
    prefMujeres: List<List<Int>>
): ResultadoGaleShapley {
    val n = prefHombres.size

    // rango[m][h] = posición del hombre h en las preferencias de la mujer m.
    // Entre menor sea el rango, más lo prefiere. Sirve para comparar en O(1).
    val rango = Array(n) { IntArray(n) }
    for (m in 0 until n) {
        for ((posicion, h) in prefMujeres[m].withIndex()) {
            rango[m][h] = posicion
        }
    }

    val parejaDeMujer = IntArray(n) { -1 }  // hombre con el que está cada mujer (-1 = libre)
    val parejaDeHombre = IntArray(n) { -1 } // mujer con la que está cada hombre (-1 = libre)
    val siguientePropuesta = IntArray(n) { 0 } // a qué mujer le toca proponer a cada hombre

    // Cola de hombres libres que aún deben proponer.
    val libres = ArrayDeque<Int>()
    for (h in 0 until n) libres.addLast(h)

    val pasos = mutableListOf<String>()

    while (libres.isNotEmpty()) {
        val h = libres.removeFirst()
        val m = prefHombres[h][siguientePropuesta[h]]
        siguientePropuesta[h]++
        pasos.add("El hombre ${h + 1} le propone a la mujer ${m + 1}.")

        val actual = parejaDeMujer[m]
        when {
            actual == -1 -> {
                parejaDeMujer[m] = h
                parejaDeHombre[h] = m
                pasos.add("La mujer ${m + 1} está libre y acepta al hombre ${h + 1}.")
            }
            rango[m][h] < rango[m][actual] -> {
                parejaDeMujer[m] = h
                parejaDeHombre[h] = m
                parejaDeHombre[actual] = -1
                libres.addLast(actual)
                pasos.add(
                    "La mujer ${m + 1} prefiere al hombre ${h + 1} sobre el hombre " +
                        "${actual + 1}: lo deja y acepta al nuevo."
                )
            }
            else -> {
                libres.addLast(h)
                pasos.add(
                    "La mujer ${m + 1} rechaza al hombre ${h + 1} porque prefiere " +
                        "a su pareja actual, el hombre ${actual + 1}."
                )
            }
        }
    }

    val parejas = (0 until n).associateWith { parejaDeHombre[it] }
    return ResultadoGaleShapley(parejas, pasos)
}
