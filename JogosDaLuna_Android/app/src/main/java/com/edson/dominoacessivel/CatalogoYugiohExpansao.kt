package com.edson.dominoacessivel

/**
 * Expansão aditiva de 120 cartas oficiais de Yu-Gi-Oh! (IDs 241 a 360),
 * pesquisadas nas listas oficiais Konami/TCG/OCG de todas as eras.
 * Somada integralmente a CatalogoYugiohLuna.todasAsCartas sem remover nenhuma carta anterior.
 */
object CatalogoYugiohExpansao {

    val cartas241a360: List<CartaYugioh> = listOf(
        // === 1. BESTAS SAGRADAS (GX) E DEUSES NÓRDICOS / AESIR (5D's) — IDs 241 a 247 ===
        CartaYugioh(241, "Uria, Senhor das Chamas Cortantes", TipoCartaYugioh.MONSTRO, 10, 0, 0, "URIA_SAGRADA", "Besta Sagrada de Nível 10: ganha +1000 ATK por cada Armadilha no seu Cemitério! Destrói 1 Magia/Armadilha ao entrar.", TipoMonstroYugioh.PIRO),
        CartaYugioh(242, "Hamon, Senhor do Trovão Impressionante", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "HAMON_SAGRADA", "Besta Sagrada de Nível 10 (4000 ATK / 4000 DEF): ao destruir um monstro do oponente em batalha, causa 1000 de dano direto extra!", TipoMonstroYugioh.TROVAO),
        CartaYugioh(243, "Raviel, Senhor dos Fantasmas", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "RAVIEL_SAGRADA", "Besta Sagrada de Nível 10 (4000 ATK / 4000 DEF) do tipo Demônio!", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(244, "Armityle, o Fantasma do Caos (Fusão)", TipoCartaYugioh.MONSTRO, 12, 0, 0, "ARMITYLE_CAOS", "Monstro de Fusão (Deck Adicional): Uria + Hamon + Raviel. Ganha +10000 ATK durante o seu turno e não é destruído em batalha!", TipoMonstroYugioh.DEMONIO, ehFusao = true, ehTrevas = true),
        CartaYugioh(245, "Odin, Pai dos Aesir (Sincro)", TipoCartaYugioh.MONSTRO, 10, 4000, 3500, "SINCRO_ODIN", "Monstro Sincro Nível 10 (Deck Adicional): 1 Regulador + não-Reguladores soma 10. Deus Nórdico de 4000 ATK / 3500 DEF!", TipoMonstroYugioh.FADA, ehSincro = true),
        CartaYugioh(246, "Thor, Senhor dos Aesir (Sincro)", TipoCartaYugioh.MONSTRO, 10, 3500, 2800, "SINCRO_THOR", "Monstro Sincro Nível 10 (Deck Adicional): 1 Regulador + não-Reguladores soma 10. Deus Nórdico de 3500 ATK / 2800 DEF!", TipoMonstroYugioh.BESTA_GUERREIRA, ehSincro = true),
        CartaYugioh(247, "Loki, Senhor dos Aesir (Sincro)", TipoCartaYugioh.MONSTRO, 10, 3300, 3000, "SINCRO_LOKI", "Monstro Sincro Nível 10 (Deck Adicional): 1 Regulador + não-Reguladores soma 10. Deus Nórdico de 3300 ATK / 3000 DEF!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehSincro = true),

        // === 2. SINCROS LENDÁRIOS E REGULADORES FAMOSOS — IDs 248 a 265 ===
        CartaYugioh(248, "Baronne de Fleur (Sincro)", TipoCartaYugioh.MONSTRO, 10, 3000, 2400, "SINCRO_BARONNE", "Monstro Sincro Nível 10 (Deck Adicional): 3000 ATK / 2400 DEF. Ao ser Invocado-Sincro, destrói 1 carta do oponente!", TipoMonstroYugioh.GUERREIRO, ehSincro = true),
        CartaYugioh(249, "Trishula, Dragão da Barreira de Gelo (Sincro)", TipoCartaYugioh.MONSTRO, 9, 2700, 2000, "SINCRO_TRISHULA", "Monstro Sincro Nível 9 (Deck Adicional): ao ser Invocado-Sincro, bane 1 carta do campo do oponente!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(250, "Brionac, Dragão da Barreira de Gelo (Sincro)", TipoCartaYugioh.MONSTRO, 6, 2300, 1400, "SINCRO_BRIONAC", "Monstro Sincro Nível 6 (Deck Adicional): 2300 ATK / 1400 DEF!", TipoMonstroYugioh.SERPENTE_MARINHA, ehSincro = true),
        CartaYugioh(251, "Dragão Fada Antigo (Ancient Fairy Dragon - Sincro)", TipoCartaYugioh.MONSTRO, 7, 2100, 3000, "SINCRO_ANCIENT_FAIRY", "Monstro Sincro Nível 7 (Deck Adicional): ao entrar, recupera 1000 LP!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(252, "Dragão de Quasar Cadente (Shooting Quasar - Sincro)", TipoCartaYugioh.MONSTRO, 12, 4000, 4000, "SINCRO_QUASAR", "Monstro Sincro Nível 12 (Deck Adicional) lendário de Yusei Fudo: 4000 ATK / 4000 DEF!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(253, "Dragão Nova Vermelha (Red Nova Dragon - Sincro)", TipoCartaYugioh.MONSTRO, 12, 3500, 3000, "SINCRO_RED_NOVA", "Monstro Sincro Nível 12 (Deck Adicional): ganha +500 ATK por cada Regulador no seu Cemitério!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehSincro = true),
        CartaYugioh(254, "Dragão de Sucata (Scrap Dragon - Sincro)", TipoCartaYugioh.MONSTRO, 8, 2800, 2000, "SINCRO_SCRAP", "Monstro Sincro Nível 8 (Deck Adicional): 2800 ATK / 2000 DEF!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(255, "Dragão Selvagem Borrel (Borreload Savage - Sincro)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "SINCRO_SAVAGE", "Monstro Sincro Nível 8 (Deck Adicional): 3000 ATK / 2500 DEF!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehSincro = true),
        CartaYugioh(256, "Dragão do Fim das Trevas (Dark End Dragon - Sincro)", TipoCartaYugioh.MONSTRO, 8, 2600, 2100, "SINCRO_DARK_END", "Monstro Sincro Nível 8 (Deck Adicional): 2600 ATK / 2100 DEF!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehSincro = true),
        CartaYugioh(257, "Dragão da Luz do Fim (Light End Dragon - Sincro)", TipoCartaYugioh.MONSTRO, 8, 2600, 2100, "SINCRO_LIGHT_END", "Monstro Sincro Nível 8 (Deck Adicional): 2600 ATK / 2100 DEF!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(258, "Dragão Negro de Olhos Vermelhos Dragoon (Fusão)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "RED_EYES_DRAGOON", "Monstro de Fusão (Deck Adicional): Mago Negro + Dragão Negro de Olhos Vermelhos (ou 1 Dragão). Não pode ser escolhido como alvo de efeitos!", TipoMonstroYugioh.MAGO, ehFusao = true, ehTrevas = true),
        CartaYugioh(259, "Fórmula Sincron (Formula Synchron - Sincro Regulador)", TipoCartaYugioh.MONSTRO, 2, 200, 1500, "SINCRO_FORMULA", "Monstro Sincro Regulador Nível 2 (Deck Adicional): ao entrar, compra 1 carta!", TipoMonstroYugioh.MAQUINA, ehSincro = true, ehRegulador = true),
        CartaYugioh(260, "Sincron Rápido (Quickdraw Synchron)", TipoCartaYugioh.MONSTRO, 5, 700, 1400, "REGULADOR_RAPIDO", "Monstro Regulador (Tuner) Nível 5 usado para Sincros poderosos!", TipoMonstroYugioh.MAQUINA, ehRegulador = true),
        CartaYugioh(261, "Sincron Jato (Jet Synchron)", TipoCartaYugioh.MONSTRO, 1, 500, 0, "REGULADOR_JATO", "Monstro Regulador (Tuner) Nível 1 versátil para Sincro e Link!", TipoMonstroYugioh.MAQUINA, ehRegulador = true),
        CartaYugioh(262, "Donzela com Olhos de Azul (Maiden with Eyes of Blue)", TipoCartaYugioh.MONSTRO, 1, 0, 0, "DONZELA_OLHOS_AZUIS", "Monstro Regulador (Tuner) Nível 1 dos Olhos Azuis!", TipoMonstroYugioh.MAGO, ehRegulador = true),
        CartaYugioh(263, "A Pedra Branca da Lenda", TipoCartaYugioh.MONSTRO, 1, 300, 250, "PEDRA_BRANCA_LENDA", "Monstro Regulador (Tuner) Nível 1: quando enviada do campo ao Cemitério, busca 1 Dragão Branco de Olhos Azuis do Deck!", TipoMonstroYugioh.DRAGAO, ehRegulador = true),
        CartaYugioh(264, "A Pedra Branca dos Antigos", TipoCartaYugioh.MONSTRO, 1, 600, 500, "PEDRA_BRANCA_ANTIGOS", "Monstro Regulador (Tuner) Nível 1: suporte clássico do Dragão Branco!", TipoMonstroYugioh.DRAGAO, ehRegulador = true),
        CartaYugioh(265, "Uni-Zumbi (Uni-Zombie)", TipoCartaYugioh.MONSTRO, 3, 1300, 0, "UNI_ZUMBI", "Monstro Zumbi Regulador (Tuner) Nível 3!", TipoMonstroYugioh.ZUMBI, ehTrevas = true, ehRegulador = true),

        // === 3. OLHOS AZUIS, MAGO NEGRO E FUSÕES CLÁSSICAS — IDs 266 a 279 ===
        CartaYugioh(266, "Os Magos Negros (The Dark Magicians - Fusão)", TipoCartaYugioh.MONSTRO, 8, 2800, 2300, "OS_MAGOS_NEGROS", "Monstro de Fusão (Deck Adicional): Mago Negro + Feiticeira Negra (ou 1 Mago). Ao entrar em campo, compra 1 carta!", TipoMonstroYugioh.MAGO, ehFusao = true, ehTrevas = true),
        CartaYugioh(267, "Mago Negro, o Cavaleiro Dragão (Fusão)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "MAGO_CAVALEIRO_DRAGAO", "Monstro de Fusão (Deck Adicional): Mago Negro + 1 monstro Dragão! 3000 ATK / 2500 DEF.", TipoMonstroYugioh.DRAGAO, ehFusao = true, ehTrevas = true),
        CartaYugioh(268, "Amuleto do Dragão (Amulet Dragon - Fusão)", TipoCartaYugioh.MONSTRO, 8, 2900, 2500, "AMULETO_DRAGAO", "Monstro de Fusão (Deck Adicional): Mago Negro + 1 Dragão. Ganha +100 ATK por cada Magia nos Cemitérios!", TipoMonstroYugioh.DRAGAO, ehFusao = true, ehTrevas = true),
        CartaYugioh(269, "Aprendiz de Mago Ilusório", TipoCartaYugioh.MONSTRO, 6, 2000, 1700, "APRENDIZ_ILUSORIO", "Ao ser Invocado Normalmente: busca 1 Mago Negro do Deck à mão!", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(270, "Bastão do Mago (Magician's Rod)", TipoCartaYugioh.MONSTRO, 3, 1600, 100, "BASTAO_MAGO", "Ao ser Invocado Normalmente: busca 1 Magia de Mago Negro (Mil Facas, Círculo Mágico Negro ou Ataque de Magia Negra) do Deck!", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(271, "Dragão de Jato de Olhos Azuis (Blue-Eyes Jet Dragon)", TipoCartaYugioh.MONSTRO, 8, 3000, 0, "BLUE_EYES_JET", "Dragão moderno de 3000 ATK do arquétipo Olhos Azuis!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(272, "Dragão Tirano de Olhos Azuis (Fusão)", TipoCartaYugioh.MONSTRO, 8, 3400, 2900, "BLUE_EYES_TYRANT", "Monstro de Fusão (Deck Adicional): Dragão Branco de Olhos Azuis + 1 Dragão! Imune a Armadilhas!", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(273, "Dragão Brilhante de Olhos Azuis (Shining Dragon)", TipoCartaYugioh.MONSTRO, 10, 3000, 2500, "BLUE_EYES_SHINING", "Ganha +300 ATK para cada monstro Dragão no seu Cemitério!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(274, "Dragão Tirano (Tyrant Dragon)", TipoCartaYugioh.MONSTRO, 8, 2900, 2500, "TYRANT_DRAGON", "Dragão clássico de 2900 ATK que resiste a efeitos direcionados!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(275, "Dragão de Três Chifres (Tri-Horned Dragon)", TipoCartaYugioh.MONSTRO, 8, 2850, 2350, null, "Dragão indigno com três chifres pontiagudos brotando da cabeça.", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(276, "Dragão Serpente da Noite (Serpent Night Dragon)", TipoCartaYugioh.MONSTRO, 7, 2350, 2400, null, "Dragão criado a partir da alma de um cavaleiro perverso.", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(277, "Dragão de Luz e Trevas (Light and Darkness Dragon)", TipoCartaYugioh.MONSTRO, 8, 2800, 2400, "LIGHT_DARK_DRAGON", "Dragão lendário do mangá Yu-Gi-Oh! GX com 2800 ATK e 2400 DEF!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(278, "Dragão Metálico Negro de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 8, 2800, 2400, "RED_EYES_METAL", "Versão blindada de 2800 ATK do Dragão Negro de Olhos Vermelhos!", TipoMonstroYugioh.MAQUINA, ehTrevas = true),
        CartaYugioh(279, "Dragão Negro Cometa Meteoro (Fusão)", TipoCartaYugioh.MONSTRO, 8, 3500, 2000, "COMETA_METEORO", "Monstro de Fusão (Deck Adicional): Dragão Negro de Olhos Vermelhos + 1 Dragão! Causa 1200 de dano direto ao entrar!", TipoMonstroYugioh.DRAGAO, ehFusao = true, ehTrevas = true),

        // === 4. XYZ LENDÁRIOS (ZEXAL E COMPETITIVO) — IDs 280 a 289 ===
        CartaYugioh(280, "Arsenal Divino AA-ZEUS - Trovão Celeste (Xyz)", TipoCartaYugioh.MONSTRO, 12, 3000, 3000, "XYZ_ZEUS", "Monstro Xyz Classe 12 (Deck Adicional): 2 monstros Nível 12 (ou sobreponha em 2 monstros Nível 8/10). Desassocie 2 matérias para limpar o campo rival!", TipoMonstroYugioh.MAQUINA, ehXyz = true, classeXyz = 12),
        CartaYugioh(281, "Número 62: Dragão de Fótons Primordial (Xyz)", TipoCartaYugioh.MONSTRO, 8, 4000, 3000, "XYZ_PRIME_PHOTON", "Monstro Xyz Classe 8 (Deck Adicional): 2 monstros Nível 8! Colosso de 4000 ATK / 3000 DEF!", TipoMonstroYugioh.DRAGAO, ehXyz = true, classeXyz = 8),
        CartaYugioh(282, "Número 38: Arauto da Esperança Dragão Galáxia (Xyz)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "XYZ_HOPE_HARBINGER", "Monstro Xyz Classe 8 (Deck Adicional): 2 monstros Nível 8! 3000 ATK / 2500 DEF!", TipoMonstroYugioh.DRAGAO, ehXyz = true, classeXyz = 8),
        CartaYugioh(283, "Dragão de Olhos Galácticos Cifra (Xyz)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "XYZ_CIPHER", "Monstro Xyz Classe 8 (Deck Adicional): 2 monstros Nível 8! 3000 ATK / 2500 DEF!", TipoMonstroYugioh.DRAGAO, ehXyz = true, classeXyz = 8),
        CartaYugioh(284, "Dragão Cibernético Nova (Xyz)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, "XYZ_CYBER_NOVA", "Monstro Xyz Classe 5 (Deck Adicional): 2 monstros Nível 5! Desassocie 1 matéria para reviver Dragão Cibernético ou ganhar +2100 ATK!", TipoMonstroYugioh.MAQUINA, ehXyz = true, classeXyz = 5),
        CartaYugioh(285, "Canhão de Trilho Superdreadnought Gustav Max (Xyz)", TipoCartaYugioh.MONSTRO, 10, 3000, 3000, "XYZ_GUSTAV_MAX", "Monstro Xyz Classe 10 (Deck Adicional): 2 monstros Nível 10! Desassocie 1 matéria para causar 2000 de dano direto ao oponente!", TipoMonstroYugioh.MAQUINA, ehXyz = true, classeXyz = 10),
        CartaYugioh(286, "Dragão de Olhos Anômalos Absoluto (Xyz)", TipoCartaYugioh.MONSTRO, 7, 2800, 2500, "XYZ_ODD_EYES_ABS", "Monstro Xyz Classe 7 (Deck Adicional): 2 monstros Nível 7! 2800 ATK / 2500 DEF!", TipoMonstroYugioh.DRAGAO, ehXyz = true, classeXyz = 7),
        CartaYugioh(287, "Número 11: Grande Olho (Big Eye - Xyz)", TipoCartaYugioh.MONSTRO, 7, 2600, 2000, "XYZ_BIG_EYE", "Monstro Xyz Classe 7 (Deck Adicional): 2 monstros Nível 7! 2600 ATK / 2000 DEF!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehXyz = true, classeXyz = 7),
        CartaYugioh(288, "Castel, o Mosqueteiro Celeste (Xyz)", TipoCartaYugioh.MONSTRO, 4, 2000, 1500, "XYZ_CASTEL", "Monstro Xyz Classe 4 (Deck Adicional): 2 monstros Nível 4! Desassocie 2 matérias para devolver 1 monstro do oponente ao Deck!", TipoMonstroYugioh.BESTA_ALADA, ehXyz = true, classeXyz = 4),
        CartaYugioh(289, "Cavaleiro Exciton da Horda do Mal (Xyz)", TipoCartaYugioh.MONSTRO, 4, 1900, 0, "XYZ_EXCITON", "Monstro Xyz Classe 4 (Deck Adicional): 2 monstros Nível 4! 1900 ATK!", TipoMonstroYugioh.DEMONIO, ehXyz = true, classeXyz = 4),

        // === 5. LINKS FAMOSOS E PÊNDULOS CLÁSSICOS — IDs 290 a 304 ===
        CartaYugioh(290, "Linkuriboh (Link)", TipoCartaYugioh.MONSTRO, 0, 300, 0, "LINK_LINKURIBOH", "Monstro Link-1 (Deck Adicional): exige 1 monstro de Nível 1 em campo!", TipoMonstroYugioh.CIBERSO, ehTrevas = true, ehLink = true, valorLink = 1),
        CartaYugioh(291, "I:P Masquerena (Link)", TipoCartaYugioh.MONSTRO, 0, 800, 0, "LINK_IP", "Monstro Link-2 (Deck Adicional): exige 2 monstros em campo!", TipoMonstroYugioh.CIBERSO, ehTrevas = true, ehLink = true, valorLink = 2),
        CartaYugioh(292, "Cavaleiro Pesadelo Unicórnio (Link)", TipoCartaYugioh.MONSTRO, 0, 2200, 0, "LINK_UNICORN", "Monstro Link-3 (Deck Adicional): ao entrar em campo, embaralha 1 monstro do oponente de volta no Deck!", TipoMonstroYugioh.DEMONIO, ehTrevas = true, ehLink = true, valorLink = 3),
        CartaYugioh(293, "Dragão Espada Borrel (Borrelsword Dragon - Link)", TipoCartaYugioh.MONSTRO, 0, 3000, 0, "LINK_BORRELSWORD", "Monstro Link-4 (Deck Adicional) de 3000 ATK: não é destruído em batalha!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehLink = true, valorLink = 4),
        CartaYugioh(294, "Selene, Rainha dos Magos Mestres (Link)", TipoCartaYugioh.MONSTRO, 0, 1850, 0, "LINK_SELENE", "Monstro Link-3 (Deck Adicional): ao entrar em campo, revive 1 monstro Mago do Cemitério se houver zona livre!", TipoMonstroYugioh.MAGO, ehLink = true, valorLink = 3),
        CartaYugioh(295, "Predaplanta Verte Anaconda (Link)", TipoCartaYugioh.MONSTRO, 0, 500, 0, "LINK_VERTE", "Monstro Link-2 (Deck Adicional) suporte de Fusão!", TipoMonstroYugioh.PLANTA, ehTrevas = true, ehLink = true, valorLink = 2),
        CartaYugioh(296, "S:P Pequeno Cavaleiro (S:P Little Knight - Link)", TipoCartaYugioh.MONSTRO, 0, 1600, 0, "LINK_SP", "Monstro Link-2 (Deck Adicional): ao entrar em campo, bane 1 carta do oponente!", TipoMonstroYugioh.GUERREIRO, ehTrevas = true, ehLink = true, valorLink = 2),
        CartaYugioh(297, "Feiticeiro Astrógrafo (Astrograph Sorcerer - Pêndulo)", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, "PENDULO_ASTROGRAPH", "Monstro Pêndulo de Escala 1 e 2500 ATK!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehPendulo = true, escalaPendulo = 1),
        CartaYugioh(298, "Maga da Harmonização (Harmonizing Magician - Pêndulo)", TipoCartaYugioh.MONSTRO, 4, 0, 0, "PENDULO_HARMONIZING", "Monstro Pêndulo Regulador (Tuner) de Escala 8!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehPendulo = true, ehRegulador = true, escalaPendulo = 8),
        CartaYugioh(299, "Mago do Olho da Sabedoria (Wisdom-Eye - Pêndulo)", TipoCartaYugioh.MONSTRO, 4, 1500, 1500, "PENDULO_ESCALA", "Monstro Pêndulo de Escala 5 e 1500 ATK!", TipoMonstroYugioh.MAGO, ehPendulo = true, escalaPendulo = 5),
        CartaYugioh(300, "Mestre Pêndulo, o Dracomatador (Pêndulo)", TipoCartaYugioh.MONSTRO, 4, 1950, 0, null, "Monstro Pêndulo de Escala 3 e 1950 ATK sem tributo!", TipoMonstroYugioh.DRAGAO, ehPendulo = true, escalaPendulo = 3),
        CartaYugioh(301, "Rei Supremo Z-ARC (Fusão Pêndulo)", TipoCartaYugioh.MONSTRO, 12, 4000, 4000, "SUPREME_KING_ZARC", "Monstro de Fusão (Deck Adicional): 4000 ATK / 4000 DEF! Ao ser invocado, destrói todas as cartas do oponente!", TipoMonstroYugioh.DRAGAO, ehFusao = true, ehTrevas = true),
        CartaYugioh(302, "Mago do Tempo do Amanhã (Fusão)", TipoCartaYugioh.MONSTRO, 5, 2000, 1900, "MAGO_TEMPO_FUSAO", "Monstro de Fusão (Deck Adicional): Mago do Tempo + 1 monstro de efeito!", TipoMonstroYugioh.MAGO, ehFusao = true),
        CartaYugioh(303, "Mago do Caos da Magia Negra (Ritual)", TipoCartaYugioh.MONSTRO, 8, 2800, 2600, "MAGO_CAOS_RITUAL", "Monstro de Ritual de 2800 ATK e 2600 DEF (invocado com Forma do Caos ou Ritual de Magia Negra)!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehRitual = true),
        CartaYugioh(304, "Fortaleza Baleia (Fortress Whale - Ritual)", TipoCartaYugioh.MONSTRO, 7, 2350, 2150, "BALEIA_RITUAL", "Monstro de Ritual clássico de Mako Tsunami (2350 ATK / 2150 DEF)!", TipoMonstroYugioh.PEIXE, ehRitual = true),

        // === 6. HAND TRAPS, HERÓIS DO DESTINO, ZUMBIS, MOSQUETEIROS E CLÁSSICOS — IDs 305 a 340 ===
        CartaYugioh(305, "Nibiru, o Ser Primitivo", TipoCartaYugioh.MONSTRO, 11, 3000, 600, "NIBIRU", "Rocha cósmica lendária de 3000 ATK!", TipoMonstroYugioh.ROCHA),
        CartaYugioh(306, "Maxx \"C\"", TipoCartaYugioh.MONSTRO, 2, 500, 200, "MAXX_C", "Inseto clássico de Nível 2 muito famoso nos duelos competitivos!", TipoMonstroYugioh.INSETO),
        CartaYugioh(307, "Ogro Fantasma e Coelho da Neve (Ghost Ogre)", TipoCartaYugioh.MONSTRO, 3, 0, 1800, "GHOST_OGRE", "Monstro Psíquico Regulador (Tuner) Nível 3 com 1800 DEF!", TipoMonstroYugioh.PSIQUICO, ehRegulador = true),
        CartaYugioh(308, "Bela Fantasma e Mansão Assombrada (Ghost Belle)", TipoCartaYugioh.MONSTRO, 3, 0, 1800, "GHOST_BELLE", "Monstro Zumbi Regulador (Tuner) Nível 3 com 1800 DEF!", TipoMonstroYugioh.ZUMBI, ehRegulador = true),
        CartaYugioh(309, "Pássaro Droll e Trava (Droll & Lock Bird)", TipoCartaYugioh.MONSTRO, 1, 0, 0, "DROLL_BIRD", "Mago clássico de Nível 1!", TipoMonstroYugioh.MAGO),
        CartaYugioh(310, "Sanga do Trovão", TipoCartaYugioh.MONSTRO, 7, 2600, 2200, "SANGA_TROVAO", "Um dos 3 guardiões que formam o Guardião do Portão (2600 ATK / 2200 DEF)!", TipoMonstroYugioh.TROVAO),
        CartaYugioh(311, "Kazejin", TipoCartaYugioh.MONSTRO, 7, 2400, 2200, "KAZEJIN", "Um dos 3 guardiões que formam o Guardião do Portão (2400 ATK / 2200 DEF)!", TipoMonstroYugioh.MAGO),
        CartaYugioh(312, "Suijin", TipoCartaYugioh.MONSTRO, 7, 2500, 2400, "SUIJIN", "Um dos 3 guardiões que formam o Guardião do Portão (2500 ATK / 2400 DEF)!", TipoMonstroYugioh.AQUA),
        CartaYugioh(313, "Cavaleiro da Rainha (Queen's Knight)", TipoCartaYugioh.MONSTRO, 4, 1500, 1600, null, "Uma dos três Mosqueteiros das Cartas do Yugi. Material de Cavaleiro Coringa Arcana.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(314, "Cavaleiro do Rei (King's Knight)", TipoCartaYugioh.MONSTRO, 4, 1600, 1400, "KINGS_KNIGHT", "Ao ser Invocado Normalmente com Cavaleiro da Rainha em campo, Invoca Especialmente Cavaleiro do Valete do Deck!", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(315, "Cavaleiro do Valete (Jack's Knight)", TipoCartaYugioh.MONSTRO, 5, 1900, 1000, null, "Um dos três Mosqueteiros das Cartas do Yugi. Material de Cavaleiro Coringa Arcana.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(316, "Cavaleiro Coringa Arcana (Fusão)", TipoCartaYugioh.MONSTRO, 9, 3800, 2500, "ARCANA_JOKER", "Monstro de Fusão (Deck Adicional): Cavaleiro da Rainha + Cavaleiro do Rei + Cavaleiro do Valete! 3800 ATK / 2500 DEF!", TipoMonstroYugioh.GUERREIRO, ehFusao = true),
        CartaYugioh(317, "Inseto Rainha (Insect Queen)", TipoCartaYugioh.MONSTRO, 7, 2200, 2400, "INSECT_QUEEN", "Monstro principal de Weevil Underwood: ganha +200 ATK por cada monstro Inseto no campo!", TipoMonstroYugioh.INSETO),
        CartaYugioh(318, "Grande Mariposa Perfeitamente Definitiva", TipoCartaYugioh.MONSTRO, 8, 3500, 3000, "GREAT_MOTH", "Inseto lendário de 3500 ATK e 3000 DEF!", TipoMonstroYugioh.INSETO),
        CartaYugioh(319, "O Pescador Lendário (The Legendary Fisherman)", TipoCartaYugioh.MONSTRO, 5, 1850, 1600, "PESCADOR_LENDARIO", "Guerreiro clássico de Mako Tsunami (1850 ATK / 1600 DEF)!", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(320, "Vampiro Lorde (Vampire Lord)", TipoCartaYugioh.MONSTRO, 5, 2000, 1500, "VAMPIRE_LORD", "Nobre Zumbi clássico de 1 tributo com 2000 ATK!", TipoMonstroYugioh.ZUMBI, ehTrevas = true),
        CartaYugioh(321, "Balerdroch, o Rei da Destruição (Doomking)", TipoCartaYugioh.MONSTRO, 8, 2800, 2000, "DOOMKING_BALERDROCH", "Rei Zumbi supremo de 2800 ATK e 2000 DEF!", TipoMonstroYugioh.ZUMBI, ehTrevas = true),
        CartaYugioh(322, "Mestre Zumbi (Zombie Master)", TipoCartaYugioh.MONSTRO, 4, 1800, 0, "ZOMBIE_MASTER", "Zumbi clássico de 1800 ATK sem tributo!", TipoMonstroYugioh.ZUMBI, ehTrevas = true),
        CartaYugioh(323, "Mezuki", TipoCartaYugioh.MONSTRO, 4, 1700, 800, "MEZUKI", "Zumbi guerreiro de 1700 ATK sem tributo!", TipoMonstroYugioh.ZUMBI),
        CartaYugioh(324, "Herói do Destino - Plasma", TipoCartaYugioh.MONSTRO, 8, 1900, 600, "DESTINY_PLASMA", "Carta assinatura de Aster Phoenix (GX)!", TipoMonstroYugioh.GUERREIRO, ehTrevas = true),
        CartaYugioh(325, "Herói do Destino - Dogma", TipoCartaYugioh.MONSTRO, 8, 3400, 2400, "DESTINY_DOGMA", "Guerreiro sombrio de 3400 ATK de Aster Phoenix!", TipoMonstroYugioh.GUERREIRO, ehTrevas = true),
        CartaYugioh(326, "Herói do Destino - Malicious", TipoCartaYugioh.MONSTRO, 6, 800, 800, "DESTINY_MALICIOUS", "Herói do Destino Nível 6 muito usado em combos de Sincro e Fusão!", TipoMonstroYugioh.GUERREIRO, ehTrevas = true),
        CartaYugioh(327, "Herói do Destino - Dragoon Final (Fusão)", TipoCartaYugioh.MONSTRO, 10, 3000, 3000, "DESTINY_END_DRAGOON", "Monstro de Fusão (Deck Adicional): Plasma + Dogma! 3000 ATK / 3000 DEF!", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehTrevas = true),
        CartaYugioh(328, "Herói Elemental Zero Absoluto (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2500, 2000, "HERO_ABSOLUTE_ZERO", "Monstro de Fusão (Deck Adicional): 2 Heróis Elementais (ou Bubbleman + 1 Herói)! Quando sai do campo, destrói todos os monstros do oponente!", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(329, "Herói Mascarado Lei Negra (Dark Law - Fusão)", TipoCartaYugioh.MONSTRO, 6, 2400, 1800, "MASKED_DARK_LAW", "Monstro de Fusão (Deck Adicional): 2 monstros de Trevas ou Heróis! 2400 ATK / 1800 DEF!", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehTrevas = true, ehHeroiElemental = true),
        CartaYugioh(330, "Herói Elemental Neos do Arco-Íris (Fusão)", TipoCartaYugioh.MONSTRO, 10, 4500, 3000, "RAINBOW_NEOS", "Monstro de Fusão (Deck Adicional): Herói Elemental Neos + Dragão Arco-Íris! 4500 ATK / 3000 DEF!", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(331, "Besta Cristalina Pégaso Safira", TipoCartaYugioh.MONSTRO, 4, 1800, 1200, "CRYSTAL_PEGASUS", "Besta Cristalina de Jesse Anderson (GX) com 1800 ATK sem tributo!", TipoMonstroYugioh.BESTA),
        CartaYugioh(332, "Besta Cristalina Tigre Topázio", TipoCartaYugioh.MONSTRO, 4, 1600, 1000, "CRYSTAL_TIGER", "Quando declara ataque, ganha +400 ATK (2000 ATK)!", TipoMonstroYugioh.BESTA),
        CartaYugioh(333, "Dragão Cibernético Núcleo (Cyber Dragon Core)", TipoCartaYugioh.MONSTRO, 2, 400, 1500, "CYBER_CORE", "Suporte do Dragão Cibernético!", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(334, "Dragão Chimeratech Rampage (Fusão)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, "CHIMERATECH_RAMPAGE", "Monstro de Fusão (Deck Adicional): 2 monstros Máquina! Ao entrar, destrói até 2 Magias/Armadilhas do oponente!", TipoMonstroYugioh.MAQUINA, ehFusao = true, ehTrevas = true),
        CartaYugioh(335, "Golem de Mecanismo Antigo Definitivo (Fusão)", TipoCartaYugioh.MONSTRO, 10, 4400, 3400, "ANCIENT_GEAR_GOLEM", "Monstro de Fusão (Deck Adicional): Golem de Mecanismo Antigo + 2 Máquinas! 4400 ATK com dano perfurante e bloqueio de Armadilhas!", TipoMonstroYugioh.MAQUINA, ehFusao = true),
        CartaYugioh(336, "O Dragão Alado de Rá - Modo Esfera", TipoCartaYugioh.MONSTRO, 10, 0, 0, "RA_ESFERA", "Forma selada de Rá: exige 3 tributos e não pode ser alvo de efeitos!", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(337, "Andro Esfinge (Andro Sphinx)", TipoCartaYugioh.MONSTRO, 10, 3000, 2500, "ANDRO_SPHINX", "Esfinge colossal de 3000 ATK do filme Pirâmide da Luz!", TipoMonstroYugioh.BESTA),
        CartaYugioh(338, "Esfinge Teleia (Sphinx Teleia)", TipoCartaYugioh.MONSTRO, 10, 2500, 3000, "SPHINX_TELEIA", "Esfinge guardiã de 3000 DEF do filme Pirâmide da Luz!", TipoMonstroYugioh.BESTA),
        CartaYugioh(339, "Theinen, a Grande Esfinge", TipoCartaYugioh.MONSTRO, 10, 3500, 3000, "THEINEN_SPHINX", "Esfinge suprema de 3500 ATK e 3000 DEF!", TipoMonstroYugioh.BESTA),
        CartaYugioh(340, "Zoa", TipoCartaYugioh.MONSTRO, 7, 2600, 1900, null, "Demônio clássico de Bandit Keith com 2600 ATK e 1900 DEF!", TipoMonstroYugioh.DEMONIO, ehTrevas = true),

        // === 7. MAGIAS E ARMADILHAS FAMOSAS DO ANIME E COMPETITIVO — IDs 341 a 360 ===
        CartaYugioh(341, "O Selo de Orichalcos", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ORICHALCOS", "Magia de Campo lendária: todos os seus monstros ganham +500 de ATK!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(342, "Reino Toon (Toon Kingdom)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_REINO_TOON", "Magia de Campo: conta como Mundo Toon ativo (sem custo de 1000 LP) permitindo Invocação-Especial e ataques diretos Toon!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(343, "Mundo Zumbi (Zombie World)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MUNDO_ZUMBI", "Magia de Campo: todos os monstros Zumbi ganham +300 ATK e +300 DEF!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(344, "Umi (Oceano)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CAMPO_UMI", "Magia de Campo clássica: todos os monstros Peixe, Serpente Marinha, Trovão e Aqua ganham +200 ATK e +200 DEF!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(345, "Tempestade Relâmpago (Lightning Storm)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_TEMPESTADE_RELAMPAGO", "Magia Normal: se você não controla cartas face para cima, destrói todos os monstros em Ataque do oponente (ou todas as Magias/Armadilhas se não houver monstros em Ataque)!"),
        CartaYugioh(346, "Reforço do Exército (Reinforcement of the Army)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ROTA", "Magia Normal (Limitada a 1 cópia): adicione 1 monstro Guerreiro de Nível 4 ou menor do seu Deck à sua mão!"),
        CartaYugioh(347, "Enterro Tolo (Foolish Burial)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ENTERRO_TOLO", "Magia Normal (Limitada a 1 cópia): envie o monstro mais forte do seu Deck diretamente ao Cemitério para preparar combos de Renascimento ou Dragão!"),
        CartaYugioh(348, "Pote dos Desejos (Pot of Desires)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POTE_DESEJOS", "Magia Normal: bana 5 cartas do topo do seu Deck e compre 2 cartas!"),
        CartaYugioh(349, "Pote da Prosperidade (Pot of Prosperity)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POTE_DUALIDADE", "Magia Normal: olha as cartas do topo do seu Deck e adiciona a melhor carta à sua mão!"),
        CartaYugioh(350, "Chamado pela Tumba (Called by the Grave)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CHAMADO_TUMBA", "Magia Rápida: bana 1 monstro do Cemitério do oponente!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(351, "Gota Proibida (Forbidden Droplet)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_GOTA_PROIBIDA", "Magia Rápida: envia 1 carta da mão ao Cemitério para reduzir pela metade o ATK de 1 monstro do oponente até o fim do turno!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(352, "Fusão de Olhos Vermelhos (Red-Eyes Fusion)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FUSAO_OLHOS_VERMELHOS", "Magia Normal: faz Invocação-Fusão de 1 Fusão de Olhos Vermelhos (Dragoon, Meteoro Negro ou Caveira Negro) direto do Deck Adicional!"),
        CartaYugioh(353, "Fusão Instantânea (Instant Fusion)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FUSAO_INSTANTANEA", "Magia Normal: pague 1000 LP para Invocar Especialmente 1 Monstro de Fusão de Nível 5 ou menor do Deck Adicional (destruído na Fase Final)!"),
        CartaYugioh(354, "Espada das Trevas da Destruição (Equipamento)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EQUIP_ESPADA_TREVAS", "Magia de Equipamento: equipa-se a 1 monstro de Atributo Trevas concedendo +400 ATK e -200 DEF!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO),
        CartaYugioh(355, "Impermanência Infinita (Infinite Impermanence)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_IMPERMANENCIA", "Armadilha Normal: quando um monstro do oponente ataca, reduz o ATK dele em 1000 até o fim do turno!"),
        CartaYugioh(356, "Força Espelho Trêmula (Quaking Mirror Force)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_FORCA_TREMULA", "Armadilha Normal: quando um monstro do oponente declara ataque, vira todos os monstros em Ataque dele para Posição de Defesa oculta!"),
        CartaYugioh(357, "Metalmorph", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_METALMORPH", "Armadilha Contínua clássica de Joey e Bandit Keith: ative no turno seguinte para conceder +300 ATK e +300 DEF ao seu monstro mais forte!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(358, "Drenar Habilidades (Skill Drain)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_SKILL_DRAIN", "Armadilha Contínua: pague 1000 LP para ativar face para cima!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(359, "Igualmente Equilibrado (Evenly Matched)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_EVENLY_MATCHED", "Armadilha Normal: quando o oponente ataca com mais monstros do que você, bane os monstros excedentes dele!"),
        CartaYugioh(360, "Julgamento de Anúbis (Judgment of Anubis)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DRENO_MAGICO", "Armadilha de Resposta (Counter Trap): anula e destrói a próxima Carta de Magia ativada pelo oponente!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RESPOSTA)
    )

    val receitasFusaoExpansao: List<ReceitaFusaoYugioh> = listOf(
        ReceitaFusaoYugioh(
            idMonstroFusao = 244,
            nomeFusao = "Armityle, o Fantasma do Caos (Fusão)",
            idsMateriaisExigidos = listOf(241, 242, 243),
            descricaoReceita = "Exige Polimerização, Uria, Hamon e Raviel. Ganha +10000 ATK no seu turno!"
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 258,
            nomeFusao = "Dragão Negro de Olhos Vermelhos Dragoon (Fusão)",
            idsMateriaisExigidos = listOf(1, 8),
            descricaoReceita = "Exige Polimerização, Mago Negro e Dragão Negro de Olhos Vermelhos. 3000 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 266,
            nomeFusao = "Os Magos Negros (The Dark Magicians - Fusão)",
            idsMateriaisExigidos = listOf(1, 2),
            descricaoReceita = "Exige Polimerização, Mago Negro e Feiticeira Negra. 2800 ATK / 2300 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 267,
            nomeFusao = "Mago Negro, o Cavaleiro Dragão (Fusão)",
            idsMateriaisExigidos = listOf(1),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Mago Negro e 1 monstro Dragão. 3000 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 268,
            nomeFusao = "Amuleto do Dragão (Amulet Dragon - Fusão)",
            idsMateriaisExigidos = listOf(1),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Mago Negro e 1 monstro Dragão. 2900 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 272,
            nomeFusao = "Dragão Tirano de Olhos Azuis (Fusão)",
            idsMateriaisExigidos = listOf(13),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Dragão Branco de Olhos Azuis e 1 Dragão. 3400 ATK / 2900 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 279,
            nomeFusao = "Dragão Negro Cometa Meteoro (Fusão)",
            idsMateriaisExigidos = listOf(8),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Dragão Negro de Olhos Vermelhos e 1 Dragão. 3500 ATK / 2000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 301,
            nomeFusao = "Rei Supremo Z-ARC (Fusão Pêndulo)",
            idsMateriaisExigidos = listOf(120),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO, TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Dragão Pêndulo de Olhos Anômalos e 2 Dragões. 4000 ATK / 4000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 302,
            nomeFusao = "Mago do Tempo do Amanhã (Fusão)",
            idsMateriaisExigidos = listOf(10),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.MAGO),
            descricaoReceita = "Exige Polimerização, Mago do Tempo e 1 Mago. 2000 ATK / 1900 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 316,
            nomeFusao = "Cavaleiro Coringa Arcana (Fusão)",
            idsMateriaisExigidos = listOf(313, 314, 315),
            descricaoReceita = "Exige Polimerização, Cavaleiro da Rainha, Cavaleiro do Rei e Cavaleiro do Valete. 3800 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 327,
            nomeFusao = "Herói do Destino - Dragoon Final (Fusão)",
            idsMateriaisExigidos = listOf(324, 325),
            descricaoReceita = "Exige Polimerização, Herói do Destino Plasma e Dogma. 3000 ATK / 3000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 328,
            nomeFusao = "Herói Elemental Zero Absoluto (Fusão)",
            idsMateriaisExigidos = listOf(162),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.GUERREIRO),
            descricaoReceita = "Exige Polimerização, Bubbleman e 1 Guerreiro. 2500 ATK / 2000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 329,
            nomeFusao = "Herói Mascarado Lei Negra (Dark Law - Fusão)",
            idsMateriaisExigidos = emptyList(),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.GUERREIRO, TipoMonstroYugioh.GUERREIRO),
            descricaoReceita = "Exige Polimerização e 2 Guerreiros. 2400 ATK / 1800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 330,
            nomeFusao = "Herói Elemental Neos do Arco-Íris (Fusão)",
            idsMateriaisExigidos = listOf(54, 193),
            descricaoReceita = "Exige Polimerização, Herói Elemental Neos e Dragão Arco-Íris. 4500 ATK / 3000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 334,
            nomeFusao = "Dragão Chimeratech Rampage (Fusão)",
            idsMateriaisExigidos = emptyList(),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.MAQUINA, TipoMonstroYugioh.MAQUINA),
            descricaoReceita = "Exige Polimerização e 2 monstros Máquina. 2100 ATK / 1600 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 335,
            nomeFusao = "Golem de Mecanismo Antigo Definitivo (Fusão)",
            idsMateriaisExigidos = listOf(167),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.MAQUINA, TipoMonstroYugioh.MAQUINA),
            descricaoReceita = "Exige Polimerização, Golem de Mecanismo Antigo e 2 Máquinas. 4400 ATK / 3400 DEF."
        )
    )
}
