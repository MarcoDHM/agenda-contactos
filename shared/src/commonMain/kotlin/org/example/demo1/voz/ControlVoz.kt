package org.example.demo1.voz

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface EstadoVoz {
    data object Inactivo : EstadoVoz
    data class Escuchando(val parcial: String = "") : EstadoVoz
    data class Error(val mensaje: String) : EstadoVoz
}

interface ControlVoz {
    val estado: StateFlow<EstadoVoz>
    val frases: SharedFlow<String>

    fun iniciar()
    fun detener()
    fun cerrar()
}

sealed interface OrdenVoz {
    data class Anadir(val nombre: String) : OrdenVoz
    data class Eliminar(val nombre: String) : OrdenVoz
    data class Buscar(val texto: String) : OrdenVoz
    data object Ayuda : OrdenVoz
    data class Desconocida(val texto: String) : OrdenVoz
}

fun interpretaOrden(texto: String): OrdenVoz {
    val palabras = texto.trim().lowercase().split(Regex("\\s+")).filter(String::isNotBlank)
    if (palabras.isEmpty()) return OrdenVoz.Desconocida(texto)
    if ("ayuda" in palabras || "ajuda" in palabras) return OrdenVoz.Ayuda

    val verbosAnadir = setOf("añade", "anade", "añadir", "anadir", "agrega", "agregar", "crea", "crear", "afegeix", "afegir")
    val verbosEliminar = setOf("elimina", "eliminar", "borra", "borrar", "esborra", "esborrar")
    val verbosBuscar = setOf("busca", "buscar", "cerca", "cercar")
    val posicion = palabras.indexOfFirst { it in verbosAnadir || it in verbosEliminar || it in verbosBuscar }
    if (posicion < 0) return OrdenVoz.Desconocida(texto)

    val dato = palabras.drop(posicion + 1)
        .dropWhile { it in setOf("contacto", "contactes", "el", "la", "un", "una", "a", "por", "favor") }
        .joinToString(" ")
    if (dato.isBlank() && palabras[posicion] !in setOf("ayuda", "ajuda")) return OrdenVoz.Desconocida(texto)

    return when (palabras[posicion]) {
        in verbosAnadir -> OrdenVoz.Anadir(dato.replaceFirstChar(Char::uppercase))
        in verbosEliminar -> OrdenVoz.Eliminar(dato)
        else -> OrdenVoz.Buscar(dato)
    }
}
