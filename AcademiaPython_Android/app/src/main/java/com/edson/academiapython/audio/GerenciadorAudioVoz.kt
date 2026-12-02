package com.edson.academiapython.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.edson.academiapython.R

/**
 * Representa o anúncio atual publicado na Live Region do Jetpack Compose
 * para leitura nativa pelo TalkBack, sem motor TextToSpeech paralelo.
 */
data class AnuncioAcessibilidade(
    val id: Long = 0L,
    val texto: String = "",
    val urgente: Boolean = true
)

/**
 * Gerenciador de Áudio e Acessibilidade da Academia Python da Luna.
 *
 * Padrão moderno Android / Jetpack Compose:
 * - O motor TextToSpeech interno foi removido para nunca competir ou sobrepor
 *   a voz do leitor de telas nativo do sistema (TalkBack).
 * - Os anúncios são publicados em estado observável lido por uma Live Region
 *   visível no Jetpack Compose (LiveRegionMode.Polite / Assertive).
 */
class GerenciadorAudioVoz(
    context: Context,
    private val aoPronto: () -> Unit = {}
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var contadorAnuncios = 0L

    private val _anuncioAtual = mutableStateOf(AnuncioAcessibilidade())
    val anuncioAtual: State<AnuncioAcessibilidade> = _anuncioAtual

    private val soundPool: SoundPool
    private val somBatida: Int
    private val somNavegar: Int
    private val somErro: Int
    private val somPassar: Int
    private val somVitoria: Int
    private val somDerrota: Int
    private val somCampeao: Int

    var velocidadeFala: Float = 1.0f
        private set

    init {
        val sfxAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(sfxAttributes)
            .build()

        somBatida = soundPool.load(context, R.raw.batida, 1)
        somNavegar = soundPool.load(context, R.raw.navegar, 1)
        somErro = soundPool.load(context, R.raw.erro, 1)
        somPassar = soundPool.load(context, R.raw.passar, 1)
        somVitoria = soundPool.load(context, R.raw.vitoria, 1)
        somDerrota = soundPool.load(context, R.raw.derrota, 1)
        somCampeao = soundPool.load(context, R.raw.campeao, 1)

        // Inicialização imediata sem bloqueio de motor TTS
        mainHandler.post {
            aoPronto()
        }
    }

    fun alternarVelocidadeFala(): String {
        falar(
            "A velocidade e a voz são ajustadas diretamente nas configurações do seu leitor de tela (TalkBack).",
            interromper = true
        )
        return "controlada pelo leitor do sistema"
    }

    /**
     * Publica o texto na Live Region do Jetpack Compose para que o TalkBack
     * anuncie usando a voz e a velocidade configuradas pelo usuário.
     */
    fun falar(texto: String, interromper: Boolean = true) {
        val limpo = texto.trim()
        if (limpo.isEmpty()) return
        mainHandler.post {
            contadorAnuncios++
            _anuncioAtual.value = AnuncioAcessibilidade(
                id = contadorAnuncios,
                texto = limpo,
                urgente = interromper
            )
        }
    }

    /**
     * Converte trechos de código Python em leitura clara para leitores de tela,
     * pronunciando operadores e pontuações importantes.
     */
    fun converterCodigoParaFala(codigo: String): String {
        return codigo
            .replace("==", " igual a ")
            .replace("!=", " diferente de ")
            .replace(">=", " maior ou igual a ")
            .replace("<=", " menor ou igual a ")
            .replace("+=", " recebe ele mesmo mais ")
            .replace("-=", " recebe ele mesmo menos ")
            .replace("=", " recebe ")
            .replace("f\"", "f-string abre aspas ")
            .replace("f'", "f-string abre aspas ")
            .replace("(", " abre parênteses ")
            .replace(")", " fecha parênteses ")
            .replace("[", " abre colchetes ")
            .replace("]", " fecha colchetes ")
            .replace("{", " abre chaves ")
            .replace("}", " fecha chaves ")
            .replace(":", " dois pontos ")
            .replace("%", " resto da divisão por ")
            .replace("*", " vezes ")
            .replace("/", " dividido por ")
            .replace("_", " underline ")
    }

    fun tocarConfirmar() {
        soundPool.play(somBatida, 1f, 1f, 1, 0, 1f)
    }

    fun tocarNavegar() {
        soundPool.play(somNavegar, 0.9f, 0.9f, 1, 0, 1f)
    }

    fun tocarErro() {
        soundPool.play(somErro, 1f, 1f, 1, 0, 1f)
    }

    fun tocarDica() {
        soundPool.play(somPassar, 1f, 1f, 1, 0, 1f)
    }

    fun tocarAcerto() {
        soundPool.play(somVitoria, 1f, 1f, 1, 0, 1f)
    }

    fun tocarDerrota() {
        soundPool.play(somDerrota, 1f, 1f, 1, 0, 1f)
    }

    fun tocarCampeao() {
        soundPool.play(somCampeao, 1f, 1f, 1, 0, 1f)
    }

    fun liberar() {
        soundPool.release()
    }
}
