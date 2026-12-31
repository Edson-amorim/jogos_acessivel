package com.edson.dominoacessivel

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Banco de Dados SQLite nativo para persistência de vitórias de todos os jogos
 * e memória tática de aprendizado da Luna no Yu-Gi-Oh e outros duelos.
 */
class BancoDadosJogosLuna(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    NOME_BANCO,
    null,
    VERSAO_BANCO
) {

    companion object {
        private const val NOME_BANCO = "jogos_da_luna.db"
        private const val VERSAO_BANCO = 3

        @Volatile
        private var instancia: BancoDadosJogosLuna? = null

        fun obterInstancia(context: Context): BancoDadosJogosLuna {
            return instancia ?: synchronized(this) {
                instancia ?: BancoDadosJogosLuna(context).also { instancia = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS vitorias (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                jogo TEXT NOT NULL,
                nome_jogador TEXT NOT NULL,
                modo_jogo TEXT NOT NULL,
                tipo_vitoria TEXT NOT NULL,
                oponente TEXT NOT NULL,
                data_hora INTEGER NOT NULL
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS aprendizado_luna_yugioh (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tipo_acao TEXT NOT NULL,
                id_carta INTEGER NOT NULL,
                nome_carta TEXT NOT NULL,
                turno_usado INTEGER NOT NULL,
                data_hora INTEGER NOT NULL
            );
            """.trimIndent()
        )
        criarTabelasCarreiraYugioh(db)
        criarTabelaBaralhoProprioYugioh(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            criarTabelasCarreiraYugioh(db)
        }
        if (oldVersion < 3) {
            criarTabelaBaralhoProprioYugioh(db)
        }
    }

    private fun criarTabelaBaralhoProprioYugioh(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS baralho_proprio_yugioh (
                nome_jogador TEXT NOT NULL,
                secao TEXT NOT NULL,
                ordem INTEGER NOT NULL,
                id_carta INTEGER NOT NULL,
                PRIMARY KEY (nome_jogador, secao, ordem)
            );
            """.trimIndent()
        )
    }

    private fun criarTabelasCarreiraYugioh(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS carreira_yugioh_perfil (
                nome_jogador TEXT PRIMARY KEY,
                moedas INTEGER NOT NULL,
                torneios_carreira_vencidos INTEGER NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS carreira_yugioh_colecao (
                nome_jogador TEXT NOT NULL,
                id_carta INTEGER NOT NULL,
                quantidade INTEGER NOT NULL,
                PRIMARY KEY (nome_jogador, id_carta)
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS carreira_yugioh_deck (
                nome_jogador TEXT NOT NULL,
                ordem INTEGER NOT NULL,
                id_carta INTEGER NOT NULL,
                PRIMARY KEY (nome_jogador, ordem)
            );
            """.trimIndent()
        )
    }

    // ========================================================================
    // PERSISTÊNCIA DE VITÓRIAS
    // ========================================================================

    fun salvarVitoria(
        jogo: String,
        nomeJogador: String,
        modoJogo: String,
        tipoVitoria: String,
        oponente: String
    ): Long {
        return try {
            val db = writableDatabase
            val valores = ContentValues().apply {
                put("jogo", jogo)
                put("nome_jogador", nomeJogador)
                put("modo_jogo", modoJogo)
                put("tipo_vitoria", tipoVitoria)
                put("oponente", oponente)
                put("data_hora", System.currentTimeMillis())
            }
            db.insert("vitorias", null, valores)
        } catch (_: Exception) {
            -1L
        }
    }

    fun obterTotalVitorias(jogo: String, nomeJogador: String): Int {
        return try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT COUNT(*) FROM vitorias WHERE jogo = ? AND nome_jogador = ?",
                arrayOf(jogo, nomeJogador)
            )
            cursor.use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
        } catch (_: Exception) {
            0
        }
    }

    fun obterTotalTorneiosYugioh(nomeJogador: String): Int {
        return try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT COUNT(*) FROM vitorias WHERE jogo = 'YUGIOH' AND tipo_vitoria LIKE '%TORNEIO%' AND nome_jogador = ?",
                arrayOf(nomeJogador)
            )
            cursor.use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
        } catch (_: Exception) {
            0
        }
    }

    // ========================================================================
    // APRENDIZADO TÁTICO DA LUNA (IA IMITA E CRIA TÉCNICAS)
    // ========================================================================

    fun registrarJogadaJogador(
        tipoAcao: String,
        idCarta: Int,
        nomeCarta: String,
        turnoUsado: Int
    ) {
        try {
            val db = writableDatabase
            val valores = ContentValues().apply {
                put("tipo_acao", tipoAcao)
                put("id_carta", idCarta)
                put("nome_carta", nomeCarta)
                put("turno_usado", turnoUsado)
                put("data_hora", System.currentTimeMillis())
            }
            db.insert("aprendizado_luna_yugioh", null, valores)
        } catch (_: Exception) {
        }
    }

    /**
     * Retorna os IDs das cartas mais usadas pelo adversário contra a Luna,
     * para que a Luna possa copiar as táticas do jogador no deck dela.
     */
    fun obterCartasFavoritasJogador(limite: Int = 6): List<Int> {
        val lista = mutableListOf<Int>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                """
                SELECT id_carta, COUNT(*) as qtd 
                FROM aprendizado_luna_yugioh 
                GROUP BY id_carta 
                ORDER BY qtd DESC 
                LIMIT ?
                """.trimIndent(),
                arrayOf(limite.toString())
            )
            cursor.use {
                while (it.moveToNext()) {
                    lista.add(it.getInt(0))
                }
            }
        } catch (_: Exception) {
        }
        return lista
    }

    /**
     * Identifica se o jogador costuma acelerar o deck com compra rápida (ex: Pote da Ganância).
     */
    fun jogadorUsaAceleracaoCompra(): Boolean {
        return try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT COUNT(*) FROM aprendizado_luna_yugioh WHERE id_carta = 24", // Pote da Ganância
                null
            )
            cursor.use {
                if (it.moveToFirst()) it.getInt(0) >= 2 else false
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Identifica se o jogador usa estratégias de invocação pesada por tributo.
     */
    fun jogadorUsaMonstrosTributo(): Boolean {
        return try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT COUNT(*) FROM aprendizado_luna_yugioh WHERE tipo_acao = 'INVOCACAO_TRIBUTO'",
                null
            )
            cursor.use {
                if (it.moveToFirst()) it.getInt(0) >= 2 else false
            }
        } catch (_: Exception) {
            false
        }
    }

    // ========================================================================
    // PERSISTÊNCIA DO TORNEIO CARREIRA E LOJA DE CARTAS (YU-GI-OH!)
    // ========================================================================

    fun carregarCarreiraYugioh(nomeJogador: String): EstadoCarreiraYugioh {
        return try {
            val db = readableDatabase
            var moedas = -1
            var titulos = 0
            db.rawQuery(
                "SELECT moedas, torneios_carreira_vencidos FROM carreira_yugioh_perfil WHERE nome_jogador = ?",
                arrayOf(nomeJogador)
            ).use { c ->
                if (c.moveToFirst()) {
                    moedas = c.getInt(0)
                    titulos = c.getInt(1)
                }
            }
            if (moedas < 0) {
                val nova = EstadoCarreiraYugioh.criarInicial(nomeJogador)
                salvarCarreiraYugioh(nova)
                return nova
            }

            val colecao = mutableMapOf<Int, Int>()
            db.rawQuery(
                "SELECT id_carta, quantidade FROM carreira_yugioh_colecao WHERE nome_jogador = ?",
                arrayOf(nomeJogador)
            ).use { c ->
                while (c.moveToNext()) {
                    val id = c.getInt(0)
                    val qtd = c.getInt(1)
                    if (qtd > 0) colecao[id] = qtd
                }
            }

            val deck = mutableListOf<Int>()
            db.rawQuery(
                "SELECT id_carta FROM carreira_yugioh_deck WHERE nome_jogador = ? ORDER BY ordem ASC",
                arrayOf(nomeJogador)
            ).use { c ->
                while (c.moveToNext()) {
                    deck.add(c.getInt(0))
                }
            }

            if (colecao.isEmpty() || deck.size < PartidaYugiohLuna.MIN_CARTAS_DECK) {
                val nova = EstadoCarreiraYugioh.criarInicial(nomeJogador)
                nova.moedas = moedas
                nova.torneiosCarreiraVencidos = titulos
                salvarCarreiraYugioh(nova)
                return nova
            }

            EstadoCarreiraYugioh(
                nomeJogador = nomeJogador,
                moedas = moedas,
                torneiosCarreiraVencidos = titulos,
                colecao = colecao,
                deckCarreiraIds = deck
            )
        } catch (_: Exception) {
            EstadoCarreiraYugioh.criarInicial(nomeJogador)
        }
    }

    fun salvarCarreiraYugioh(carreira: EstadoCarreiraYugioh) {
        try {
            val db = writableDatabase
            db.beginTransaction()
            try {
                val perfilVals = ContentValues().apply {
                    put("nome_jogador", carreira.nomeJogador)
                    put("moedas", carreira.moedas)
                    put("torneios_carreira_vencidos", carreira.torneiosCarreiraVencidos)
                }
                db.insertWithOnConflict(
                    "carreira_yugioh_perfil",
                    null,
                    perfilVals,
                    SQLiteDatabase.CONFLICT_REPLACE
                )

                db.delete("carreira_yugioh_colecao", "nome_jogador = ?", arrayOf(carreira.nomeJogador))
                for ((idCarta, qtd) in carreira.colecao) {
                    if (qtd > 0) {
                        val cv = ContentValues().apply {
                            put("nome_jogador", carreira.nomeJogador)
                            put("id_carta", idCarta)
                            put("quantidade", qtd)
                        }
                        db.insert("carreira_yugioh_colecao", null, cv)
                    }
                }

                db.delete("carreira_yugioh_deck", "nome_jogador = ?", arrayOf(carreira.nomeJogador))
                carreira.deckCarreiraIds.forEachIndexed { idx, idCarta ->
                    val cv = ContentValues().apply {
                        put("nome_jogador", carreira.nomeJogador)
                        put("ordem", idx)
                        put("id_carta", idCarta)
                    }
                    db.insert("carreira_yugioh_deck", null, cv)
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } catch (_: Exception) {
        }
    }

    // ========================================================================
    // PERSISTÊNCIA DO BARALHO PRÓPRIO MONTADO PELO JOGADOR (YU-GI-OH!)
    // ========================================================================

    fun carregarBaralhoProprioYugioh(nomeJogador: String): Pair<List<Int>, List<Int>>? {
        return try {
            val db = readableDatabase
            val principal = mutableListOf<Int>()
            val adicional = mutableListOf<Int>()
            db.rawQuery(
                "SELECT secao, id_carta FROM baralho_proprio_yugioh WHERE nome_jogador = ? ORDER BY ordem ASC",
                arrayOf(nomeJogador)
            ).use { c ->
                while (c.moveToNext()) {
                    val secao = c.getString(0)
                    val id = c.getInt(1)
                    if (secao == "EXTRA") adicional.add(id) else principal.add(id)
                }
            }
            if (principal.isEmpty() && adicional.isEmpty()) null else (principal to adicional)
        } catch (_: Exception) {
            null
        }
    }

    fun salvarBaralhoProprioYugioh(nomeJogador: String, idsPrincipal: List<Int>, idsExtra: List<Int>) {
        try {
            val db = writableDatabase
            db.beginTransaction()
            try {
                db.delete("baralho_proprio_yugioh", "nome_jogador = ?", arrayOf(nomeJogador))
                idsPrincipal.forEachIndexed { idx, idCarta ->
                    val cv = ContentValues().apply {
                        put("nome_jogador", nomeJogador)
                        put("secao", "MAIN")
                        put("ordem", idx)
                        put("id_carta", idCarta)
                    }
                    db.insert("baralho_proprio_yugioh", null, cv)
                }
                idsExtra.forEachIndexed { idx, idCarta ->
                    val cv = ContentValues().apply {
                        put("nome_jogador", nomeJogador)
                        put("secao", "EXTRA")
                        put("ordem", idx)
                        put("id_carta", idCarta)
                    }
                    db.insert("baralho_proprio_yugioh", null, cv)
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } catch (_: Exception) {
        }
    }
}
