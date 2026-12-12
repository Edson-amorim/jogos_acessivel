package com.edson.dominoacessivel

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf

/**
 * Representa o anúncio atual publicado na Live Region do Jetpack Compose
 * para leitura nativa pelo TalkBack, substituindo as APIs deprecadas
 * View.announceForAccessibility() e AccessibilityEvent.TYPE_ANNOUNCEMENT.
 */
data class AnuncioAcessibilidade(
    val id: Long = 0L,
    val texto: String = "",
    val urgente: Boolean = true
)

/**
 * Gerenciador de Áudio e Acessibilidade dos Jogos da Luna.
 *
 * Padrão moderno Android / Jetpack Compose:
 * - Sem sintetizador TTS paralelo (evita sobreposição com o TalkBack).
 * - Sem announceForAccessibility() / TYPE_ANNOUNCEMENT (deprecados no Android 16 / API 36).
 * - Publica anúncios em estado observável consumido por uma Live Region visível no Compose.
 */
class GerenciadorAudioVoz(
    context: Context,
    private val aoPronto: () -> Unit = {}
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var contadorAnuncios = 0L

    private val _anuncioAtual = mutableStateOf(AnuncioAcessibilidade())
    val anuncioAtual: State<AnuncioAcessibilidade> = _anuncioAtual

    var velocidadeFala: Float = 1.0f
        private set

    private val soundPool: SoundPool
    private val somBatida: Int
    private val somNavegar: Int
    private val somErro: Int
    private val somPassar: Int
    private val somVitoria: Int
    private val somDerrota: Int
    private val somCampeao: Int
    private val somAplausos: Int
    private val somPedraDomino: Int
    private val somEmbaralharDomino: Int
    private val somBaterMesa: Int
    private val somTiro: Int
    private val somExplosao: Int
    private val somHelicoptero: Int
    private val somMoeda: Int
    private val somMugidoGado: Int
    private val somSinoLeilao: Int
    private val somChuvaPasto: Int
    private val somCaminhaoBoiadeiro: Int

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
        somAplausos = soundPool.load(context, R.raw.aplausos, 1)
        somPedraDomino = soundPool.load(context, R.raw.pedra_domino, 1)
        somEmbaralharDomino = soundPool.load(context, R.raw.embaralhar_domino, 1)
        somBaterMesa = soundPool.load(context, R.raw.bater_mesa, 1)
        somTiro = soundPool.load(context, R.raw.tiro, 1)
        somExplosao = soundPool.load(context, R.raw.explosao, 1)
        somHelicoptero = soundPool.load(context, R.raw.helicoptero, 1)
        somMoeda = soundPool.load(context, R.raw.moeda, 1)
        somMugidoGado = soundPool.load(context, R.raw.mugido_gado, 1)
        somSinoLeilao = soundPool.load(context, R.raw.sino_leilao, 1)
        somChuvaPasto = soundPool.load(context, R.raw.chuva_pasto, 1)
        somCaminhaoBoiadeiro = soundPool.load(context, R.raw.caminhao_boiadeiro, 1)

        // Inicialização imediata sem bloqueio de carregamento de motor TTS
        mainHandler.post {
            aoPronto()
        }
    }

    /**
     * Publica o texto na Live Region do Jetpack Compose para que o leitor de telas
     * nativo (TalkBack) anuncie usando a voz e velocidade configuradas pelo usuário.
     */
    fun falar(texto: String, interromper: Boolean = true, comoCrianca: Boolean = false) {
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
     * Anuncia mensagem pela Live Region nativa do leitor de tela do sistema.
     */
    fun falarComoLuna(texto: String, interromper: Boolean = true) {
        falar(texto, interromper = interromper, comoCrianca = false)
    }

    /**
     * Tempo de intervalo entre eventos do jogo para que o leitor de tela do sistema possa anunciar.
     */
    fun duracaoEstimadaMs(texto: String): Long {
        var palavras = 0
        var dentroPalavra = false
        for (i in 0 until texto.length) {
            if (texto[i].isWhitespace()) {
                dentroPalavra = false
            } else if (!dentroPalavra) {
                dentroPalavra = true
                palavras++
            }
        }
        val qtd = if (palavras < 1) 1 else palavras
        val segundos = qtd / (150.0 / 60.0)
        return maxOf(1400L, minOf(4500L, (segundos * 1000).toLong() + 500L))
    }

    fun tocarBatidaDomino() {
        soundPool.play(somBatida, 1f, 1f, 1, 0, 1f)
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

    fun tocarPassar() {
        soundPool.play(somPassar, 1f, 1f, 1, 0, 1f)
    }

    fun tocarDica() {
        soundPool.play(somPassar, 1f, 1f, 1, 0, 1f)
    }

    fun tocarVitoria() {
        soundPool.play(somVitoria, 1f, 1f, 1, 0, 1f)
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

    fun tocarAplausos() {
        soundPool.play(somAplausos, 1f, 1f, 1, 0, 1f)
    }

    fun tocarPedraDomino() {
        soundPool.play(somPedraDomino, 1f, 1f, 1, 0, 1f)
    }

    fun tocarEmbaralharDomino() {
        soundPool.play(somEmbaralharDomino, 1f, 1f, 1, 0, 1f)
    }

    fun tocarBaterMesa() {
        soundPool.play(somBaterMesa, 1f, 1f, 1, 0, 1f)
    }

    fun tocarTiro() {
        soundPool.play(somTiro, 1f, 1f, 1, 0, 1f)
    }

    fun tocarExplosao() {
        soundPool.play(somExplosao, 1f, 1f, 1, 0, 1f)
    }

    fun tocarHelicoptero() {
        soundPool.play(somHelicoptero, 0.9f, 0.9f, 1, 0, 1f)
    }

    fun tocarMoeda() {
        soundPool.play(somMoeda, 1f, 1f, 1, 0, 1f)
    }

    fun tocarMugidoGado() {
        soundPool.play(somMugidoGado, 0.9f, 0.9f, 1, 0, 1f)
    }

    fun tocarSinoLeilao() {
        soundPool.play(somSinoLeilao, 0.95f, 0.95f, 1, 0, 1f)
    }

    fun tocarChuvaPasto() {
        soundPool.play(somChuvaPasto, 0.85f, 0.85f, 1, 0, 1f)
    }

    fun tocarCaminhaoBoiadeiro() {
        soundPool.play(somCaminhaoBoiadeiro, 0.95f, 0.95f, 1, 0, 1f)
    }

    fun alternarVelocidadeFala(): String {
        falar(
            "A velocidade e a voz são ajustadas diretamente nas configurações do seu leitor de tela (TalkBack).",
            interromper = true
        )
        return "controlada pelo leitor do sistema"
    }

    /**
     * Converte trechos de código Python em leitura clara para leitores de tela.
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

    fun liberar() {
        soundPool.release()
    }
}
