package org.example.demo1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

sealed interface Destino {
    data object Lista : Destino
    data class Detalle(val idContacto: Long) : Destino
    data class Edicion(val idContacto: Long?) : Destino
}

class Navegador {
    private val pila = mutableListOf<Destino>(Destino.Lista)
    var actual by mutableStateOf<Destino>(Destino.Lista)
        private set
    val puedeVolver: Boolean get() = actual != Destino.Lista

    fun navega(destino: Destino) {
        if (destino != actual) {
            pila.add(destino)
            actual = destino
        }
    }

    fun vuelve(): Boolean {
        if (!puedeVolver) return false
        pila.removeAt(pila.lastIndex)
        actual = pila.last()
        return true
    }

    fun sustituye(destino: Destino) {
        if (pila.size == 1) pila.add(destino) else pila[pila.lastIndex] = destino
        actual = destino
    }

    fun vuelveAlInicio() {
        while (pila.size > 1) pila.removeAt(pila.lastIndex)
        actual = Destino.Lista
    }
}
