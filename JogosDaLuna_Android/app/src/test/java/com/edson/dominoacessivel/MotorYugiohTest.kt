package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Suíte TDD para o motor de regras do Yu-Gi-Oh! (MotorYugioh.kt).
 * Cobre os erros graves identificados na auditoria:
 * 1. Remoção/destruição de 1 monstro não pode apagar os outros monstros em campo.
 * 2. Buraco Negro e Raigeki devem enviar todos os monstros destruídos ao cemitério.
 * 3. Armadilhas condicionais (Buraco Armadilha >= 1000 ATK, Vírus >= 1500 ATK) não devem
 *    ser destruídas nem consumidas quando a condição de ativação não é atendida.
 * 4. Jinzo apenas anula armadilhas quando está face para cima (não oculto).
 * 5. Campo com até 3 monstros deve permitir selecionar/atacar com o 2º e 3º monstros
 *    mesmo que o 1º esteja em defesa ou já tenha atacado.
 * 6. Códigos de efeito dos Deuses Egípcios (Slifer, Obelisco, Rá) e da Feiticeira Negra
 *    devem corresponder exatamente ao catálogo e funcionar corretamente.
 * 7. Fusão só deve ficar disponível quando o jogador possui Polimerização na mão.
 * 8. Kuriboh na mão ou campo / Lava Golem / Espadas revelando todos os monstros ocultos.
 */
class MotorYugiohTest {

