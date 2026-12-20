package org.example.demo1

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.demo1.model.Contacto
import org.example.demo1.model.DatosContacto
import org.example.demo1.model.GestorContactos
import org.example.demo1.validacion.ValidadorContacto
import org.example.demo1.voz.ControlVoz
import org.example.demo1.voz.EstadoVoz
import org.example.demo1.voz.OrdenVoz
import org.example.demo1.voz.interpretaOrden

@Composable
fun App(navegador: Navegador = remember { Navegador() }, voz: ControlVoz? = null) {
    val gestor = remember { GestorContactos() }
    val avisos = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var borrar by remember { mutableStateOf<Contacto?>(null) }
    var datosInicialesVoz by remember { mutableStateOf<DatosContacto?>(null) }
    val estadoVoz = voz?.estado?.collectAsState()?.value ?: EstadoVoz.Inactivo

    fun aviso(texto: String) { scope.launch { avisos.showSnackbar(texto) } }

    LaunchedEffect(voz) {
        voz?.frases?.collect { frase ->
            when (val orden = interpretaOrden(frase)) {
                is OrdenVoz.Anadir -> {
                    datosInicialesVoz = DatosContacto(nombre = orden.nombre)
                    navegador.vuelveAlInicio()
                    navegador.navega(Destino.Edicion(null))
                    aviso("Completa el correo y el teléfono")
                }
                is OrdenVoz.Buscar -> {
                    navegador.vuelveAlInicio()
                    gestor.cambiaFiltro(orden.texto)
                }
                is OrdenVoz.Eliminar -> {
                    val contacto = gestor.contactos.firstOrNull { it.nombre.contains(orden.nombre, ignoreCase = true) }
                    if (contacto == null) {
                        aviso("No he encontrado a ${orden.nombre}")
                    } else {
                        navegador.vuelveAlInicio()
                        borrar = contacto
                    }
                }
                OrdenVoz.Ayuda -> aviso("Di: añade contacto, busca un nombre o elimina un contacto")
                is OrdenVoz.Desconocida -> aviso("No he entendido la orden. Di ayuda para ver ejemplos")
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(avisos) },
        modifier = Modifier.onPreviewKeyEvent { evento ->
            if (evento.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when {
                evento.isCtrlPressed && evento.key == Key.N -> { datosInicialesVoz = null; navegador.navega(Destino.Edicion(null)); true }
                evento.isCtrlPressed && evento.key == Key.L -> { navegador.vuelveAlInicio(); true }
                evento.key == Key.Escape -> navegador.vuelve()
                else -> false
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (val destino = navegador.actual) {
                Destino.Lista -> ListaContactos(
                    gestor = gestor,
                    alAbrir = { navegador.navega(Destino.Detalle(it)) },
                    alEditar = { navegador.navega(Destino.Edicion(it)) },
                    alEliminar = { borrar = it },
                    estadoVoz = estadoVoz,
                    alCambiarVoz = { if (estadoVoz is EstadoVoz.Escuchando) voz?.detener() else voz?.iniciar() },
                    alNuevo = { datosInicialesVoz = null; navegador.navega(Destino.Edicion(null)) },
                )
                is Destino.Detalle -> DetalleContacto(
                    contacto = gestor.busca(destino.idContacto),
                    alVolver = { navegador.vuelve() },
                    alEditar = { navegador.navega(Destino.Edicion(destino.idContacto)) },
                    alEliminar = { borrar = it },
                )
                is Destino.Edicion -> EditorContacto(
                    contacto = destino.idContacto?.let(gestor::busca),
                    datosIniciales = if (destino.idContacto == null) datosInicialesVoz else null,
                    alCancelar = { datosInicialesVoz = null; navegador.vuelve() },
                    alGuardar = { datos ->
                        val errores = ValidadorContacto.valida(datos.normalizado())
                        if (errores.isEmpty()) {
                            val guardado = if (destino.idContacto == null) gestor.agrega(datos) else gestor.modifica(destino.idContacto, datos)
                            if (guardado != null) {
                                gestor.selecciona(guardado.id)
                                datosInicialesVoz = null
                                navegador.sustituye(Destino.Detalle(guardado.id))
                                aviso(if (destino.idContacto == null) "Contacto añadido" else "Cambios guardados")
                            }
                        }
                        errores
                    },
                )
            }
        }
    }

    borrar?.let { contacto ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Eliminar el contacto?") },
            text = { Text("Se eliminará ${contacto.nombre}. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    gestor.elimina(contacto.id)
                    borrar = null
                    navegador.vuelveAlInicio()
                    aviso("Se ha eliminado a ${contacto.nombre}")
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { borrar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun ListaContactos(
    gestor: GestorContactos,
    alNuevo: () -> Unit,
    alAbrir: (Long) -> Unit,
    alEditar: (Long) -> Unit,
    alEliminar: (Contacto) -> Unit,
    estadoVoz: EstadoVoz,
    alCambiarVoz: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Agenda de contactos", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.fillMaxWidth(0.65f))
        Button(onClick = alCambiarVoz) { Text(if (estadoVoz is EstadoVoz.Escuchando) "Dejar de escuchar" else "Hablar") }
    }
    when (estadoVoz) {
        is EstadoVoz.Escuchando -> if (estadoVoz.parcial.isNotBlank()) Text("Has dicho: ${estadoVoz.parcial}")
        is EstadoVoz.Error -> Text(estadoVoz.mensaje, color = MaterialTheme.colorScheme.error)
        EstadoVoz.Inactivo -> Unit
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = gestor.filtro,
            onValueChange = gestor::cambiaFiltro,
            label = { Text("Buscar por nombre, correo o teléfono") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(0.72f),
        )
        Button(onClick = alNuevo) { Text("Nuevo contacto") }
    }
    Text("${gestor.visibles.size} de ${gestor.contactos.size} contactos")
    if (gestor.visibles.isEmpty()) {
        Text("No hay ningún contacto que coincida con la búsqueda.")
    } else {
        LazyColumn(modifier = Modifier.fillMaxWidth().height(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(gestor.visibles, key = { it.id }) { contacto ->
                FilaContacto(contacto, gestor.seleccionadoId == contacto.id, {
                    gestor.selecciona(contacto.id)
                }, {
                    gestor.cambiaPreferido(contacto.id)
                }, alAbrir, alEditar, alEliminar)
            }
        }
    }
}

@Composable
private fun FilaContacto(
    contacto: Contacto,
    seleccionado: Boolean,
    alSeleccionar: () -> Unit,
    alCambiarPreferido: () -> Unit,
    alAbrir: (Long) -> Unit,
    alEditar: (Long) -> Unit,
    alEliminar: (Contacto) -> Unit,
) {
    var menuAbierto by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = alSeleccionar),
        shape = RoundedCornerShape(12.dp),
        color = if (seleccionado) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.fillMaxWidth(0.7f)) {
                Text(contacto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("${contacto.email} · ${contacto.telefono}")
            }
            TextButton(onClick = alCambiarPreferido) { Text(if (contacto.preferido) "★" else "☆") }
            androidx.compose.material3.IconButton(onClick = { menuAbierto = true }) { Text("⋮") }
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                DropdownMenuItem(text = { Text("Abrir") }, onClick = { menuAbierto = false; alAbrir(contacto.id) })
                DropdownMenuItem(text = { Text("Editar") }, onClick = { menuAbierto = false; alEditar(contacto.id) })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) }, onClick = { menuAbierto = false; alEliminar(contacto) })
            }
        }
    }
}

@Composable
private fun DetalleContacto(contacto: Contacto?, alVolver: () -> Unit, alEditar: () -> Unit, alEliminar: (Contacto) -> Unit) {
    if (contacto == null) {
        Text("Este contacto ya no existe.")
        OutlinedButton(onClick = alVolver) { Text("Volver") }
        return
    }
    Text(contacto.nombre, style = MaterialTheme.typography.headlineMedium)
    CampoDetalle("Correo electrónico", contacto.email)
    CampoDetalle("Teléfono", contacto.telefono)
    CampoDetalle("Preferido", if (contacto.preferido) "Sí" else "No")
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = alVolver) { Text("Volver") }
        Button(onClick = alEditar) { Text("Editar") }
        TextButton(onClick = { alEliminar(contacto) }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun CampoDetalle(etiqueta: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun EditorContacto(contacto: Contacto?, datosIniciales: DatosContacto?, alCancelar: () -> Unit, alGuardar: (DatosContacto) -> Map<String, String>) {
    var nombre by remember(contacto?.id, datosIniciales) { mutableStateOf(contacto?.nombre ?: datosIniciales?.nombre.orEmpty()) }
    var email by remember(contacto?.id, datosIniciales) { mutableStateOf(contacto?.email ?: datosIniciales?.email.orEmpty()) }
    var telefono by remember(contacto?.id, datosIniciales) { mutableStateOf(contacto?.telefono ?: datosIniciales?.telefono.orEmpty()) }
    var intentoGuardar by remember(contacto?.id, datosIniciales) { mutableStateOf(false) }

    Text(if (contacto == null) "Nuevo contacto" else "Editar contacto", style = MaterialTheme.typography.headlineMedium)
    val datos = DatosContacto(nombre, email, telefono)
    val calculados = if (intentoGuardar || nombre.isNotEmpty() || email.isNotEmpty() || telefono.isNotEmpty()) ValidadorContacto.valida(datos.normalizado()) else emptyMap()
    OutlinedTextField(nombre, { nombre = it.take(80) }, label = { Text("Nombre") }, isError = calculados.containsKey("nombre"), supportingText = { calculados["nombre"]?.let { Text(it) } }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(email, { email = it.take(80) }, label = { Text("Correo electrónico") }, isError = calculados.containsKey("email"), supportingText = { calculados["email"]?.let { Text(it) } }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(telefono, { telefono = it.take(80) }, label = { Text("Teléfono") }, isError = calculados.containsKey("telefono"), supportingText = { calculados["telefono"]?.let { Text(it) } }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = alCancelar) { Text("Cancelar") }
        Button(onClick = { intentoGuardar = true; alGuardar(datos) }) { Text("Guardar") }
    }
}
