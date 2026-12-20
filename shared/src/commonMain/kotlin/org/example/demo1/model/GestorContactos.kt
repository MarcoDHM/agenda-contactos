package org.example.demo1.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.example.demo1.validacion.ValidadorContacto

class GestorContactos(contactosIniciales: List<Contacto> = org.example.demo1.model.contactosIniciales) {
    var contactos by mutableStateOf(contactosIniciales.toList())
        private set

    var filtro by mutableStateOf("")
        private set

    var seleccionadoId by mutableStateOf<Long?>(null)
        private set

    val visibles: List<Contacto>
        get() = contactos
            .filter { it.coincideCon(filtro) }
            .sortedWith(compareByDescending<Contacto> { it.preferido }.thenBy { it.nombre.lowercase() })

    fun busca(id: Long): Contacto? = contactos.find { it.id == id }

    fun agrega(datos: DatosContacto): Contacto {
        val normalizados = datos.normalizado()
        requireDatosValidos(normalizados)
        val nuevo = Contacto(
            id = (contactos.maxOfOrNull { it.id } ?: 0L) + 1L,
            nombre = normalizados.nombre,
            email = normalizados.email,
            telefono = normalizados.telefono,
        )
        contactos = contactos + nuevo
        return nuevo
    }

    fun modifica(id: Long, datos: DatosContacto): Contacto? {
        val existente = busca(id) ?: return null
        val normalizados = datos.normalizado()
        requireDatosValidos(normalizados)
        val actualizado = existente.copy(
            nombre = normalizados.nombre,
            email = normalizados.email,
            telefono = normalizados.telefono,
        )
        contactos = contactos.map { if (it.id == id) actualizado else it }
        return actualizado
    }

    fun elimina(id: Long): Boolean {
        if (busca(id) == null) return false
        contactos = contactos.filterNot { it.id == id }
        if (seleccionadoId == id) seleccionadoId = null
        return true
    }

    fun cambiaPreferido(id: Long) {
        contactos = contactos.map {
            if (it.id == id) it.copy(preferido = !it.preferido) else it
        }
    }

    fun selecciona(id: Long?) {
        seleccionadoId = id?.takeIf { busca(it) != null }
    }

    fun cambiaFiltro(texto: String) {
        filtro = texto.take(60)
    }

    private fun requireDatosValidos(datos: DatosContacto) {
        require(ValidadorContacto.valida(datos).isEmpty()) { "Los datos del contacto no son válidos" }
    }
}