    private fun criarPartidaControlada(
        cartasJogador: List<CartaYugioh> = List(15) { CatalogoYugiohLuna.buscarCartaPorId(11) },
        cartasOponente: List<CartaYugioh> = List(15) { CatalogoYugiohLuna.buscarCartaPorId(15) }
    ): PartidaYugiohLuna {
        return PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck Teste",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = cartasJogador,
            cartasIniciaisOponente = cartasOponente
        )
    }

    @Test
    fun destruirUmMonstroNaoDeveApagarOsDemaisMonstrosDoCampo() {
        val p = criarPartidaControlada()
        val m1 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600, emAtaque = true)
        val m2 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        val m3 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false)
        p.monstrosJogador.addAll(listOf(m1, m2, m3))

        p.destruirMonstro(m1, doJogador = true)

        assertEquals(2, p.monstrosJogador.size)
        assertTrue(p.monstrosJogador.contains(m2))
        assertTrue(p.monstrosJogador.contains(m3))
        assertTrue(p.cemiterioJogador.contains(m1.cartaBase))
    }

    @Test
    fun segundoMonstroEmAtaqueDevePoderAtacarQuandoPrimeiroEstaEmDefesa() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        val defesa = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false)
        val atacante = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        p.monstrosJogador.addAll(listOf(defesa, atacante))

        val escolhido = p.obterProximoMonstroAtacanteJogador()

        assertNotNull(escolhido)
        assertEquals("Dragão Branco de Olhos Azuis", escolhido?.cartaBase?.nome)
    }

    @Test
    fun buracoArmadilhaNaoDeveSerConsumidoQuandoAtacanteTemMenosDe1000Atk() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        val kuriboh = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(5), 300, 200, emAtaque = true)
        p.monstrosJogador.add(kuriboh)
        val buraco = CatalogoYugiohLuna.buscarCartaPorId(30) // ARM_BURACO
        p.armadilhaOponente = buraco

        val res = p.resolverAtaqueJogador(kuriboh)

        assertNotNull("Buraco Armadilha deve continuar armado quando atacante tem < 1000 ATK", p.armadilhaOponente)
        assertFalse("Buraco Armadilha não deve ir para o cemitério sem ativar", p.cemiterioOponente.contains(buraco))
        assertEquals(3700, p.lpOponente)
        assertTrue(res.sucesso)
    }

    @Test
    fun virusEsmagadorNaoDeveSerConsumidoQuandoAtacanteTemMenosDe1500Atk() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        val harpia = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(17), 1300, 1400, emAtaque = true)
        p.monstrosJogador.add(harpia)
        val virus = CatalogoYugiohLuna.buscarCartaPorId(46) // ARM_VIRUS_KAIBA
        p.armadilhaOponente = virus

        val res = p.resolverAtaqueJogador(harpia)

        assertNotNull("Vírus Esmagador deve continuar armado quando atacante tem < 1500 ATK", p.armadilhaOponente)
        assertEquals(2700, p.lpOponente)
        assertTrue(res.sucesso)
    }

    @Test
    fun forcaEspelhoDeveDestruirApenasOMonstroAtacanteOuMonstrosEmAtaqueSemApagarDefensores() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        val defensor = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false)
        val atacante = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200, emAtaque = true)
        p.monstrosJogador.addAll(listOf(defensor, atacante))
        p.armadilhaOponente = CatalogoYugiohLuna.buscarCartaPorId(28) // ARM_FORCA_ESPELHO

        p.resolverAtaqueJogador(atacante)

        assertNull(p.armadilhaOponente)
        assertEquals(1, p.monstrosJogador.size)
        assertEquals("Elfo Místico", p.monstrosJogador.first().cartaBase.nome)
        assertTrue(p.cemiterioJogador.contains(atacante.cartaBase))
    }

    @Test
    fun jinzoOcultoEmDefesaNaoDeveAnularArmadilhas() {
        val p = criarPartidaControlada()
        val jinzoOculto = MonstroEmCampoYugioh(
            cartaBase = CatalogoYugiohLuna.buscarCartaPorId(12),
            atkAtual = 2400,
            defAtual = 1500,
            emAtaque = false,
            oculto = true
        )
        p.monstrosJogador.add(jinzoOculto)

        assertFalse("Jinzo virado para baixo não deve ativar efeito contínuo", p.temJinzoEmCampo())

        jinzoOculto.oculto = false
        assertTrue("Jinzo face para cima deve anular armadilhas", p.temJinzoEmCampo())
    }

    @Test
    fun deusesEgipciosEFeiticeiraNegraDevemTerCodigosDeEfeitoUnicosEFuncionarNaInvocacao() {
        val p = criarPartidaControlada()
        // Coloca Mago Negro no cemitério para ativar o bônus real da Feiticeira Negra
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(1))

        val feiticeira = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(2), 2000, 1700, emAtaque = true)
        val textoFeiticeira = p.aplicarEfeitoInvocacao(feiticeira, doJogador = true)
        assertEquals(2300, feiticeira.atkAtual)
        assertTrue(textoFeiticeira.isNotBlank())

        val sliferCarta = CatalogoYugiohLuna.buscarCartaPorId(58)
        val obeliscoCarta = CatalogoYugiohLuna.buscarCartaPorId(59)
        val raCarta = CatalogoYugiohLuna.buscarCartaPorId(42)

        assertEquals("DEUS_SLIFER", sliferCarta.codigoEfeito)
        assertEquals("DEUS_OBELISCO", obeliscoCarta.codigoEfeito)
        assertEquals("DRAGAO_RA", raCarta.codigoEfeito)

        val ra = MonstroEmCampoYugioh(raCarta, raCarta.atk, raCarta.def, emAtaque = true)
        p.aplicarEfeitoInvocacao(ra, doJogador = true)
        assertEquals(5000, p.lpJogador)
    }

    @Test
    fun fusaoSoDeveEstarDisponivelQuandoJogadorTemPolimerizacaoNaMao() {
        val p = criarPartidaControlada()
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13))

        assertTrue(
            "Sem Polimerização na mão não deve liberar fusão gratuita",
            p.obterFusoesPossiveisJogador().isEmpty()
        )

        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(65)) // Polimerização
        assertEquals(1, p.obterFusoesPossiveisJogador().size)
        assertEquals(44, p.obterFusoesPossiveisJogador().first().idMonstroFusao)
    }

    @Test
    fun buracoNegroERenascimentoDevemRespeitarMultiplosMonstrosNoCampo() {
        val p = criarPartidaControlada()
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600))
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500))
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(16), 1800, 1000))

        p.aplicarBuracoNegro()

        assertTrue(p.monstrosJogador.isEmpty())
        assertTrue(p.monstrosOponente.isEmpty())
        assertEquals(2, p.cemiterioJogador.size)
        assertEquals(2, p.cemiterioOponente.size)

        // Reviver o mais forte (Dragão Branco 3000 ATK) mantendo outros monstros já em campo
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false))
        val revivido = p.aplicarRenascimentoDoMonstro(paraJogador = true)

        assertNotNull(revivido)
        assertEquals("Dragão Branco de Olhos Azuis", revivido?.cartaBase?.nome)
        assertEquals("Renascimento não pode apagar monstros já presentes no campo", 2, p.monstrosJogador.size)
    }

    @Test
    fun batalhaContraMonstroMaisForteDeveDestruirApenasOMonstroDerrotado() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        val fraco = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600, emAtaque = true)
        val forte = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        p.monstrosJogador.addAll(listOf(fraco, forte))

        val op1 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(1), 2500, 2100, emAtaque = true)
        val op2 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false)
        p.monstrosOponente.addAll(listOf(op1, op2))

        p.resolverAtaqueJogador(fraco)

        assertEquals(1, p.monstrosJogador.size)
        assertEquals("Dragão Branco de Olhos Azuis", p.monstrosJogador.first().cartaBase.nome)
        assertEquals(3300, p.lpJogador)
        assertEquals(2, p.monstrosOponente.size)
    }
}
