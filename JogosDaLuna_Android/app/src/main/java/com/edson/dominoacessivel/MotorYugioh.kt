package com.edson.dominoacessivel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import kotlin.random.Random

class PartidaYugiohLuna(
    val nomeJogador: String,
    val nomeOponente: String,
    val nomeDeckJogador: String,
    val nomeDeckOponente: String,
    cartasIniciaisJogador: List<CartaYugioh>,
    cartasIniciaisOponente: List<CartaYugioh>
) {
    companion object {
        const val LP_INICIAL = 4000
        const val MAO_INICIAL_SPEED_DUEL = 4
        const val LIMITE_MAO_END_PHASE = 6
        const val MAX_ZONAS_MONSTRO = 3
        const val MAX_ZONAS_MAGIA_ARMADILHA = 3
        const val MIN_CARTAS_DECK = 20
        const val MAX_CARTAS_DECK = 30
    }

    var lpJogador: Int by mutableIntStateOf(LP_INICIAL)
    var lpOponente: Int by mutableIntStateOf(LP_INICIAL)
    var turnoNumero: Int by mutableIntStateOf(1)
    var vezDoJogador: Boolean by mutableStateOf(true)
    var faseAtual: FaseTurnoYugioh by mutableStateOf(FaseTurnoYugioh.FASE_PRINCIPAL)
    var invocacoesNormaisUsadasNoTurno: Int by mutableIntStateOf(0)
    var limiteInvocacoesNormaisNoTurno: Int by mutableIntStateOf(1)
    var invocacaoNormalUsadaNoTurno: Boolean
        get() = invocacoesNormaisUsadasNoTurno >= limiteInvocacoesNormaisNoTurno
        set(value) {
            invocacoesNormaisUsadasNoTurno = if (value) limiteInvocacoesNormaisNoTurno else 0
        }
    var usouLavaGolemNoTurno: Boolean by mutableStateOf(false)
    var sanganUsadoNesteTurnoJogador: Boolean = false
    var sanganUsadoNesteTurnoOponente: Boolean = false

    var dueloEncerrado: Boolean by mutableStateOf(false)
    var vencedorDuelo: String? by mutableStateOf(null)
    var motivoFimDuelo: String? by mutableStateOf(null)

    // Filtra por segurança qualquer carta de Fusão para o Deck Adicional (Extra Deck)
    val deckJogador: MutableList<CartaYugioh> = cartasIniciaisJogador
        .filter { !it.ehFusao }
        .shuffled(Random(System.nanoTime()))
        .toMutableList()
    val deckOponente: MutableList<CartaYugioh> = cartasIniciaisOponente
        .filter { !it.ehFusao }
        .shuffled(Random(System.nanoTime() + 7))
        .toMutableList()

    val extraDeckJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf<CartaYugioh>().apply {
        addAll(CatalogoYugiohLuna.cartasExtraDeckPadrao)
    }
    val extraDeckOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf<CartaYugioh>().apply {
        addAll(CatalogoYugiohLuna.cartasExtraDeckPadrao)
    }

    val idsExtraDeckInvocadosCorretamenteJogador: MutableSet<Int> = mutableSetOf()
    val idsExtraDeckInvocadosCorretamenteOponente: MutableSet<Int> = mutableSetOf()
    val idsInvocadosEspecialCorretamenteJogador: MutableSet<Int> = mutableSetOf()
    val idsInvocadosEspecialCorretamenteOponente: MutableSet<Int> = mutableSetOf()

    val maoJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val maoOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val cemiterioJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val cemiterioOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val cartasBanidasJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val cartasBanidasOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val monstrosBanidosTemporariosJogador: MutableList<MonstroEmCampoYugioh> = mutableListOf()
    val monstrosBanidosTemporariosOponente: MutableList<MonstroEmCampoYugioh> = mutableListOf()

    var necrofearDestruidaPeloOponenteJogador: Boolean = false
    var necrofearDestruidaPeloOponenteOponente: Boolean = false

    val monstrosJogador: SnapshotStateList<MonstroEmCampoYugioh> = mutableStateListOf()
    val monstrosOponente: SnapshotStateList<MonstroEmCampoYugioh> = mutableStateListOf()

    val zonasMagiaArmadilhaJogador: SnapshotStateList<CartaBackrowEmCampoYugioh> = mutableStateListOf()
    val zonasMagiaArmadilhaOponente: SnapshotStateList<CartaBackrowEmCampoYugioh> = mutableStateListOf()

    var magiaCampoJogador: CartaYugioh? by mutableStateOf(null)
    var magiaCampoOponente: CartaYugioh? by mutableStateOf(null)

    // Propriedades de leitura rápida para compatibilidade e narração
    val monstroJogador: MonstroEmCampoYugioh? get() = monstrosJogador.firstOrNull()
    val monstroOponente: MonstroEmCampoYugioh? get() = monstrosOponente.firstOrNull()

    val armadilhaJogador: CartaYugioh?
        get() = zonasMagiaArmadilhaJogador.firstOrNull { it.carta.tipo == TipoCartaYugioh.ARMADILHA }?.carta

    val armadilhaOponente: CartaYugioh?
        get() = zonasMagiaArmadilhaOponente.firstOrNull { it.carta.tipo == TipoCartaYugioh.ARMADILHA }?.carta

    var indiceCartaMaoSelecionada: Int by mutableIntStateOf(0)
    var indiceAlvoAtaqueSelecionado: Int by mutableIntStateOf(0)
    var indiceAtacanteSelecionado: Int by mutableIntStateOf(0)
    var indiceAlvoBackrowSelecionado: Int by mutableIntStateOf(0)
    var manterParedeDeEspelhosJogador: Boolean by mutableStateOf(false)

    init {
        // Regra oficial Speed Duel: 4 cartas iniciais na mão para cada duelista; 1º jogador não compra no Turno 1
        repeat(MAO_INICIAL_SPEED_DUEL) {
            if (deckJogador.isNotEmpty()) maoJogador.add(deckJogador.removeAt(0))
            if (deckOponente.isNotEmpty()) maoOponente.add(deckOponente.removeAt(0))
        }
        checarVitoriaExodia()
    }

    fun obterTurnosEspadasAtivas(doJogador: Boolean): Int {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        return zonas.filter { !it.oculta && it.carta.codigoEfeito == "MAGIA_ESPADAS" }
            .maxOfOrNull { it.turnosRestantes } ?: 0
    }

    fun temMundoToonAtivo(doJogador: Boolean): Boolean {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        return zonas.any { !it.oculta && it.carta.codigoEfeito == "MAGIA_MUNDO_TOON" }
    }

    fun temSenhorDosDragoesEmCampo(): Boolean {
        return monstrosJogador.any { !it.oculto && it.cartaBase.codigoEfeito == "SENHOR_DRAGOES" } ||
            monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "SENHOR_DRAGOES" }
    }

    fun limiteZonasMonstro(paraJogador: Boolean): Int {
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val rivalTemReiOjama = campoRival.any { !it.oculto && it.cartaBase.codigoEfeito == "REI_OJAMA" }
        return if (rivalTemReiOjama) 1 else MAX_ZONAS_MONSTRO
    }

    fun podeSerAlvoDeEfeito(monstro: MonstroEmCampoYugioh): Boolean {
        if (monstro.ehMensagemEspiritualMonstro) return false
        if (!monstro.oculto && monstro.cartaBase.codigoEfeito == "DEUS_OBELISCO") return false
        if (!monstro.oculto && monstro.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO && temSenhorDosDragoesEmCampo()) {
            return false
        }
        return true
    }

    fun contarLetrasDestinoEmCampo(doJogador: Boolean): Int {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val monstros = if (doJogador) monstrosJogador else monstrosOponente
        val temF = zonas.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }
        if (!temF) return 0
        val idsMensagens = (zonas.filter { !it.oculta && it.carta.ehMensagemEspiritual }.map { it.carta.id } +
            monstros.filter { it.ehMensagemEspiritualMonstro && it.cartaBase.ehMensagemEspiritual }.map { it.cartaBase.id }).toSet()
        return 1 + idsMensagens.size
    }

    fun obterLetrasDestinoEmCampoTexto(doJogador: Boolean): String {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val monstros = if (doJogador) monstrosJogador else monstrosOponente
        val temF = zonas.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }
        if (!temF) return "nenhuma"
        val idsEmCampo = (zonas.filter { !it.oculta && it.carta.ehMensagemEspiritual }.map { it.carta.id } +
            monstros.filter { it.ehMensagemEspiritualMonstro && it.cartaBase.ehMensagemEspiritual }.map { it.cartaBase.id }).toSet()
        val letras = mutableListOf("F")
        if (70 in idsEmCampo) letras.add("I")
        if (71 in idsEmCampo) letras.add("N")
        if (72 in idsEmCampo) letras.add("A")
        if (73 in idsEmCampo) letras.add("L")
        return letras.joinToString("-")
    }

    internal fun limparTabuleiroEMensagensEspirituais(doJogador: Boolean): String {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val monstros = if (doJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (doJogador) cemiterioJogador else cemiterioOponente
        val nomeDono = if (doJogador) nomeJogador else nomeOponente

        val backrowDestino = zonas.filter {
            !it.oculta && (it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" || it.carta.ehMensagemEspiritual)
        }.toList()
        val monstrosDestino = monstros.filter { it.ehMensagemEspiritualMonstro }.toList()

        backrowDestino.forEach {
            zonas.remove(it)
            cemiterio.add(it.carta)
        }
        monstrosDestino.forEach {
            monstros.remove(it)
            cemiterio.add(it.cartaBase)
        }
        val totalExtras = backrowDestino.size + monstrosDestino.size
        return if (totalExtras > 0) {
            "Tabuleiro do Destino e todas as Mensagens Espirituais de $nomeDono foram enviados ao Cemitério e o progresso foi zerado!"
        } else {
            "O progresso do Tabuleiro do Destino de $nomeDono foi zerado!"
        }
    }

    internal fun acionarEfeitoSanganSeAplicavel(carta: CartaYugioh, donoEhJogador: Boolean): String {
        if (carta.codigoEfeito != "SANGAN") return ""
        val jaUsou = if (donoEhJogador) sanganUsadoNesteTurnoJogador else sanganUsadoNesteTurnoOponente
        if (jaUsou) return ""
        val deck = if (donoEhJogador) deckJogador else deckOponente
        val mao = if (donoEhJogador) maoJogador else maoOponente
        val nomeDono = if (donoEhJogador) nomeJogador else nomeOponente

        val candidatos = deck.filter { it.tipo == TipoCartaYugioh.MONSTRO && !it.ehFusao && it.atk <= 1500 }
        if (candidatos.isEmpty()) return ""
        // Prioriza peças do Exodia se existirem no Deck; senão o monstro com maior ATK <= 1500
        val escolhido = candidatos.firstOrNull { it.id in setOf(60, 61, 62, 63, 64) }
            ?: candidatos.maxByOrNull { it.atk }
            ?: return ""

        deck.remove(escolhido)
        deck.shuffle(Random(System.nanoTime()))
        mao.add(escolhido)
        if (donoEhJogador) sanganUsadoNesteTurnoJogador = true else sanganUsadoNesteTurnoOponente = true
        checarVitoriaExodia()
        return if (donoEhJogador) {
            " Efeito de Sangan: adicionou ${escolhido.nome} (${escolhido.atk} ATK) do Deck à sua mão!"
        } else {
            " Efeito de Sangan: $nomeDono buscou 1 monstro com 1500 ou menos de ATK do Deck para a mão!"
        }
    }

    internal fun verificarCampoDeCacaDasHarpias(monstroInvocado: MonstroEmCampoYugioh, invocadoPeloJogador: Boolean): String {
        if (monstroInvocado.oculto) return ""
        if (monstroInvocado.cartaBase.id !in setOf(17, 18)) return ""
        val campoHarpiaAtivo = magiaCampoJogador?.codigoEfeito == "MAGIA_CAMPO_HARPIAS" ||
            magiaCampoOponente?.codigoEfeito == "MAGIA_CAMPO_HARPIAS"
        if (!campoHarpiaAtivo) return ""
        val totalAlvos = contarAlvosBackrow(doJogador = !invocadoPeloJogador)
        if (totalAlvos <= 0) return ""
        val idxAlvo = if (invocadoPeloJogador) {
            indiceAlvoBackrowSelecionado.coerceIn(0, totalAlvos - 1)
        } else {
            0
        }
        val relato = destruirCartaBackrow(doJogador = !invocadoPeloJogador, indiceUnificado = idxAlvo) ?: return ""
        return " Efeito de Campo de Caça das Harpias: $relato"
    }

    fun checarVitoriaExodia(): Boolean {
        if (dueloEncerrado && motivoFimDuelo?.contains("EXODIA", ignoreCase = true) == true) return true
        val pecasExodia = setOf(60, 61, 62, 63, 64)
        val jogTem = pecasExodia.all { id -> maoJogador.any { it.id == id } }
        val opTem = pecasExodia.all { id -> maoOponente.any { it.id == id } }
        if (jogTem && opTem) {
            dueloEncerrado = true
            vencedorDuelo = null
            motivoFimDuelo = "EMPATE POR EXODIA! Ambos os duelistas reuniram as cinco peças proibidas simultaneamente!"
            return true
        }
        if (jogTem) {
            dueloEncerrado = true
            vencedorDuelo = nomeJogador
            motivoFimDuelo = "VITÓRIA SUPREMA POR EXODIA! Você reuniu as cinco peças proibidas na sua mão: Exodia o Proibido, Braço Direito, Braço Esquerdo, Perna Direita e Perna Esquerda! EXODIA, OBLITERAR!"
            return true
        }
        if (opTem) {
            dueloEncerrado = true
            vencedorDuelo = nomeOponente
            motivoFimDuelo = "VITÓRIA DE $nomeOponente POR EXODIA! $nomeOponente reuniu todas as cinco peças proibidas do Exodia na mão! EXODIA, OBLITERAR!"
            return true
        }
        return false
    }

    fun contarPecasExodiaNaMao(paraJogador: Boolean): Int {
        val pecasExodia = setOf(60, 61, 62, 63, 64)
        val mao = if (paraJogador) maoJogador else maoOponente
        val ids = mao.map { it.id }.toSet()
        return pecasExodia.count { it in ids }
    }

    fun comprarCarta(paraJogador: Boolean): CartaYugioh? {
        val baralho = if (paraJogador) deckJogador else deckOponente
        val mao = if (paraJogador) maoJogador else maoOponente
        if (baralho.isEmpty()) {
            dueloEncerrado = true
            vencedorDuelo = if (paraJogador) nomeOponente else nomeJogador
            motivoFimDuelo = if (paraJogador) {
                "Derrota por Deck Out: Suas cartas acabaram e você não pôde comprar!"
            } else {
                "Vitória por Deck Out: As cartas do Deck de $nomeOponente acabaram!"
            }
            return null
        }
        val carta = baralho.removeAt(0)
        mao.add(carta)
        recalcularEfeitosContinuos()
        checarVitoriaExodia()
        return carta
    }

    fun verificarFimDeDuelo(): Boolean {
        if (dueloEncerrado) return true
        if (checarVitoriaExodia()) return true
        if (lpOponente <= 0 && lpJogador <= 0) {
            lpJogador = 0
            lpOponente = 0
            dueloEncerrado = true
            vencedorDuelo = null
            motivoFimDuelo = "Empate! Ambos os duelistas chegaram a 0 Pontos de Vida simultaneamente!"
            return true
        }
        if (lpOponente <= 0) {
            lpOponente = 0
            dueloEncerrado = true
            vencedorDuelo = nomeJogador
            motivoFimDuelo = "Você zerou os Pontos de Vida de $nomeOponente!"
            return true
        }
        if (lpJogador <= 0) {
            lpJogador = 0
            dueloEncerrado = true
            vencedorDuelo = nomeOponente
            motivoFimDuelo = "$nomeOponente zerou seus Pontos de Vida!"
            return true
        }
        return false
    }

    /**
     * Regra oficial de Yu-Gi-Oh!:
     * Enquanto Jinzo estiver face para cima no campo de qualquer duelista,
     * Armadilhas e seus efeitos no campo não podem ser ativados e são anulados.
     */
    fun temJinzoEmCampo(): Boolean {
        return monstrosJogador.any { !it.oculto && it.cartaBase.codigoEfeito == "JINZO" } ||
            monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "JINZO" }
    }

    /**
     * Recalcula dinamicamente todos os efeitos contínuos de ATK/DEF em campo
     * (Slifer, Feiticeira Negra, Buster Blader), preservando modificadores
     * permanentes e bônus temporários até o final do turno.
     */
    fun recalcularEfeitosContinuos() {
        val campoHarpiaAtivo = magiaCampoJogador?.codigoEfeito == "MAGIA_CAMPO_HARPIAS" ||
            magiaCampoOponente?.codigoEfeito == "MAGIA_CAMPO_HARPIAS"
        val todosDragoesEmJogo = monstrosJogador.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
            monstrosOponente.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
            cemiterioJogador.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
            cemiterioOponente.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO }

        fun recalcularLado(
            monstrosProprios: List<MonstroEmCampoYugioh>,
            maoPropria: List<CartaYugioh>,
            monstrosRivais: List<MonstroEmCampoYugioh>,
            cemiterioRival: List<CartaYugioh>
        ) {
            val magosNosCemiterios = (cemiterioJogador + cemiterioOponente).count { it.id == 1 }
            val dragoesRivais = monstrosRivais.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
                cemiterioRival.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO }

            val temDestruidorDragoes = monstrosProprios.any { !it.oculto && it.cartaBase.codigoEfeito == "BUSTER_DESTRUIDOR_DRAGOES" }
            if (temDestruidorDragoes) {
                monstrosRivais.filter { !it.oculto && !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO }
                    .forEach { it.emAtaque = false }
            }

            for (m in monstrosProprios) {
                if (m.oculto || m.ehMensagemEspiritualMonstro) continue
                val bonusHarpia = if (campoHarpiaAtivo && m.cartaBase.tipoMonstro == TipoMonstroYugioh.BESTA_ALADA) 200 else 0
                val outrosDragoesProprios = monstrosProprios.count { it !== m && !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO }
                val baseAtk = when (m.cartaBase.codigoEfeito) {
                    "DEUS_SLIFER" -> maoPropria.size * 1000
                    "FEITICEIRA" -> m.atkBasePersonalizado + (magosNosCemiterios * 300)
                    "BUSTER" -> m.atkBasePersonalizado + (dragoesRivais * 500)
                    "BUSTER_DESTRUIDOR_DRAGOES" -> m.atkBasePersonalizado + (dragoesRivais * 1000)
                    "PALADINO_NEGRO" -> m.atkBasePersonalizado + (todosDragoesEmJogo * 500)
                    "CAVALEIRO_MESTRE_DRAGOES" -> m.atkBasePersonalizado + (outrosDragoesProprios * 500)
                    else -> m.atkBasePersonalizado
                }
                val baseDef = when (m.cartaBase.codigoEfeito) {
                    "DEUS_SLIFER" -> maoPropria.size * 1000
                    "BUSTER_DESTRUIDOR_DRAGOES" -> m.defBasePersonalizada + (dragoesRivais * 1000)
                    else -> m.defBasePersonalizada
                }
                m.atkAtual = (baseAtk + bonusHarpia + m.modificadorPermanenteAtk + m.bonusTemporarioAtkFimTurno).coerceAtLeast(0)
                m.defAtual = (baseDef + bonusHarpia).coerceAtLeast(0)
            }
        }

        recalcularLado(monstrosJogador, maoJogador, monstrosOponente, cemiterioOponente)
        recalcularLado(monstrosOponente, maoOponente, monstrosJogador, cemiterioJogador)
    }

    fun destruirMonstro(
        monstro: MonstroEmCampoYugioh,
        doJogador: Boolean,
        destruidoPeloOponente: Boolean = false
    ): Boolean {
        val campo = if (doJogador) monstrosJogador else monstrosOponente
        val removido = campo.remove(monstro)
        if (removido) {
            val donoOriginalEhJog = monstro.donoOriginalEhJogador ?: doJogador
            val cemiterioDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
            cemiterioDono.add(monstro.cartaBase)

            // Se alguma Necrofear equipada estava controlando este monstro, vai ao cemitério sem reativar efeito de monstro
            limparEquipamentoNecrofearVinculado(monstro)

            // Se era uma Mensagem Espiritual na Zona de Monstros, limpa o Tabuleiro do Destino e todas as outras mensagens!
            if (monstro.ehMensagemEspiritualMonstro) {
                limparTabuleiroEMensagensEspirituais(doJogador = donoOriginalEhJog)
            }

            // Regra oficial da Necrofear das Trevas: se foi destruída na Zona de Monstros por uma carta do oponente
            if (monstro.cartaBase.codigoEfeito == "NECROFEAR" && destruidoPeloOponente) {
                if (donoOriginalEhJog) {
                    necrofearDestruidaPeloOponenteJogador = true
                } else {
                    necrofearDestruidaPeloOponenteOponente = true
                }
            }

            // Regra oficial de Sangan: enviado do campo ao Cemitério busca 1 monstro com <= 1500 ATK
            acionarEfeitoSanganSeAplicavel(monstro.cartaBase, donoEhJogador = donoOriginalEhJog)
            recalcularEfeitosContinuos()
        }
        return removido
    }

    internal fun limparEquipamentoNecrofearVinculado(monstroRemovido: MonstroEmCampoYugioh) {
        val eqJog = zonasMagiaArmadilhaJogador.filter { it.ehEquipamentoNecrofear && it.monstroAlvoEquipado === monstroRemovido }
        eqJog.forEach {
            zonasMagiaArmadilhaJogador.remove(it)
            cemiterioJogador.add(it.carta)
        }
        val eqOp = zonasMagiaArmadilhaOponente.filter { it.ehEquipamentoNecrofear && it.monstroAlvoEquipado === monstroRemovido }
        eqOp.forEach {
            zonasMagiaArmadilhaOponente.remove(it)
            cemiterioOponente.add(it.carta)
        }
    }

    /**
     * Lista unificada de alvos de Magia/Armadilha de um duelista (Zonas 1..N + Magia de Campo se houver).
     */
    fun obterAlvosBackrowDescritivos(doJogador: Boolean, visivelParaJogador: Boolean): List<String> {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val campoMag = if (doJogador) magiaCampoJogador else magiaCampoOponente
        val lista = mutableListOf<String>()
        zonas.forEachIndexed { idx, z ->
            lista.add("Zona ${idx + 1}: ${z.falarStatus(visivelParaJogador)}")
        }
        if (campoMag != null) {
            lista.add("Magia de Campo: ${campoMag.nome}")
        }
        return lista
    }

    fun contarAlvosBackrow(doJogador: Boolean): Int {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val campoMag = if (doJogador) magiaCampoJogador else magiaCampoOponente
        return zonas.size + if (campoMag != null) 1 else 0
    }

    /**
     * Destrói 1 carta de Magia ou Armadilha (incluindo Magia de Campo) aplicando todas as consequências oficiais:
     * - Tabuleiro do Destino saindo de campo: envia todos os Tabuleiros/Mensagens Espirituais do dono ao Cemitério e zera progresso.
     * - Mundo Toon destruído: destrói imediatamente todos os monstros Toon do controlador.
     * - Necrofear das Trevas equipada destruída: devolve controle do monstro ao dono original sem reativar Necrofear.
     */
    fun destruirCartaBackrow(doJogador: Boolean, indiceUnificado: Int): String? {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemiterio = if (doJogador) cemiterioJogador else cemiterioOponente
        val campoMag = if (doJogador) magiaCampoJogador else magiaCampoOponente
        val nomeDono = if (doJogador) nomeJogador else nomeOponente

        if (indiceUnificado == zonas.size && campoMag != null) {
            if (doJogador) magiaCampoJogador = null else magiaCampoOponente = null
            cemiterio.add(campoMag)
            recalcularEfeitosContinuos()
            return "Magia de Campo ${campoMag.nome} de $nomeDono foi destruída!"
        }
        if (indiceUnificado !in zonas.indices) return null

        val alvo = zonas.removeAt(indiceUnificado)
        cemiterio.add(alvo.carta)
        val extras = mutableListOf<String>()

        // 1. Consequência oficial de Tabuleiro do Destino OU qualquer carta real de Mensagem Espiritual (I, N, A, L) saindo do campo
        if (!alvo.oculta && (alvo.carta.codigoEfeito == "ARM_DESTINO_BAKURA" || alvo.carta.ehMensagemEspiritual)) {
            extras.add(limparTabuleiroEMensagensEspirituais(doJogador = doJogador))
        }

        // 2. Consequência oficial de Mundo Toon destruído
        if (!alvo.oculta && alvo.carta.codigoEfeito == "MAGIA_MUNDO_TOON" && !temMundoToonAtivo(doJogador)) {
            val campoMonstros = if (doJogador) monstrosJogador else monstrosOponente
            val toons = campoMonstros.filter { it.cartaBase.ehToon }.toList()
            if (toons.isNotEmpty()) {
                toons.forEach { destruirMonstro(it, doJogador = doJogador, destruidoPeloOponente = false) }
                extras.add("Sem Mundo Toon, os monstros Toon de $nomeDono foram destruídos: ${toons.joinToString(", ") { it.cartaBase.nome }}!")
            }
        }

        // 3. Consequência oficial de Necrofear das Trevas equipada destruída (devolve controle, NÃO reativa)
        if (alvo.ehEquipamentoNecrofear && alvo.monstroAlvoEquipado != null) {
            val roubado = alvo.monstroAlvoEquipado!!
            val campoAtual = if (doJogador) monstrosJogador else monstrosOponente
            val campoOriginal = if (doJogador) monstrosOponente else monstrosJogador
            if (campoAtual.remove(roubado)) {
                roubado.donoOriginalEhJogador = null
                if (campoOriginal.size < MAX_ZONAS_MONSTRO) {
                    campoOriginal.add(roubado)
                    extras.add("${roubado.cartaBase.nome} retornou imediatamente ao controle do seu dono original!")
                } else {
                    val cemOriginal = if (doJogador) cemiterioOponente else cemiterioJogador
                    cemOriginal.add(roubado.cartaBase)
                    extras.add("Não havia zona livre para ${roubado.cartaBase.nome} retornar, então ele foi enviado ao Cemitério!")
                }
            }
        }

        recalcularEfeitosContinuos()
        val nomeCarta = if (alvo.oculta) "${alvo.carta.nome} (que estava oculta)" else alvo.carta.nome
        val extraTxt = if (extras.isNotEmpty()) " " + extras.joinToString(" ") else ""
        return "$nomeCarta de $nomeDono foi destruída!$extraTxt"
    }

    fun destruirTodasBackrows(doJogador: Boolean): List<String> {
        val relatos = mutableListOf<String>()
        while (contarAlvosBackrow(doJogador) > 0) {
            val msg = destruirCartaBackrow(doJogador, 0)
            if (msg != null) relatos.add(msg) else break
        }
        return relatos
    }

    fun obterProximoMonstroAtacanteJogador(): MonstroEmCampoYugioh? {
        val elegiveis = monstrosJogador.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
        if (elegiveis.isEmpty()) return null
        val idx = indiceAtacanteSelecionado.coerceIn(0, elegiveis.lastIndex)
        return elegiveis[idx]
    }

    fun obterProximoMonstroMudarPosicaoJogador(): MonstroEmCampoYugioh? {
        return monstrosJogador.firstOrNull { !it.ehMensagemEspiritualMonstro && !it.invocadoNesteTurno && !it.mudouPosicaoNesteTurno && !it.jaAtacouNesteTurno }
    }

    fun obterAlvoAtaqueOponenteAtual(): MonstroEmCampoYugioh? {
        val atacaveis = monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }
        if (atacaveis.isEmpty()) return null
        val idx = indiceAlvoAtaqueSelecionado.coerceIn(0, atacaveis.lastIndex)
        return atacaveis[idx]
    }

    fun falarResumoCampo(): String {
        val mOp = if (monstrosOponente.isEmpty()) "nenhum monstro" else {
            monstrosOponente.mapIndexed { i, m -> "Monstro ${i + 1}: ${m.falarStatus(visivelParaJogador = false)}" }.joinToString(", ")
        }
        val backOp = if (zonasMagiaArmadilhaOponente.isEmpty()) "sem magias ou armadilhas" else {
            zonasMagiaArmadilhaOponente.mapIndexed { i, b -> "Zona ${i + 1}: ${b.falarStatus(visivelParaJogador = false)}" }.joinToString(", ")
        }
        val campoOpTxt = magiaCampoOponente?.let { " Magia de Campo de $nomeOponente: ${it.nome}." } ?: ""

        val mJog = if (monstrosJogador.isEmpty()) "nenhum monstro" else {
            monstrosJogador.mapIndexed { i, m -> "Monstro ${i + 1}: ${m.falarStatus(visivelParaJogador = true)}" }.joinToString(", ")
        }
        val backJog = if (zonasMagiaArmadilhaJogador.isEmpty()) "sem magias ou armadilhas" else {
            zonasMagiaArmadilhaJogador.mapIndexed { i, b -> "Zona ${i + 1}: ${b.falarStatus(visivelParaJogador = true)}" }.joinToString(", ")
        }
        val campoJogTxt = magiaCampoJogador?.let { " Sua Magia de Campo: ${it.nome}." } ?: ""

        val espadasJog = obterTurnosEspadasAtivas(doJogador = true)
        val espadasOp = obterTurnosEspadasAtivas(doJogador = false)
        val espadasTxt = if (espadasJog > 0) " Suas Espadas da Luz Reveladora impedem $nomeOponente de atacar por $espadasJog turno(s)." else ""
        val espadasOpTxt = if (espadasOp > 0) " Espadas da Luz Reveladora de $nomeOponente impedem você de atacar por $espadasOp turno(s)." else ""
        val exodiaContador = contarPecasExodiaNaMao(paraJogador = true)
        val exodiaTxt = if (exodiaContador > 0) " Peças do Exodia na sua mão: $exodiaContador de 5." else ""
        val jinzoTxt = if (temJinzoEmCampo()) " Efeito contínuo de Jinzo ativo: armadilhas anuladas." else ""
        val banidasTxt = if (cartasBanidasJogador.isNotEmpty()) ", Banidas: ${cartasBanidasJogador.size}" else ""

        return "Turno $turnoNumero, ${faseAtual.nomeExibicao}. Pontos de Vida: $nomeJogador $lpJogador contra $lpOponente de $nomeOponente. " +
            "Campo de $nomeOponente (${monstrosOponente.size}/$MAX_ZONAS_MONSTRO monstros): $mOp. Zonas de Magia e Armadilha (${zonasMagiaArmadilhaOponente.size}/$MAX_ZONAS_MAGIA_ARMADILHA): $backOp.$campoOpTxt " +
            "Seu campo (${monstrosJogador.size}/$MAX_ZONAS_MONSTRO monstros): $mJog. Zonas de Magia e Armadilha (${zonasMagiaArmadilhaJogador.size}/$MAX_ZONAS_MAGIA_ARMADILHA): $backJog.$campoJogTxt" +
            "$espadasTxt$espadasOpTxt$exodiaTxt$jinzoTxt " +
            "Mão: ${maoJogador.size} carta(s), Deck Principal: ${deckJogador.size}, Cemitério: ${cemiterioJogador.size}$banidasTxt, Deck Adicional: ${extraDeckJogador.size}."
    }

    /**
     * Aplica o efeito contínuo do Slifer do oponente quando um monstro é invocado em Posição de Ataque:
     * reduz 2000 ATK e destrói o monstro se o ATK chegar a 0 por causa desse efeito.
     */
    internal fun verificarEfeitoSliferOponenteNaInvocacao(
        monstroInvocado: MonstroEmCampoYugioh,
        invocadoPeloJogador: Boolean
    ): String {
        if (!monstroInvocado.emAtaque || monstroInvocado.oculto) return ""
        if (monstroInvocado.cartaBase.ehDeusEgipcio && !monstroInvocado.invocadoEspecialmente) return ""
        val campoRival = if (invocadoPeloJogador) monstrosOponente else monstrosJogador
        val temSliferRival = campoRival.any { !it.oculto && it.cartaBase.codigoEfeito == "DEUS_SLIFER" }
        if (!temSliferRival) return ""

        monstroInvocado.modificadorPermanenteAtk -= 2000
        recalcularEfeitosContinuos()
        return if (monstroInvocado.atkAtual <= 0) {
            destruirMonstro(monstroInvocado, doJogador = invocadoPeloJogador, destruidoPeloOponente = true)
            " Efeito de Slifer, o Dragão Celeste: ${monstroInvocado.cartaBase.nome} perdeu 2000 de Ataque, chegou a 0 e foi destruído!"
        } else {
            " Efeito de Slifer, o Dragão Celeste: ${monstroInvocado.cartaBase.nome} perdeu 2000 de Ataque e ficou com ${monstroInvocado.atkAtual} ATK!"
        }
    }

    /**
     * Regra oficial do Buraco Armadilha (Trap Hole):
     * Ativa na Invocação-Normal ou Invocação-Virar (Flip Summon) de um monstro com 1000+ ATK.
     * Não ativa em Invocação-Especial, nem no mesmo turno em que foi baixada, nem sob Jinzo,
     * nem na Invocação Normal dos Deuses Egípcios, nem contra Dragão protegido por Senhor dos Dragões.
     */
    internal fun verificarBuracoArmadilhaNaInvocacao(
        monstroInvocado: MonstroEmCampoYugioh,
        invocadoPeloJogador: Boolean
    ): String {
        if (monstroInvocado.oculto || monstroInvocado.invocadoEspecialmente) return ""
        if (monstroInvocado.cartaBase.ehDeusEgipcio) return ""
        if (temJinzoEmCampo()) return ""
        if (monstroInvocado.atkAtual < 1000) return ""
        if (!podeSerAlvoDeEfeito(monstroInvocado)) return ""

        val zonasDefensor = if (invocadoPeloJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemiterioDefensor = if (invocadoPeloJogador) cemiterioOponente else cemiterioJogador
        val nomeDefensor = if (invocadoPeloJogador) nomeOponente else nomeJogador

        val trapHole = zonasDefensor.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_BURACO" && it.turnoColocada < turnoNumero
        } ?: return ""

        zonasDefensor.remove(trapHole)
        cemiterioDefensor.add(trapHole.carta)
        destruirMonstro(monstroInvocado, doJogador = invocadoPeloJogador, destruidoPeloOponente = true)
        return " $nomeDefensor ativou Buraco Armadilha! ${monstroInvocado.cartaBase.nome} (${monstroInvocado.atkAtual} ATK) foi destruído no momento da invocação!"
    }

    /**
     * Regra oficial de Invocação Normal (Ataque face para cima) ou Baixar / Normal Set (Defesa oculta).
     */
    fun invocarMonstroNormalOuBaixar(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean,
        indicesTributos: List<Int>? = null
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Invocação Normal ou Baixar só é permitida na Fase Principal, antes da Fase de Batalha.")
        }
        if (invocacaoNormalUsadaNoTurno || usouLavaGolemNoTurno) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Você só pode realizar 1 Invocação Normal ou Baixar por turno.")
        }

        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente

        if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida na mão.")
        val carta = mao[indiceMao]
        if (carta.tipo != TipoCartaYugioh.MONSTRO) {
            return ResultadoAcaoYugioh(false, "${carta.nome} não é uma carta de monstro.")
        }
        if (carta.ehFusao) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} é um Monstro de Fusão do Deck Adicional e só pode entrar por Invocação-Fusão.")
        }
        if (carta.ehRitual) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} é um Monstro de Ritual e não pode ser Invocado Normalmente nem Baixado. Use sua Magia de Ritual.")
        }
        if (carta.codigoEfeito == "LAVA_GOLEM") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Lava Golem não pode ser Invocado Normalmente. Use a Invocação-Especial tributando 2 monstros do oponente.")
        }
        if (carta.codigoEfeito == "NECROFEAR") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Necrofear das Trevas não pode ser Invocada Normalmente nem Baixada. Use a Invocação-Especial banindo 3 monstros Demônio do seu Cemitério.")
        }
        if (carta.codigoEfeito == "IRMAS_HARPIA") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Irmãs de Harpia não pode ser Invocada Normalmente nem Baixada. Use a Magia Egoísta Elegante com Dama Harpia em campo.")
        }
        if (carta.ehToon) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} é um monstro Toon e não pode ser Invocado Normalmente nem Baixado. Ative Mundo Toon e use a Invocação-Especial Toon.")
        }
        if (carta.ehDeusEgipcio && !emAtaque) {
            return ResultadoAcaoYugioh(false, "Regra oficial dos Deuses Egípcios: ${carta.nome} exige 3 tributos para Invocação Normal e não pode ser Baixado em Posição de Defesa oculta.")
        }

        val tributos = carta.tributosNecessarios
        var txtTributo = ""
        val txtSanganList = mutableListOf<String>()
        if (tributos > 0) {
            val tributaveis = campo.filter { !it.ehMensagemEspiritualMonstro }
            if (tributaveis.size < tributos) {
                return ResultadoAcaoYugioh(
                    false,
                    "Tributo insuficiente! ${carta.nome} (Nível ${carta.nivel}) exige $tributos monstro(s) no seu campo como tributo, mas você tem ${tributaveis.size}."
                )
            }
            val escolhidos: List<MonstroEmCampoYugioh> = if (indicesTributos != null && indicesTributos.size == tributos && indicesTributos.all { it in campo.indices && !campo[it].ehMensagemEspiritualMonstro }) {
                indicesTributos.distinct().map { campo[it] }
            } else {
                // Escolhe os monstros de menor ATK para tributar
                tributaveis.sortedBy { it.atkAtual }.take(tributos)
            }
            if (escolhidos.size < tributos) {
                return ResultadoAcaoYugioh(false, "Selecione $tributos monstros distintos para o tributo.")
            }
            val nomesSacrificados = escolhidos.map { it.cartaBase.nome }
            escolhidos.forEach {
                campo.remove(it)
                val donoOriginalEhJog = it.donoOriginalEhJogador ?: paraJogador
                val cemDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
                cemDono.add(it.cartaBase)
                limparEquipamentoNecrofearVinculado(it)
                val msgSangan = acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOriginalEhJog)
                if (msgSangan.isNotBlank()) txtSanganList.add(msgSangan)
            }
            txtTributo = "Tributo realizado com ${nomesSacrificados.joinToString(" e ")}! "
        } else {
            val limZonas = limiteZonasMonstro(paraJogador)
            if (campo.size >= limZonas) {
                return ResultadoAcaoYugioh(
                    false,
                    "Regra oficial: Suas $limZonas Zona(s) de Monstro disponíveis estão ocupadas! Não é permitido substituir um monstro sem fazer Invocação-Tributo."
                )
            }
        }

        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)

        val novoMonstro = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = !emAtaque,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = false
        )

        var txtEfeito = ""
        var somAplausos = carta.ehDeusEgipcio
        if (emAtaque && carta.codigoEfeito == "DRAGAO_RA") {
            val lpAtual = if (paraJogador) lpJogador else lpOponente
            if (lpAtual > 100) {
                val pago = lpAtual - 100
                if (paraJogador) lpJogador = 100 else lpOponente = 100
                novoMonstro.atkBasePersonalizado = pago
                novoMonstro.defBasePersonalizada = pago
                novoMonstro.atkAtual = pago
                novoMonstro.defAtual = pago
                txtEfeito = " Poder Divino de Rá: pagou $pago LP (restam 100 LP) e o Dragão Alado de Rá atingiu $pago de Ataque e Defesa!"
            } else {
                txtEfeito = " O Dragão Alado de Rá entrou em campo sem LP excedentes para converter (0 ATK / 0 DEF)."
            }
        }

        campo.add(novoMonstro)
        invocacoesNormaisUsadasNoTurno++
        recalcularEfeitosContinuos()

        val txtSlifer = if (campo.contains(novoMonstro)) verificarEfeitoSliferOponenteNaInvocacao(novoMonstro, paraJogador) else ""
        val txtTrapHole = if (campo.contains(novoMonstro)) verificarBuracoArmadilhaNaInvocacao(novoMonstro, paraJogador) else ""
        val txtCampoHarpia = if (campo.contains(novoMonstro)) verificarCampoDeCacaDasHarpias(novoMonstro, paraJogador) else ""
        val txtSangan = txtSanganList.joinToString("")

        val modoTxt = if (emAtaque) {
            "invocado em Posição de Ataque (${novoMonstro.atkAtual} ATK)"
        } else {
            "baixado oculto em Posição de Defesa (${novoMonstro.defAtual} DEF)"
        }
        val ator = if (paraJogador) "Você colocou" else "$nomeOponente colocou"
        val msg = if (emAtaque) {
            "$txtTributo${carta.nome} foi $modoTxt!$txtEfeito$txtSangan$txtCampoHarpia$txtSlifer$txtTrapHole"
        } else {
            if (paraJogador) "$txtTributo${carta.nome} foi $modoTxt!$txtSangan" else "$txtTributo$ator um monstro oculto em Posição de Defesa.$txtSangan"
        }
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = msg,
            somNegativo = txtTrapHole.isNotBlank() || txtSlifer.contains("destruído"),
            somAplausos = somAplausos
        )
    }

    /**
     * Regra oficial de Dragão Cibernético (Cyber Dragon):
     * Se apenas o oponente controla monstro(s) e seu campo está vazio, pode Invocar Especialmente da mão.
     */
    fun invocarEspecialDragaoCibernetico(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Invocação-Especial do Dragão Cibernético só pode ser feita na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador

        if (indiceMao !in mao.indices || mao[indiceMao].codigoEfeito != "CYBER_DRAGON") {
            return ResultadoAcaoYugioh(false, "Selecione o Dragão Cibernético na mão.")
        }
        if (campoProprio.isNotEmpty() || campoRival.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Dragão Cibernético só pode ser Invocado Especialmente se apenas o oponente controlar monstros.")
        }

        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        val cyber = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false, // Invocação-Especial é SEMPRE face para cima!
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campoProprio.add(cyber)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(cyber, paraJogador)
        val posTxt = if (emAtaque) "Ataque (${cyber.atkAtual} ATK)" else "Defesa face para cima (${cyber.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial! Dragão Cibernético entrou em $posTxt sem gastar sua Invocação Normal!$txtSlifer",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Lava Golem:
     * Tributa 2 monstros do oponente e entra por Invocação-Especial face para cima no campo do oponente.
     * Impede o invocador de realizar Invocação Normal/Baixar neste turno.
     */
    fun invocarEspecialLavaGolem(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Lava Golem só pode ser Invocado Especialmente na Fase Principal.")
        }
        if (invocacaoNormalUsadaNoTurno || usouLavaGolemNoTurno) {
            return ResultadoAcaoYugioh(false, "Regra oficial do Lava Golem: você não pode fazer Invocação Normal ou Baixar no turno em que invoca Lava Golem.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val cemiterioRival = if (paraJogador) cemiterioOponente else cemiterioJogador

        if (indiceMao !in mao.indices || mao[indiceMao].codigoEfeito != "LAVA_GOLEM") {
            return ResultadoAcaoYugioh(false, "Selecione Lava Golem na mão.")
        }
        val tributaveisRival = campoRival.filter { !it.ehMensagemEspiritualMonstro }
        if (tributaveisRival.size < 2) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Lava Golem exige tributar 2 monstros no campo do oponente, mas o oponente tem apenas ${tributaveisRival.size}.")
        }

        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)

        val tributados = tributaveisRival.sortedByDescending { it.atkAtual }.take(2)
        val nomesTrib = tributados.map { it.cartaBase.nome }
        tributados.forEach {
            campoRival.remove(it)
            val donoOriginalEhJog = it.donoOriginalEhJogador ?: !paraJogador
            val cemDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
            cemDono.add(it.cartaBase)
            limparEquipamentoNecrofearVinculado(it)
            acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOriginalEhJog)
        }

        val golem = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true,
            donoOriginalEhJogador = paraJogador
        )
        campoRival.add(golem)
        invocacaoNormalUsadaNoTurno = true
        usouLavaGolemNoTurno = true
        val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
        invocadosEsp.add(carta.id)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(golem, invocadoPeloJogador = !paraJogador)

        val nomeAlvo = if (paraJogador) nomeOponente else nomeJogador
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial de Lava Golem! Tributou ${nomesTrib.joinToString(" e ")} do campo de $nomeAlvo e invocou Lava Golem (3000 ATK) no campo de $nomeAlvo! Ele sofrerá 1000 de dano a cada Fase de Espera.$txtSlifer",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Necrofear das Trevas (Dark Necrofear):
     * Não pode ser Invocada Normalmente/Baixada. Deve primeiro ser Invocada Especialmente da mão
     * banindo 3 monstros do tipo Demônio (Fiend) do seu Cemitério (não gasta Invocação Normal).
     */
    fun invocarEspecialNecrofear(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Necrofear das Trevas só pode ser Invocada Especialmente na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val banidas = if (paraJogador) cartasBanidasJogador else cartasBanidasOponente
        val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente

        if (indiceMao !in mao.indices || mao[indiceMao].codigoEfeito != "NECROFEAR") {
            return ResultadoAcaoYugioh(false, "Selecione Necrofear das Trevas na mão.")
        }
        if (campo.size >= MAX_ZONAS_MONSTRO) {
            return ResultadoAcaoYugioh(false, "Regra oficial: suas $MAX_ZONAS_MONSTRO Zonas de Monstro estão ocupadas! Libere 1 espaço antes de invocar Necrofear das Trevas.")
        }
        val demoniosCemiterio = cemiterio.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO }
        if (demoniosCemiterio.size < 3) {
            return ResultadoAcaoYugioh(
                false,
                "Regra oficial: Necrofear das Trevas exige banir 3 monstros do tipo Demônio do seu Cemitério, mas você tem apenas ${demoniosCemiterio.size}."
            )
        }

        val banidos = demoniosCemiterio.take(3)
        banidos.forEach {
            cemiterio.remove(it)
            banidas.add(it)
        }
        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        invocadosEsp.add(carta.id)

        val necro = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(necro)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(necro, paraJogador)
        val posTxt = if (emAtaque) "Ataque (${necro.atkAtual} ATK)" else "Defesa face para cima (${necro.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial! Banidos 3 Demônios (${banidos.joinToString(", ") { it.nome }}) do Cemitério para invocar Necrofear das Trevas em $posTxt!$txtSlifer",
            somPositivo = true,
            somAplausos = true
        )
    }

    /**
     * Regra oficial de Monstros Toon clássicos (Crânio Invocado Toon / Manga Ryu-Ran Toon):
     * Não podem ser Invocados Normalmente/Baixados. Exigem Mundo Toon face para cima e tributar 1 ou 2 monstros
     * para Invocação-Especial da mão (não consome Invocação Normal; não pode atacar no turno em que entra).
     */
    fun invocarEspecialToon(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Monstros Toon só podem ser Invocados Especialmente na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente

        if (indiceMao !in mao.indices || !mao[indiceMao].ehToon) {
            return ResultadoAcaoYugioh(false, "Selecione um monstro Toon na mão.")
        }
        if (!temMundoToonAtivo(paraJogador)) {
            return ResultadoAcaoYugioh(false, "Regra oficial: você precisa controlar Mundo Toon face para cima para Invocar Especialmente ${mao[indiceMao].nome}.")
        }
        val carta = mao[indiceMao]
        val tributos = carta.tributosNecessarios
        val tributaveis = campo.filter { !it.ehMensagemEspiritualMonstro }
        var txtTrib = ""
        if (tributos > 0) {
            if (tributaveis.size < tributos) {
                return ResultadoAcaoYugioh(false, "Tributo insuficiente! ${carta.nome} exige tributar $tributos monstro(s) em campo, mas você tem ${tributaveis.size}.")
            }
            val sacrificados = tributaveis.sortedBy { it.atkAtual }.take(tributos)
            val nomesSac = sacrificados.map { it.cartaBase.nome }
            sacrificados.forEach {
                campo.remove(it)
                val donoOriginalEhJog = it.donoOriginalEhJogador ?: paraJogador
                val cemDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
                cemDono.add(it.cartaBase)
                limparEquipamentoNecrofearVinculado(it)
                acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOriginalEhJog)
            }
            txtTrib = "Tributou ${nomesSac.joinToString(" e ")} e "
        } else {
            val limZonas = limiteZonasMonstro(paraJogador)
            if (campo.size >= limZonas) {
                return ResultadoAcaoYugioh(false, "Regra oficial: suas $limZonas Zona(s) de Monstro estão ocupadas!")
            }
        }

        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        invocadosEsp.add(carta.id)

        val toon = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(toon)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(toon, paraJogador)
        val posTxt = if (emAtaque) "Ataque (${toon.atkAtual} ATK)" else "Defesa face para cima (${toon.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial Toon! ${txtTrib}invocou ${carta.nome} em $posTxt! Ele não poderá atacar neste turno.$txtSlifer",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Vírus Esmagador de Cartas (Crush Card Virus):
     * Requer a armadilha baixada em turno anterior, sem Jinzo, e tributa 1 monstro de Atributo Trevas
     * com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh) para destruir TODOS os monstros com
     * 1500 ou mais de ATK no campo e na mão do oponente!
     */
    fun ativarVirusEsmagadorDeCartas(paraJogador: Boolean): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (temJinzoEmCampo()) {
            return ResultadoAcaoYugioh(false, "Efeito contínuo de Jinzo ativo: Vírus Esmagador de Cartas não pode ser ativado.")
        }
        val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val maoRival = if (paraJogador) maoOponente else maoJogador
        val cemRival = if (paraJogador) cemiterioOponente else cemiterioJogador

        val virus = zonas.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_VIRUS_KAIBA" && it.turnoColocada < turnoNumero
        } ?: return ResultadoAcaoYugioh(false, "Não há Vírus Esmagador de Cartas baixado em turno anterior para ativar.")

        val tributoTrevas = campoProprio.firstOrNull {
            !it.ehMensagemEspiritualMonstro && it.cartaBase.ehTrevas && it.atkAtual <= 1000
        } ?: return ResultadoAcaoYugioh(
            false,
            "Regra oficial: Vírus Esmagador de Cartas exige tributar 1 monstro de Atributo Trevas com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh)."
        )

        zonas.remove(virus)
        cemProprio.add(virus.carta)

        campoProprio.remove(tributoTrevas)
        val donoTrib = tributoTrevas.donoOriginalEhJogador ?: paraJogador
        (if (donoTrib) cemiterioJogador else cemiterioOponente).add(tributoTrevas.cartaBase)
        limparEquipamentoNecrofearVinculado(tributoTrevas)
        val txtSangan = acionarEfeitoSanganSeAplicavel(tributoTrevas.cartaBase, donoEhJogador = donoTrib)

        val destruidosCampo = campoRival.filter { !it.ehMensagemEspiritualMonstro && !it.oculto && it.atkAtual >= 1500 }.toList()
        destruidosCampo.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }

        val destruidosMao = maoRival.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.atk >= 1500 }.toList()
        destruidosMao.forEach {
            maoRival.remove(it)
            cemRival.add(it)
        }
        ajustarSelecaoMao(!paraJogador)
        recalcularEfeitosContinuos()
        verificarFimDeDuelo()

        val nomesCampo = if (destruidosCampo.isEmpty()) "nenhum no campo" else destruidosCampo.joinToString(", ") { it.cartaBase.nome }
        val nomesMao = if (destruidosMao.isEmpty()) "nenhum na mão" else destruidosMao.joinToString(", ") { it.nome }
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Vírus Esmagador de Cartas ativado! Tributou ${tributoTrevas.cartaBase.nome}! Destruídos com 1500+ ATK — Campo: $nomesCampo; Mão: $nomesMao.$txtSangan",
            somPositivo = true,
            somAplausos = true
        )
    }

    /**
     * Ativa face para cima uma Armadilha Contínua já baixada em turno anterior (ex.: Tabuleiro do Destino -> letra F).
     */
    fun ativarArmadilhaContinua(paraJogador: Boolean, indiceZona: Int = -1): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (temJinzoEmCampo()) {
            return ResultadoAcaoYugioh(false, "Efeito contínuo de Jinzo ativo: cartas de Armadilha não podem ser ativadas.")
        }
        val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val alvo = if (indiceZona in zonas.indices) {
            zonas[indiceZona]
        } else {
            zonas.firstOrNull { it.oculta && it.carta.tipo == TipoCartaYugioh.ARMADILHA && it.carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CONTINUA }
        } ?: return ResultadoAcaoYugioh(false, "Não há Armadilha Contínua oculta para ativar.")

        if (!alvo.oculta) {
            return ResultadoAcaoYugioh(false, "${alvo.carta.nome} já está ativa face para cima.")
        }
        if (alvo.turnoColocada >= turnoNumero) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${alvo.carta.nome} não pode ser ativada no mesmo turno em que foi baixada.")
        }
        if (alvo.carta.codigoEfeito == "ARM_DESTINO_BAKURA") {
            if (zonas.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }) {
                return ResultadoAcaoYugioh(false, "Você já controla um Tabuleiro do Destino ativo face para cima em campo.")
            }
            alvo.oculta = false
            alvo.contadorProgresso = 1
            val nomeDono = if (paraJogador) nomeJogador else nomeOponente
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "Tabuleiro do Destino de $nomeDono foi ativado face para cima com a letra F (1 de 5)! Ao final de cada turno do oponente, colocará I, N, A e L!",
                somPositivo = true
            )
        }
        alvo.oculta = false
        return ResultadoAcaoYugioh(true, "${alvo.carta.nome} foi ativada face para cima!", somPositivo = true)
    }

    /**
     * Regra oficial de Baixar Armadilha em uma das 3 Zonas de Magia e Armadilha.
     * Nunca substitui carta existente e registra turnoColocada para impedir ativação no mesmo turno.
     */
    fun baixarArmadilha(paraJogador: Boolean, indiceMao: Int): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: só é permitido baixar Armadilhas na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida.")
        val carta = mao[indiceMao]
        if (carta.tipo != TipoCartaYugioh.ARMADILHA) {
            return ResultadoAcaoYugioh(false, "${carta.nome} não é uma carta de Armadilha.")
        }
        if (zonas.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
            return ResultadoAcaoYugioh(
                false,
                "Regra oficial: todas as $MAX_ZONAS_MAGIA_ARMADILHA Zonas de Magia e Armadilha estão ocupadas! Não é permitido substituir uma carta já baixada."
            )
        }

        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        zonas.add(CartaBackrowEmCampoYugioh(carta = carta, oculta = true, turnoColocada = turnoNumero))
        recalcularEfeitosContinuos()
        val msg = if (paraJogador) {
            "Armadilha ${carta.nome} baixada virada para baixo na Zona ${zonas.size} de $MAX_ZONAS_MAGIA_ARMADILHA. Ela poderá ser ativada a partir do próximo turno."
        } else {
            "$nomeOponente baixou uma carta de Armadilha virada para baixo."
        }
        return ResultadoAcaoYugioh(true, msg)
    }

    /**
     * Regra oficial de Mudança Manual de Posição e Invocação-Virar (Flip Summon).
     */
    fun mudarPosicaoMonstro(paraJogador: Boolean, monstro: MonstroEmCampoYugioh): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: mudança de posição só é permitida na Fase Principal, antes de atacar.")
        }
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        if (!campo.contains(monstro)) return ResultadoAcaoYugioh(false, "Monstro não está em campo.")
        if (monstro.invocadoNesteTurno || monstro.mudouPosicaoNesteTurno || monstro.jaAtacouNesteTurno) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${monstro.cartaBase.nome} não pode mudar de posição neste turno (foi invocado, já atacou ou já mudou de posição).")
        }

        val eraOculto = monstro.oculto
        if (eraOculto) {
            // Invocação-Virar (Flip Summon): defesa oculta -> ataque face para cima
            monstro.emAtaque = true
            monstro.oculto = false
            monstro.mudouPosicaoNesteTurno = true
            recalcularEfeitosContinuos()
            val txtTrap = verificarBuracoArmadilhaNaInvocacao(monstro, paraJogador)
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "Invocação-Virar! ${monstro.cartaBase.nome} foi virado face para cima em Posição de Ataque (${monstro.atkAtual} ATK)!$txtTrap",
                somNegativo = txtTrap.isNotBlank()
            )
        } else {
            monstro.emAtaque = !monstro.emAtaque
            monstro.oculto = false
            monstro.mudouPosicaoNesteTurno = true
            val novaPos = if (monstro.emAtaque) "Posição de Ataque (${monstro.atkAtual} ATK)" else "Posição de Defesa face para cima (${monstro.defAtual} DEF)"
            return ResultadoAcaoYugioh(true, "${monstro.cartaBase.nome} mudou para $novaPos.")
        }
    }

    /**
     * Buraco Negro: destrói TODOS os monstros em campo de ambos os jogadores (Mensagens Espirituais no campo de monstros são imunes).
     */
    fun aplicarBuracoNegro(ativadoPeloJogador: Boolean? = null): Boolean {
        val listaJog = monstrosJogador.filter { !it.ehMensagemEspiritualMonstro }.toList()
        val listaOp = monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }.toList()
        if (listaJog.isEmpty() && listaOp.isEmpty()) return false
        listaJog.forEach { destruirMonstro(it, doJogador = true, destruidoPeloOponente = ativadoPeloJogador == false) }
        listaOp.forEach { destruirMonstro(it, doJogador = false, destruidoPeloOponente = ativadoPeloJogador == true) }
        recalcularEfeitosContinuos()
        return true
    }

    /**
     * Raigeki (regra oficial Konami): destrói TODOS os monstros que o oponente controla (Mensagens Espirituais são imunes).
     */
    fun aplicarRaigekiTodos(contraOponente: Boolean): List<MonstroEmCampoYugioh> {
        val campoAlvo = if (contraOponente) monstrosOponente else monstrosJogador
        val lista = campoAlvo.filter { !it.ehMensagemEspiritualMonstro }.toList()
        if (lista.isEmpty()) return emptyList()
        lista.forEach { destruirMonstro(it, doJogador = !contraOponente, destruidoPeloOponente = true) }
        return lista
    }

    /**
     * Compatibilidade legada: delega para a regra oficial de Raigeki (todos os monstros do oponente).
     */
    fun aplicarRaigeki(contraOponente: Boolean): MonstroEmCampoYugioh? {
        return aplicarRaigekiTodos(contraOponente).firstOrNull()
    }

    /**
     * Renascimento do Monstro (Monster Reborn - regra oficial):
     * - Exige zona de monstro livre (< 3 monstros no campo)
     * - Não pode reviver O Dragão Alado de Rá, Lava Golem, nem Monstros de Fusão que não foram devidamente invocados por Fusão
     * - Invoca Especialmente face para cima; se for Slifer ou Obelisco, vai ao cemitério na End Phase!
     */
    fun aplicarRenascimentoDoMonstro(paraJogador: Boolean, emAtaque: Boolean = true): MonstroEmCampoYugioh? {
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        if (campo.size >= MAX_ZONAS_MONSTRO) return null

        val elegiveisJog = cemiterioJogador.filter { podeSerRevividoPorRenascimento(it, doCemiterioDoJogador = true) }
        val elegiveisOp = cemiterioOponente.filter { podeSerRevividoPorRenascimento(it, doCemiterioDoJogador = false) }
        val todos = elegiveisJog + elegiveisOp
        if (todos.isEmpty()) return null

        val melhor = todos.maxBy { it.atk }
        if (!cemiterioJogador.remove(melhor)) {
            cemiterioOponente.remove(melhor)
        }

        val revivido = MonstroEmCampoYugioh(
            cartaBase = melhor,
            atkAtual = melhor.atk,
            defAtual = melhor.def,
            emAtaque = emAtaque,
            oculto = false, // Invocação-Especial é SEMPRE face para cima!
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true,
            destruirNaEndPhase = melhor.ehDeusEgipcio
        )
        campo.add(revivido)
        recalcularEfeitosContinuos()
        return revivido
    }

    internal fun podeSerRevividoPorRenascimento(carta: CartaYugioh, doCemiterioDoJogador: Boolean): Boolean {
        if (carta.tipo != TipoCartaYugioh.MONSTRO) return false
        if (carta.codigoEfeito == "DRAGAO_RA") return false // "Cannot be Special Summoned"
        if (carta.codigoEfeito in setOf("PALADINO_NEGRO", "TROVAO_GIGANTE", "CYBER_END_DRAGON", "BUSTER_DESTRUIDOR_DRAGOES", "CAVALEIRO_MESTRE_DRAGOES")) return false // "Must be Fusion Summoned"
        if (carta.codigoEfeito in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA") || carta.ehToon || carta.ehRitual) {
            // Regra oficial: "Must first be Special Summoned..." — só pode reviver se já foi invocado corretamente antes
            val invocadosEsp = if (doCemiterioDoJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
            if (carta.id !in invocadosEsp) return false
        }
        if (carta.ehFusao) {
            val invocados = if (doCemiterioDoJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente
            if (carta.id !in invocados) return false
        }
        return true
    }

    /**
     * Espadas da Luz Reveladora (regra oficial):
     * - Ocupa 1 Zona de Magia/Armadilha por 3 turnos do oponente
     * - Vira face para cima TODOS os monstros ocultos do oponente
     */
    fun aplicarEspadasDaLuz(doJogador: Boolean, cartaEspadas: CartaYugioh = CatalogoYugiohLuna.buscarCartaPorId(25)): List<String> {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        if (zonas.size < MAX_ZONAS_MAGIA_ARMADILHA) {
            zonas.add(
                CartaBackrowEmCampoYugioh(
                    carta = cartaEspadas,
                    oculta = false,
                    turnoColocada = turnoNumero,
                    turnosRestantes = 3
                )
            )
        }
        val monstrosAlvo = if (doJogador) monstrosOponente else monstrosJogador
        val revelados = mutableListOf<String>()
        monstrosAlvo.forEach {
            if (it.oculto) {
                it.oculto = false
                revelados.add(it.cartaBase.nome)
            }
        }
        recalcularEfeitosContinuos()
        return revelados
    }

    /**
     * Fase Final (End Phase) oficial do duelista ativo:
     * 1. Expira modificadores temporários de ATK até o final do turno
     * 2. Destrói/envia ao cemitério monstros marcados (Limiter Removal e Deuses Egípcios invocados especialmente)
     * 3. Decrementa Espadas da Luz Reveladora do oponente (3 turnos do oponente)
     * 4. Avança Tabuleiro do Destino do oponente (F-I-N-A-L simétrico)
     * 5. Aplica Limite de Mão de 6 cartas (descarta o excedente ao cemitério)
     */
    fun encerrarTurnoAtual(): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        faseAtual = FaseTurnoYugioh.FASE_FINAL
        val eventos = mutableListOf<String>()

        // 1. Limpa bônus temporários de fim de turno de todos os monstros
        (monstrosJogador + monstrosOponente).forEach { it.bonusTemporarioAtkFimTurno = 0 }

        // 2. Monstros que devem deixar o campo na End Phase (Limiter Removal / Deuses Egípcios Invocados Especialmente)
        val campoAtivo = if (vezDoJogador) monstrosJogador else monstrosOponente
        val aDestruir = campoAtivo.filter { it.destruirNaEndPhase }.toList()
        if (aDestruir.isNotEmpty()) {
            aDestruir.forEach { destruirMonstro(it, doJogador = vezDoJogador) }
            eventos.add("Fase Final: ${aDestruir.joinToString(", ") { it.cartaBase.nome }} foi enviado ao cemitério.")
        }

        // 3. Decrementa Espadas da Luz Reveladora do oponente (conta os turnos do jogador que estava bloqueado)
        val zonasInimigas = if (vezDoJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemiterioInimigo = if (vezDoJogador) cemiterioOponente else cemiterioJogador
        val espadasParaRemover = mutableListOf<CartaBackrowEmCampoYugioh>()
        zonasInimigas.filter { !it.oculta && it.carta.codigoEfeito == "MAGIA_ESPADAS" }.forEach { esp ->
            esp.turnosRestantes--
            if (esp.turnosRestantes <= 0) {
                espadasParaRemover.add(esp)
            }
        }
        espadasParaRemover.forEach {
            zonasInimigas.remove(it)
            cemiterioInimigo.add(it.carta)
            eventos.add("Espadas da Luz Reveladora completaram 3 turnos e foram destruídas.")
        }

        // 4. Tabuleiro do Destino (Destiny Board) JÁ ATIVO face para cima do oponente puxa a próxima carta real de Mensagem Espiritual (I -> N -> A -> L) da mão ou do Deck!
        if (!temJinzoEmCampo()) {
            val donoTabuleiroEhJogador = !vezDoJogador
            val tabuleiroAtivo = zonasInimigas.firstOrNull {
                !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA"
            }
            if (tabuleiroAtivo != null) {
                val maoDono = if (donoTabuleiroEhJogador) maoJogador else maoOponente
                val deckDono = if (donoTabuleiroEhJogador) deckJogador else deckOponente
                val campoMonstrosDono = if (donoTabuleiroEhJogador) monstrosJogador else monstrosOponente
                val campoMagiaDono = if (donoTabuleiroEhJogador) magiaCampoJogador else magiaCampoOponente
                val nomeDono = if (donoTabuleiroEhJogador) nomeJogador else nomeOponente

                val idsJaEmCampo = (zonasInimigas.filter { !it.oculta && it.carta.ehMensagemEspiritual }.map { it.carta.id } +
                    campoMonstrosDono.filter { it.ehMensagemEspiritualMonstro }.map { it.cartaBase.id }).toSet()
                val ordemMensagens = listOf(70 to "I", 71 to "N", 72 to "A", 73 to "L")
                val proxima = ordemMensagens.firstOrNull { (idMsg, _) -> idMsg !in idsJaEmCampo }

                if (proxima != null) {
                    val (idProxima, letraProxima) = proxima
                    val cartaNaMao = maoDono.firstOrNull { it.id == idProxima }
                    val cartaNoDeck = if (cartaNaMao == null) deckDono.firstOrNull { it.id == idProxima } else null
                    val cartaReal = cartaNaMao ?: cartaNoDeck

                    if (cartaReal == null) {
                        eventos.add("Tabuleiro do Destino de $nomeDono não pôde colocar Mensagem Espiritual $letraProxima pois essa carta não está na mão nem no Deck.")
                    } else {
                        val santuarioAtivo = campoMagiaDono?.codigoEfeito == "MAGIA_SANTUARIO_NEGRO"
                        val temZonaBackrow = zonasInimigas.size < MAX_ZONAS_MAGIA_ARMADILHA
                        val temZonaMonstro = campoMonstrosDono.size < limiteZonasMonstro(donoTabuleiroEhJogador)

                        val colocarEmMonstro = (santuarioAtivo && temZonaMonstro) || (!temZonaBackrow && temZonaMonstro)
                        val colocarEmBackrow = !colocarEmMonstro && temZonaBackrow

                        if (!colocarEmMonstro && !colocarEmBackrow) {
                            eventos.add("Tabuleiro do Destino de $nomeDono não pôde colocar Mensagem Espiritual $letraProxima pois todas as zonas do campo estão ocupadas.")
                        } else {
                            if (cartaNaMao != null) {
                                maoDono.remove(cartaNaMao)
                                ajustarSelecaoMao(donoTabuleiroEhJogador)
                            } else if (cartaNoDeck != null) {
                                deckDono.remove(cartaNoDeck)
                                deckDono.shuffle(Random(System.nanoTime()))
                            }

                            val localTexto = if (colocarEmMonstro) {
                                campoMonstrosDono.add(
                                    MonstroEmCampoYugioh(
                                        cartaBase = cartaReal,
                                        atkAtual = 0,
                                        defAtual = 0,
                                        emAtaque = true,
                                        oculto = false,
                                        ehMensagemEspiritualMonstro = true
                                    )
                                )
                                if (santuarioAtivo) "na Zona de Monstros (via Santuário Negro)" else "na Zona de Monstros (regra Speed Duel)"
                            } else {
                                zonasInimigas.add(
                                    CartaBackrowEmCampoYugioh(
                                        carta = cartaReal,
                                        oculta = false,
                                        turnoColocada = turnoNumero
                                    )
                                )
                                "na Zona de Magia e Armadilha"
                            }

                            val totalLetras = contarLetrasDestinoEmCampo(doJogador = donoTabuleiroEhJogador)
                            tabuleiroAtivo.contadorProgresso = totalLetras
                            val letrasTexto = obterLetrasDestinoEmCampoTexto(doJogador = donoTabuleiroEhJogador)
                            val origemTexto = if (cartaNaMao != null) "da mão" else "do Deck"
                            eventos.add("Tabuleiro do Destino de $nomeDono colocou a carta real ${cartaReal.nome} ($origemTexto) $localTexto: $letrasTexto ($totalLetras de 5)!")

                            if (totalLetras >= 5) {
                                dueloEncerrado = true
                                vencedorDuelo = nomeDono
                                motivoFimDuelo = "Vitória pelo Tabuleiro do Destino! $nomeDono reuniu no campo Tabuleiro do Destino e as 4 cartas reais Mensagem Espiritual I, N, A e L (F-I-N-A-L)!"
                                return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
                            }
                        }
                    }
                }
            }
        }

        // 5. Efeito oficial de Necrofear das Trevas na Fase Final (se foi destruída na Zona de Monstros por carta do oponente neste turno)
        for (donoEhJog in listOf(true, false)) {
            val disparou = if (donoEhJog) necrofearDestruidaPeloOponenteJogador else necrofearDestruidaPeloOponenteOponente
            if (!disparou) continue
            if (donoEhJog) necrofearDestruidaPeloOponenteJogador = false else necrofearDestruidaPeloOponenteOponente = false

            val cemDono = if (donoEhJog) cemiterioJogador else cemiterioOponente
            val zonasDono = if (donoEhJog) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
            val campoDono = if (donoEhJog) monstrosJogador else monstrosOponente
            val campoRival = if (donoEhJog) monstrosOponente else monstrosJogador
            val nomeDono = if (donoEhJog) nomeJogador else nomeOponente

            val necroNoCem = cemDono.firstOrNull { it.codigoEfeito == "NECROFEAR" } ?: continue
            if (zonasDono.size >= MAX_ZONAS_MAGIA_ARMADILHA || campoDono.size >= MAX_ZONAS_MONSTRO) continue
            val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
            if (alvos.isEmpty()) continue

            val alvo = alvos.filter { it.cartaBase.codigoEfeito != "GEARFRIED" }.maxByOrNull { it.atkAtual } ?: alvos.first()
            if (alvo.cartaBase.codigoEfeito == "GEARFRIED") {
                eventos.add("Fase Final: Necrofear das Trevas de $nomeDono tentou se equipar a Gearfried, o Cavaleiro de Ferro, mas o efeito de Gearfried destruiu o Equipamento imediatamente!")
            } else {
                cemDono.remove(necroNoCem)
                campoRival.remove(alvo)
                if (alvo.donoOriginalEhJogador == null) {
                    alvo.donoOriginalEhJogador = !donoEhJog
                }
                alvo.jaAtacouNesteTurno = false
                alvo.bloqueadoAtacarNesteTurno = false
                campoDono.add(alvo)
                zonasDono.add(
                    CartaBackrowEmCampoYugioh(
                        carta = necroNoCem,
                        oculta = false,
                        turnoColocada = turnoNumero,
                        ehEquipamentoNecrofear = true,
                        monstroAlvoEquipado = alvo
                    )
                )
                eventos.add("Fase Final — Necrofear das Trevas de $nomeDono equipou-se a ${alvo.cartaBase.nome} e tomou o controle desse monstro!")
            }
        }

        // 6. Limite de mão oficial (máximo 6 cartas na End Phase)
        val maoAtiva = if (vezDoJogador) maoJogador else maoOponente
        val cemiterioAtivo = if (vezDoJogador) cemiterioJogador else cemiterioOponente
        if (maoAtiva.size > LIMITE_MAO_END_PHASE) {
            val descartadas = mutableListOf<String>()
            while (maoAtiva.size > LIMITE_MAO_END_PHASE) {
                val c = maoAtiva.removeAt(maoAtiva.lastIndex)
                cemiterioAtivo.add(c)
                descartadas.add(c.nome)
            }
            ajustarSelecaoMao(vezDoJogador)
            eventos.add("Limite oficial de 6 cartas na mão: descartadas ${descartadas.joinToString(", ")}.")
        }

        recalcularEfeitosContinuos()
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
    }

    /**
     * Inicia o próximo turno individual (Incrementa turno, alterna jogador, Fase de Compra e Fase de Espera).
     */
    fun iniciarProximoTurno(pagarManutencaoParede: Boolean? = null): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")

        turnoNumero++
        vezDoJogador = !vezDoJogador
        faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
        invocacoesNormaisUsadasNoTurno = 0
        limiteInvocacoesNormaisNoTurno = 1
        usouLavaGolemNoTurno = false
        sanganUsadoNesteTurnoJogador = false
        sanganUsadoNesteTurnoOponente = false

        val campoAtivo = if (vezDoJogador) monstrosJogador else monstrosOponente
        campoAtivo.forEach {
            it.jaAtacouNesteTurno = false
            it.mudouPosicaoNesteTurno = false
            it.usouEfeitoNesteTurno = false
            it.invocadoNesteTurno = false
            it.bloqueadoAtacarNesteTurno = false
        }

        val eventos = mutableListOf<String>()

        // 1. Fase de Compra (Draw Phase)
        val comprada = comprarCarta(paraJogador = vezDoJogador)
        if (dueloEncerrado) {
            return ResultadoAcaoYugioh(true, motivoFimDuelo ?: "Duelo encerrado.")
        }
        if (vezDoJogador && comprada != null) {
            eventos.add("Você comprou ${comprada.nome} (${comprada.resumoCurto()}).")
        } else if (!vezDoJogador && comprada != null) {
            eventos.add("$nomeOponente comprou 1 carta.")
        }

        // 2. Fase de Espera (Standby Phase): retorno de monstros banidos temporariamente (Diabound Kernel)
        fun retornarBanidosTemporarios(doJogador: Boolean) {
            val listaTemp = if (doJogador) monstrosBanidosTemporariosJogador else monstrosBanidosTemporariosOponente
            val campoDono = if (doJogador) monstrosJogador else monstrosOponente
            val cemDono = if (doJogador) cemiterioJogador else cemiterioOponente
            val nomeDono = if (doJogador) nomeJogador else nomeOponente
            val pendentes = listaTemp.toList()
            listaTemp.clear()
            for (m in pendentes) {
                m.usouEfeitoNesteTurno = false
                m.invocadoNesteTurno = false
                if (campoDono.size < MAX_ZONAS_MONSTRO) {
                    campoDono.add(m)
                    eventos.add("Fase de Espera: ${m.cartaBase.nome} retornou do banimento para o campo de $nomeDono (${m.atkAtual} ATK)!")
                } else {
                    cemDono.add(m.cartaBase)
                    eventos.add("Fase de Espera: não havia zona livre para ${m.cartaBase.nome} retornar, então foi enviado ao Cemitério.")
                }
            }
        }
        retornarBanidosTemporarios(doJogador = true)
        retornarBanidosTemporarios(doJogador = false)

        // 3. Fase de Espera (Standby Phase): Lava Golem (1000 de dano)
        val golemsAtivos = campoAtivo.count { !it.oculto && it.cartaBase.codigoEfeito == "LAVA_GOLEM" }
        if (golemsAtivos > 0) {
            val danoGolem = golemsAtivos * 1000
            aplicarDanoLp(paraJogador = vezDoJogador, dano = danoGolem)
            val alvoTxt = if (vezDoJogador) "Você sofreu" else "$nomeOponente sofreu"
            val lpRest = if (vezDoJogador) lpJogador else lpOponente
            eventos.add("Fase de Espera — Lava Golem: $alvoTxt $danoGolem de dano (LP: $lpRest)!")
        }

        // 4. Fase de Espera: manutenção da Parede de Espelhos (2000 LP) — não se destrói sob Jinzo!
        val zonasAtivas = if (vezDoJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemiterioAtivo = if (vezDoJogador) cemiterioJogador else cemiterioOponente
        val pagarParede = pagarManutencaoParede ?: (if (vezDoJogador) manterParedeDeEspelhosJogador else false)
        val paredesAtivas = zonasAtivas.filter { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }.toList()
        if (!temJinzoEmCampo()) {
            for (parede in paredesAtivas) {
                val lpAtivo = if (vezDoJogador) lpJogador else lpOponente
                if (pagarParede && lpAtivo > 2000) {
                    aplicarDanoLp(paraJogador = vezDoJogador, dano = 2000)
                    eventos.add("Fase de Espera: pagos 2000 LP para manter Parede de Espelhos.")
                } else {
                    zonasAtivas.remove(parede)
                    cemiterioAtivo.add(parede.carta)
                    eventos.add("Fase de Espera: Parede de Espelhos foi destruída por não pagar o custo de 2000 LP.")
                }
            }
        }

        // 5. Fase de Espera do oponente: ativa face para cima um Tabuleiro do Destino baixado em turno anterior (letra F)
        // Assim o jogador ativo vê a Armadilha Contínua durante toda a sua Fase Principal e pode removê-la antes da End Phase!
        if (!temJinzoEmCampo()) {
            val defensorEhJog = !vezDoJogador
            val zonasDef = if (defensorEhJog) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
            val jaTemAtivo = zonasDef.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }
            if (!jaTemAtivo) {
                val tabOcultoIdx = zonasDef.indexOfFirst {
                    it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" && it.turnoColocada < turnoNumero
                }
                if (tabOcultoIdx >= 0) {
                    val resAtiv = ativarArmadilhaContinua(paraJogador = defensorEhJog, indiceZona = tabOcultoIdx)
                    if (resAtiv.sucesso) {
                        eventos.add(resAtiv.mensagem)
                    }
                }
            }
        }

        recalcularEfeitosContinuos()
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
    }

    internal fun ajustarSelecaoMao(paraJogador: Boolean) {
        if (!paraJogador) return
        indiceCartaMaoSelecionada = if (maoJogador.isEmpty()) 0 else indiceCartaMaoSelecionada.coerceIn(0, maoJogador.lastIndex)
    }
}
