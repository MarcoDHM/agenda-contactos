# Agenda de contactos

Aplicación de escritorio hecha con Kotlin y Compose Multiplatform. Permite buscar contactos, ver su ficha, añadirlos, editarlos, marcarlos como preferidos y eliminarlos con confirmación.

También se puede usar el botón **Hablar** para dictar órdenes: «añade contacto Aina», «busca Aina», «elimina Aina» o «ayuda». Al añadir, se abre el formulario con el nombre rellenado; hay que completar el correo y el teléfono. Las eliminaciones siempre piden confirmación.

## Ejecutar

Se necesita JDK 21. Desde la carpeta del proyecto, ejecuta en PowerShell:

```powershell
.\gradlew.bat :desktopApp:run
```

El reconocimiento de voz usa el modelo español pequeño de Vosk. La carpeta `models/` no se incluye en el repositorio; para usar el micrófono, descarga `vosk-model-small-es-0.42` y colócala en `models/vosk-model-small-es-0.42`. El resto de la aplicación funciona sin ese modelo.

## Código

`GestorContactos` guarda los contactos y el estado de búsqueda. `Navegador` cambia entre la lista, la ficha y el formulario. La validación está separada de las pantallas. El reconocimiento de voz y el acceso al micrófono están en el módulo de escritorio; la interfaz recibe el estado y las frases reconocidas.
