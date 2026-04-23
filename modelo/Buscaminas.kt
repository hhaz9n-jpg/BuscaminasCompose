package org.example.project.modelo

import java.util.Random

class Buscaminas(
    private val filas: Int,
    private val columnas: Int,
    minas: Int
) {

    enum class EstadoJuego {
        EN_CURSO, GANADO, PERDIDO
    }

    data class Celda(
        var esMina: Boolean = false,
        var descubierta: Boolean = false,
        var bandera: Boolean = false,
        var minasAlrededor: Int = 0
    )

    private val tablero: Array<Array<Celda>>
    private var estado = EstadoJuego.EN_CURSO

    init {
        if (filas < 1 || columnas < 1) {
            throw IllegalArgumentException("Filas y columnas deben ser >= 1")
        }
        if (minas >= filas * columnas) {
            throw IllegalArgumentException("Demasiadas minas")
        }

        tablero = Array(filas) { Array(columnas) { Celda() } }

        colocarMinas(minas)
        calcularNumeros()
    }

    fun destapar(f: Int, c: Int) {
        if (estado != EstadoJuego.EN_CURSO) return

        val celda = tablero[f][c]

        if (celda.descubierta || celda.bandera) return

        celda.descubierta = true

        if (celda.esMina) {
            estado = EstadoJuego.PERDIDO
            return
        }

        if (celda.minasAlrededor == 0) {
            destaparRecursivo(f, c)
        }

        comprobarVictoria()
    }

    fun ponerQuitarBandera(f: Int, c: Int) {
        val celda = tablero[f][c]
        if (!celda.descubierta) {
            celda.bandera = !celda.bandera
        }
    }

    fun getEstado(): EstadoJuego = estado

    fun getTableroVisible(): List<List<String>> {
        return tablero.map { fila ->
            fila.map { celda ->
                when {
                    celda.descubierta && celda.esMina -> "*"
                    celda.descubierta -> celda.minasAlrededor.toString()
                    celda.bandera -> "F"
                    else -> "#"
                }
            }
        }
    }

    private fun colocarMinas(numMinas: Int) {
        var colocadas = 0
        val random = Random()

        while (colocadas < numMinas) {
            val f = random.nextInt(filas)
            val c = random.nextInt(columnas)

            if (!tablero[f][c].esMina) {
                tablero[f][c].esMina = true
                colocadas++
            }
        }
    }

    private fun calcularNumeros() {
        for (f in 0 until filas) {
            for (c in 0 until columnas) {
                if (!tablero[f][c].esMina) {
                    tablero[f][c].minasAlrededor = contarMinasAlrededor(f, c)
                }
            }
        }
    }

    private fun contarMinasAlrededor(f: Int, c: Int): Int {
        var contador = 0

        for (i in -1..1) {
            for (j in -1..1) {
                val nf = f + i
                val nc = c + j

                if (nf in 0 until filas && nc in 0 until columnas) {
                    if (tablero[nf][nc].esMina) contador++
                }
            }
        }
        return contador
    }
    private fun destaparRecursivo(f: Int, c: Int) {
        for (i in -1..1) {
            for (j in -1..1) {
                val nf = f + i
                val nc = c + j

                if (nf in 0 until filas && nc in 0 until columnas) {
                    val celda = tablero[nf][nc]

                    if (!celda.descubierta && !celda.esMina) {
                        celda.descubierta = true

                        if (celda.minasAlrededor == 0) {
                            destaparRecursivo(nf, nc)
                        }
                    }
                }
            }
        }
    }

    private fun comprobarVictoria() {
        for (fila in tablero) {
            for (celda in fila) {
                if (!celda.esMina && !celda.descubierta) {
                    return
                }
            }
        }
        estado = EstadoJuego.GANADO
    }
}