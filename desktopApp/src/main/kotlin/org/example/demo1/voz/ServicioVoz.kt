package org.example.demo1.voz

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.example.demo1.voz.EstadoVoz
import org.example.demo1.voz.ControlVoz
import org.vosk.Model
import org.vosk.Recognizer
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class ServicioVoz : ControlVoz {
    private val ambito = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val estadoMutable = MutableStateFlow<EstadoVoz>(EstadoVoz.Inactivo)
    private val frasesMutable = MutableSharedFlow<String>(extraBufferCapacity = 8)
    private var trabajo: Job? = null
    @Volatile private var captura: CapturaAudio? = null
    private var modelo: Model? = null

    override val estado = estadoMutable.asStateFlow()
    override val frases = frasesMutable.asSharedFlow()

    override fun iniciar() {
        if (trabajo?.isActive == true) return
        trabajo = ambito.launch {
            try {
                val model = modelo ?: cargaModelo().also { modelo = it }
                val microfono = CapturaAudio()
                captura = microfono
                microfono.use { audio ->
                    audio.abrir()
                    Recognizer(model, 16_000f).use { reconocedor ->
                        estadoMutable.value = EstadoVoz.Escuchando()
                        val buffer = ByteArray(4096)
                        while (currentCoroutineContext().isActive) {
                            val leidos = audio.leer(buffer)
                            if (leidos <= 0) continue
                            if (reconocedor.acceptWaveForm(buffer, leidos)) {
                                val texto = textoDeJson(reconocedor.result)
                                if (texto.isNotBlank()) frasesMutable.emit(texto)
                                estadoMutable.value = EstadoVoz.Escuchando()
                            } else {
                                estadoMutable.value = EstadoVoz.Escuchando(textoDeJson(reconocedor.partialResult))
                            }
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                estadoMutable.value = EstadoVoz.Error(error.message ?: "No se pudo iniciar el micrófono")
            } finally {
                captura = null
                if (estadoMutable.value is EstadoVoz.Escuchando) estadoMutable.value = EstadoVoz.Inactivo
            }
        }
    }

    override fun detener() {
        captura?.close()
        trabajo?.cancel()
        trabajo = null
        if (estadoMutable.value !is EstadoVoz.Error) estadoMutable.value = EstadoVoz.Inactivo
    }

    override fun cerrar() {
        detener()
        modelo?.close()
        modelo = null
        ambito.cancel()
    }

    private fun cargaModelo(): Model {
        val rutas = listOf(
            Paths.get("models", "vosk-model-small-es-0.42"),
            Paths.get("..", "models", "vosk-model-small-es-0.42"),
        )
        val ruta = rutas.firstOrNull(Files::isDirectory)
            ?: error("No encuentro models/vosk-model-small-es-0.42")
        return Model(ruta.toAbsolutePath().toString())
    }

    private fun textoDeJson(json: String): String = runCatching {
        Json.parseToJsonElement(json).jsonObject["text"]?.jsonPrimitive?.contentOrNull
            ?: Json.parseToJsonElement(json).jsonObject["partial"]?.jsonPrimitive?.contentOrNull
            ?: ""
    }.getOrDefault("")
}
