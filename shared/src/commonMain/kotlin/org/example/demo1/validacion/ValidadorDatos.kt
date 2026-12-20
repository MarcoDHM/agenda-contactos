package org.example.demo1.validacion

import org.example.demo1.model.DatosContacto

sealed interface ResultadoValidacion {
    data object Valido : ResultadoValidacion
    data class Invalido(val mensaje: String) : ResultadoValidacion
}

object ValidadorDatos {
    fun nombre(valor: String): ResultadoValidacion = when {
        valor.isBlank() -> ResultadoValidacion.Invalido("El nombre es obligatorio")
        valor.length < 2 -> ResultadoValidacion.Invalido("El nombre debe tener como mínimo 2 caracteres")
        valor.length > 60 -> ResultadoValidacion.Invalido("El nombre no puede superar los 60 caracteres")
        !Regex("^[\\p{L}](?:[\\p{L} '-]*[\\p{L}])?$").matches(valor) ->
            ResultadoValidacion.Invalido("El nombre solo puede contener letras, espacios, guiones y apóstrofos")
        else -> ResultadoValidacion.Valido
    }

    fun email(valor: String): ResultadoValidacion = when {
        valor.isBlank() -> ResultadoValidacion.Invalido("El correo electrónico es obligatorio")
        valor.length > 254 -> ResultadoValidacion.Invalido("El correo electrónico es demasiado largo")
        !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(valor) ->
            ResultadoValidacion.Invalido("El correo debe tener el formato nombre@dominio.es")
        else -> ResultadoValidacion.Valido
    }

    fun telefono(valor: String): ResultadoValidacion {
        val limpio = valor.filterNot { it.isWhitespace() || it == '-' || it == '.' }
        val nacional = if (limpio.startsWith("+34")) limpio.removePrefix("+34") else limpio
        return when {
            valor.isBlank() -> ResultadoValidacion.Invalido("El teléfono es obligatorio")
            !Regex("^[6789]\\d{8}$").matches(nacional) ->
                ResultadoValidacion.Invalido("Teléfono no válido: 9 cifras que empiecen por 6, 7, 8 o 9")
            else -> ResultadoValidacion.Valido
        }
    }
}

fun <T> recogeErrores(campos: Map<String, T>, valida: (String, T) -> ResultadoValidacion): Map<String, String> =
    campos.mapNotNull { (campo, valor) ->
        (valida(campo, valor) as? ResultadoValidacion.Invalido)?.let { campo to it.mensaje }
    }.toMap()

object ValidadorContacto {
    fun valida(datos: DatosContacto): Map<String, String> = recogeErrores(
        mapOf("nombre" to datos.nombre, "email" to datos.email, "telefono" to datos.telefono),
    ) { campo, valor ->
        when (campo) {
            "nombre" -> ValidadorDatos.nombre(valor)
            "email" -> ValidadorDatos.email(valor)
            else -> ValidadorDatos.telefono(valor)
        }
    }
}
