package org.example.project.vistamodelo
import androidx.compose.runtime.*
import org.example.project.modelo.Buscaminas

class EstadoJuego(
    filas: Int,
    columnas: Int,
    numMinas: Int
) {

    private val juego = Buscaminas(filas, columnas, numMinas)

    var tablero by mutableStateOf(juego.getTableroVisible())
        private set

    var estado by mutableStateOf(juego.getEstado())
        private set

    fun destapar(f: Int, c: Int) {
        juego.destapar(f, c)
        actualizar()
    }

    fun bandera(f: Int, c: Int) {
        juego.ponerQuitarBandera(f, c)
        actualizar()
    }

    private fun actualizar() {
        tablero = juego.getTableroVisible()
        estado = juego.getEstado()
    }
}