package org.example.demo1.model

data class Contacto(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String,
    val preferido: Boolean = false,
) {
    fun coincideCon(filtro: String): Boolean {
        val consulta = filtro.trim()
        if (consulta.isEmpty()) return true

        return nombre.contains(consulta, ignoreCase = true) ||
            email.contains(consulta, ignoreCase = true) ||
            telefono.contains(consulta, ignoreCase = true)
    }
}

data class DatosContacto(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
) {
    fun normalizado(): DatosContacto = DatosContacto(
        nombre = nombre.trim().replace(Regex("\\s+"), " "),
        email = email.filterNot { it.isWhitespace() }.lowercase(),
        telefono = telefono.filterNot { it.isWhitespace() || it == '-' || it == '.' },
    )
}

val contactosIniciales = listOf(
    Contacto(1L, "Aina Ferrer Mascar\u00f3", "aina.ferrer@example.com", "600000001", preferido = true),
    Contacto(2L, "Biel Pons Riera", "biel.pons@example.com", "600000002"),
    Contacto(3L, "Margalida Vich Oliver", "margalida.vich@example.com", "971000003"),
    Contacto(4L, "Toni Benn\u00e0ssar Coll", "toni.bennassar@example.com", "600000004"),
    Contacto(5L, "Xisca Garau Serra", "xisca.garau@example.com", "600000005", preferido = true),
)
