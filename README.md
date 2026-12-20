# Agenda de contactos

Aplicación de escritorio hecha con Kotlin y Compose Multiplatform. Sirve para buscar contactos, ver sus datos, añadirlos, editarlos, marcarlos como preferidos y eliminarlos.

## Cómo está hecha

He separado los datos de las pantallas para que cada parte tenga una tarea concreta:

- `Contacto` representa un contacto guardado y `DatosContacto` los valores que se escriben en el formulario. Antes de guardar, se limpian los espacios, se pasa el correo a minúsculas y se quitan separadores del teléfono.
- `GestorContactos` mantiene la lista, el filtro y el contacto seleccionado. También ordena los preferidos al principio y valida los datos al añadir o editar.
- `ValidadorContacto` comprueba nombre, correo y teléfono y devuelve un mensaje para cada campo incorrecto. Así el formulario puede mostrar los errores junto a la entrada correspondiente.
- `Navegador` conserva las pantallas visitadas. Lo uso para volver desde el detalle o el formulario sin mezclar esa lógica con la lista de contactos.
- `App.kt` contiene las pantallas de lista, detalle y formulario. Compose observa los cambios del gestor y actualiza la vista cuando cambian los datos.

La parte de voz está en el módulo de escritorio porque necesita el micrófono del ordenador. `CapturaAudio` lee el audio y `ServicioVoz` lo procesa con Vosk en segundo plano. La interfaz recibe el estado y las frases reconocidas, y las convierte en órdenes para buscar, empezar a añadir o pedir la eliminación de un contacto. Al añadir por voz se abre el formulario con el nombre rellenado; el correo y el teléfono se completan allí. Las eliminaciones siempre piden confirmación.

Se puede decir «añade contacto Aina», «busca Aina», «elimina Aina» o «ayuda».

## Por qué lo organicé así

Dejé la validación y el estado fuera de las pantallas para poder aplicar las mismas reglas al usar el formulario o la lógica del gestor. El navegador y las órdenes de voz tienen tipos propios, así cada pantalla y cada orden posible quedan explícitas. El micrófono y Vosk se ejecutan en el módulo de escritorio y en segundo plano para que la interfaz siga respondiendo mientras se escucha. No añadí una base de datos porque la práctica se centra en la interfaz y el estado; por eso los contactos vuelven a los datos iniciales al reiniciar.

Los contactos se guardan en memoria, así que vuelven a los datos de ejemplo al cerrar y abrir la aplicación. El modelo de voz no se incluye en el repositorio. Para usar el micrófono, coloca `vosk-model-small-es-0.42` en `models/vosk-model-small-es-0.42`.

## Ejecutar

Se necesita JDK 21. En PowerShell, desde la carpeta del proyecto:

```powershell
.\gradlew.bat :desktopApp:run
```
