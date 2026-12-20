package org.example.demo1

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.MenuBar
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import org.example.demo1.voz.ServicioVoz

fun main() = application {
    val navegador = org.example.demo1.Navegador()
    Window(
        onCloseRequest = ::exitApplication,
        title = "Agenda de contactos",
    ) {
        val voz = remember { ServicioVoz() }
        DisposableEffect(voz) {
            onDispose { voz.cerrar() }
        }
        MenuBar {
            Menu("Archivo", mnemonic = 'A') {
                Item("Nuevo contacto", onClick = { navegador.navega(org.example.demo1.Destino.Edicion(null)) }, shortcut = KeyShortcut(Key.N, ctrl = true))
                Separator()
                Item("Cerrar ventana", onClick = ::exitApplication, shortcut = KeyShortcut(Key.W, ctrl = true))
            }
            Menu("Navegación", mnemonic = 'N') {
                Item("Volver", onClick = { navegador.vuelve() }, enabled = navegador.puedeVolver, shortcut = KeyShortcut(Key.Escape))
                Item("Lista de contactos", onClick = { navegador.vuelveAlInicio() }, shortcut = KeyShortcut(Key.L, ctrl = true))
            }
        }
        App(navegador, voz)
    }
}
