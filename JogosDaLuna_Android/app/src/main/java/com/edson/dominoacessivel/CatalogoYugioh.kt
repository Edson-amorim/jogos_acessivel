package com.edson.dominoacessivel

import kotlin.random.Random

object CatalogoYugiohLuna {

    val todasAsCartas: List<CartaYugioh> = listOf(
        // =====================================================================
        // CARTAS ORIGINAIS (IDs 1 a 97) — 100% PRESERVADAS SEM REMOÇÕES
        // =====================================================================

        // Monstros Clássicos de Yugi e Joey
        CartaYugioh(1, "Mago Negro", TipoCartaYugioh.MONSTRO, 7, 2500, 2100, "MAGO_NEGRO", "O mago definitivo em termos de ataque e defesa.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(2, "Feiticeira Negra", TipoCartaYugioh.MONSTRO, 6, 2000, 1700, "FEITICEIRA", "Ganha 300 de Ataque para cada Mago Negro nos cemitérios de ambos os jogadores.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(3, "Buster Blader", TipoCartaYugioh.MONSTRO, 7, 2600, 2300, "BUSTER", "Ganha 500 de Ataque para cada monstro Dragão no campo ou no cemitério do oponente.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(4, "Rei Caveira", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Um demônio que usa poderes sombrios para confundir os inimigos.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(5, "Kuriboh", TipoCartaYugioh.MONSTRO, 1, 300, 200, "KURIBOH", "Efeito rápido da mão: durante o cálculo de dano de um ataque do oponente, descarte esta carta da mão para anular todo o dano de batalha.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(6, "Elfo Místico", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Elfo delicado com defesa mística poderosa.", TipoMonstroYugioh.MAGO),
        CartaYugioh(7, "Soldado Gigante de Pedra", TipoCartaYugioh.MONSTRO, 3, 1300, 2000, null, "Guerreiro gigante formado de rocha sólida.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(8, "Dragão Negro de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, null, "Um dragão feroz com ataque mortal.", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(9, "Espadachim das Chamas", TipoCartaYugioh.MONSTRO, 5, 1800, 1600, null, "Guerreiro manipulador de chamas.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(10, "Mago do Tempo", TipoCartaYugioh.MONSTRO, 2, 500, 400, "MAGO_TEMPO", "Uma vez por turno, face para cima: gire a moeda. Se acertar, destrói todos os monstros do oponente. Se errar, destrói seus monstros e você sofre dano igual à metade da soma do ATK deles.", TipoMonstroYugioh.MAGO),
        CartaYugioh(11, "Gearfried, o Cavaleiro de Ferro", TipoCartaYugioh.MONSTRO, 4, 1800, 1600, "GEARFRIED", "Se qualquer Carta de Equipamento for equipada a este monstro, destrói esse Equipamento imediatamente.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(12, "Jinzo", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "JINZO", "Enquanto estiver face para cima, cartas de Armadilha e seus efeitos no campo não podem ser ativados e são anulados.", TipoMonstroYugioh.MAQUINA, ehTrevas = true),

        // Monstros de Kaiba
        CartaYugioh(13, "Dragão Branco de Olhos Azuis", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, null, "Este dragão lendário é uma poderosa máquina de destruição.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(14, "Senhor dos Dragões", TipoCartaYugioh.MONSTRO, 4, 1200, 1100, "SENHOR_DRAGOES", "Enquanto estiver face para cima, monstros Dragão no campo não podem ser escolhidos como alvo de efeitos de cartas.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(15, "Vorse Raider", TipoCartaYugioh.MONSTRO, 4, 1900, 1200, null, "Besta-Guerreira impiedosa de ataque veloz.", TipoMonstroYugioh.BESTA_GUERREIRA, ehTrevas = true),
        CartaYugioh(16, "La Jinn, o Gênio Místico da Lâmpada", TipoCartaYugioh.MONSTRO, 4, 1800, 1000, null, "Um gênio da lâmpada que obedece ao seu mestre.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),

        // Monstros de Mai Valentine e Marik
        CartaYugioh(17, "Dama Harpia", TipoCartaYugioh.MONSTRO, 4, 1300, 1400, null, "Guerreira alada veloz com garras cortantes.", TipoMonstroYugioh.BESTA_ALADA),
        CartaYugioh(18, "Irmãs de Harpia", TipoCartaYugioh.MONSTRO, 6, 1950, 2100, "IRMAS_HARPIA", "Não pode ser Invocada Normalmente nem Baixada. Deve primeiro ser Invocada Especialmente com Egoísta Elegante enquanto Dama Harpia estiver em campo.", TipoMonstroYugioh.BESTA_ALADA),
        CartaYugioh(19, "Giga Tech Wolf", TipoCartaYugioh.MONSTRO, 4, 1200, 1400, null, "Lobo cibernético de patrulha.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(20, "Lava Golem", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "LAVA_GOLEM", "Não pode ser Invocado Normalmente. Invocado Especialmente no campo do oponente tributando 2 monstros dele (impede Invocação Normal no turno). Causa 1000 de dano ao controlador a cada Fase de Espera.", TipoMonstroYugioh.DEMONIO),

        // Magias Clássicas
        CartaYugioh(21, "Buraco Negro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_BURACO_NEGRO", "Destrói todos os monstros no campo de ambos os jogadores."),
        CartaYugioh(22, "Raigeki", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RAIGEKI", "Destrói todos os monstros que o oponente controla."),
        CartaYugioh(23, "Renascimento do Monstro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RENASCIMENTO", "Invoca Especialmente face para cima 1 monstro de qualquer cemitério para o seu campo (exige zona livre; respeita restrições de invocação)."),
        CartaYugioh(24, "Pote da Ganância", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POTE", "Compre 2 cartas do seu Deck."),
        CartaYugioh(25, "Espadas da Luz Reveladora", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPADAS", "Vira face para cima todos os monstros ocultos do oponente. Permanece em campo e impede o oponente de atacar por 3 turnos dele.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(26, "Hinotama (Chama Final)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_HINOTAMA", "Causa 500 de dano direto aos Pontos de Vida do oponente."),
        CartaYugioh(27, "Poção Suprema (Dian Keto)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CURA", "Recupera 1000 Pontos de Vida."),

        // Armadilhas Clássicas
        CartaYugioh(28, "Força Espelho (Mirror Force)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_FORCA_ESPELHO", "Quando um monstro do oponente declara ataque: destrói todos os monstros em Posição de Ataque do oponente."),
        CartaYugioh(29, "Cilindro Mágico", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_CILINDRO", "Quando um monstro do oponente declara ataque: nega o ataque e causa dano ao oponente igual ao ATK do atacante."),
        CartaYugioh(30, "Buraco Armadilha (Trap Hole)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_BURACO", "Quando o oponente Invoca por Invocação-Normal ou Invocação-Virar um monstro com 1000 ou mais de ATK: destrói esse monstro."),
        CartaYugioh(31, "Parede de Espelhos (Mirror Wall)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_PAREDE", "Armadilha Contínua: reduz pela metade o ATK de cada monstro atacante do oponente durante o cálculo de dano. Pague 2000 LP na sua Fase de Espera ou destrua esta carta.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),

        // Monstros do Pegasus e Mundo Toon
        CartaYugioh(32, "Mundo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MUNDO_TOON", "Magia Contínua: pague 1000 LP para ativar. Permite Invocação-Especial de monstros Toon e ataques diretos se o oponente não controlar Toons. Se Mundo Toon for destruído, todos os seus monstros Toon são destruídos.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(33, "Manga Ryu-Ran Toon", TipoCartaYugioh.MONSTRO, 7, 2200, 2600, null, "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão tributando 2 monstros enquanto você controla Mundo Toon. Não pode atacar no turno em que entra; pague 500 LP para atacar. Destruído se Mundo Toon for destruído.", TipoMonstroYugioh.DRAGAO, ehToon = true),
        CartaYugioh(34, "Crânio Invocado Toon", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão tributando 1 monstro enquanto você controla Mundo Toon. Não pode atacar no turno em que entra; pague 500 LP para atacar. Destruído se Mundo Toon for destruído.", TipoMonstroYugioh.DEMONIO, ehToon = true),
        CartaYugioh(35, "Saggi, o Palhaço das Trevas", TipoCartaYugioh.MONSTRO, 3, 600, 1500, null, "Palhaço sombrio de Atributo Trevas (600 ATK). Ideal como tributo para Vírus Esmagador de Cartas.", TipoMonstroYugioh.MAGO, ehTrevas = true),

        // Monstros de Bakura (Ocultismo e Destino)
        CartaYugioh(36, "Cavaleiro Sem Cabeça", TipoCartaYugioh.MONSTRO, 4, 1450, 1700, null, "Guerreiro rebelde das trevas.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(37, "Necrofear das Trevas", TipoCartaYugioh.MONSTRO, 8, 2200, 2800, "NECROFEAR", "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão banindo 3 monstros Demônio do seu Cemitério. Na Fase Final, se foi destruído na Zona de Monstros por uma carta do oponente neste turno: equipa-se a 1 monstro face para cima do oponente e toma o controle dele.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(38, "Diabound Kernel", TipoCartaYugioh.MONSTRO, 5, 1800, 1200, "DIABOUND", "Quando declara ataque: ganha 600 de ATK. Uma vez por turno: escolha 1 monstro face para cima do oponente; ele perde ATK igual ao ATK atual de Diabound até o fim do turno e Diabound é banido até a próxima Fase de Espera.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(39, "Tabuleiro do Destino (Destiny Board)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DESTINO_BAKURA", "Armadilha Contínua: ao ser ativada face para cima (a partir do turno seguinte ao que foi baixada), coloca a letra F. Ao final de cada turno do oponente, coloca I, N, A e L em ordem. Ao completar F-I-N-A-L você vence o duelo. Se sair do campo, todas as mensagens vão ao Cemitério.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),

        // Monstros e Magias de Marik
        CartaYugioh(40, "Dragão Revólver (Barrel Dragon)", TipoCartaYugioh.MONSTRO, 7, 2600, 2200, "REVOLVER_DRAGON", "Uma vez por turno, face para cima: escolha 1 monstro do oponente e jogue 3 moedas. Se sair 2 ou mais caras, destrói o alvo.", TipoMonstroYugioh.MAQUINA, ehTrevas = true),
        CartaYugioh(41, "Máscara da Fraqueza", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_MASCARA_FRAQUEZA", "Quando um monstro do oponente ataca: reduz o ATK desse monstro em 700 pontos até o final do turno."),
        CartaYugioh(42, "O Dragão Alado de Rá", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DRAGAO_RA", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem Invocado Especialmente. Na Invocação Normal, pague LP até ficar com 100 LP para ganhar esse valor em ATK/DEF. Pague 1000 LP na Fase Principal para destruir 1 monstro rival.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(43, "Pesadelo de Marik", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_PESADELO_MARIK", "Causa 800 de dano direto aos Pontos de Vida do oponente."),

        // Monstros e Magias de Kaiba
        CartaYugioh(44, "Dragão Branco Supremo (Fusão)", TipoCartaYugioh.MONSTRO, 12, 4500, 3800, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Brancos de Olhos Azuis.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(45, "Controlador de Inimigos (Enemy Controller)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CONTROLE_KAIBA", "Magia Rápida: escolha 1 monstro face para cima do oponente e mude sua posição de batalha entre Ataque e Defesa.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(46, "Vírus Esmagador de Cartas (Crush Card Virus)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_VIRUS_KAIBA", "Tribute 1 monstro de Atributo Trevas com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh): destrói todos os monstros com 1500 ou mais de ATK no campo e na mão do oponente."),

        // Monstros de Chazz Princeton e Zane Truesdale (Yu-Gi-Oh! GX)
        CartaYugioh(47, "Ojama Amarelo", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(48, "Ojama Preto", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(49, "Ojama Verde", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(50, "Rei Ojama (Fusão)", TipoCartaYugioh.MONSTRO, 6, 0, 3000, "REI_OJAMA", "Monstro de Fusão do Deck Adicional: exige Polimerização, Ojama Amarelo, Ojama Preto e Ojama Verde. Bloqueia até 2 Zonas de Monstro livres do oponente enquanto face para cima.", TipoMonstroYugioh.BESTA, ehFusao = true),
        CartaYugioh(51, "Dragão Cibernético (Cyber Dragon)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, "CYBER_DRAGON", "Se apenas o oponente controlar monstros e seu campo estiver vazio, você pode Invocar esta carta por Invocação-Especial da mão sem tributo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(52, "Dragão Cibernético Final (Cyber End Dragon)", TipoCartaYugioh.MONSTRO, 10, 4000, 2800, "CYBER_END_DRAGON", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Cibernéticos. Causa dano de batalha perfurante quando ataca um monstro em Posição de Defesa.", TipoMonstroYugioh.MAQUINA, ehFusao = true),
        CartaYugioh(53, "Limiter Removal (Remoção de Limitador)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_LIMITER_REMOVAL", "Magia Rápida: dobra o ATK de todos os monstros do tipo Máquina que você controla até o final do turno. Na Fase Final, destrói esses monstros.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),

        // Monstros de Jaden Yuki (Heróis Elementais - Yu-Gi-Oh! GX)
        CartaYugioh(54, "Herói Elemental Neos", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, null, "Herói Elemental vindo do Neo Space.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(55, "Herói Elemental Sparkman", TipoCartaYugioh.MONSTRO, 4, 1600, 1400, null, "Herói Elemental que manipula eletricidade.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(56, "Herói Elemental Clayman", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Herói Elemental com corpo de argila de alta defesa.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(57, "Arranha-Céu (Skyscraper)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SKYSCRAPER", "Magia de Campo: quando um Herói Elemental seu ataca um monstro com ATK maior que o dele, o Herói ganha 1000 de ATK apenas durante o cálculo de dano.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),

        // Deuses Egípcios Adicionais
        CartaYugioh(58, "Slifer, o Dragão Celeste", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DEUS_SLIFER", "Deus Egípcio: exige 3 tributos e não pode ser Baixado. ATK e DEF iguais a 1000 por carta na mão. Monstros que o oponente invoca em Ataque perdem 2000 ATK e são destruídos se chegarem a 0.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(59, "Obelisco, o Atormentador", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "DEUS_OBELISCO", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem ser alvo de efeitos. Na Fase Principal, pode tributar 2 outros monstros seus para destruir todos os monstros do oponente (não pode atacar nesse turno).", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),

        // As Cinco Partes Proibidas do Exodia (Limitadas a 1 cópia por Deck)
        CartaYugioh(60, "Exodia, o Proibido", TipoCartaYugioh.MONSTRO, 3, 1000, 1000, "EXODIA_CABECA", "Se você tiver as 5 partes de Exodia na sua mão simultaneamente, você vence o duelo imediatamente. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(61, "Braço Direito de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(62, "Braço Esquerdo de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(63, "Perna Direita de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(64, "Perna Esquerda de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO, ehTrevas = true),

        // Cartas de Invocação-Fusão
        CartaYugioh(65, "Polimerização (Polymerization)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POLIMERIZACAO", "Envia monstros materiais da sua mão ou campo ao cemitério para Invocar por Invocação-Fusão um monstro do seu Deck Adicional sem gastar Invocação Normal."),
        CartaYugioh(66, "Dragão Caveira Negro (Fusão)", TipoCartaYugioh.MONSTRO, 9, 3200, 2500, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos.", TipoMonstroYugioh.DRAGAO, ehFusao = true, ehTrevas = true),

        // Cartas Oficiais de Remoção de Magias e Armadilhas
        CartaYugioh(67, "Tufão Espacial Místico (MST)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MST", "Magia Rápida: escolha 1 carta de Magia ou Armadilha no campo do oponente (face para cima, baixada oculta ou Magia de Campo) e destrua esse alvo.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(68, "Espanador de Penas da Harpia", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPANADOR_HARPIA", "Destrói todas as cartas de Magia e Armadilha que o oponente controla (incluindo Magia de Campo). Limitada a 1 cópia por Deck."),
        CartaYugioh(69, "Remover Armadilha (Remove Trap)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_REMOVER_ARMADILHA", "Escolha 1 carta de Armadilha face para cima no campo do oponente (como Tabuleiro do Destino ou Parede de Espelhos) e destrua esse alvo."),

        // Cartas Oficiais do Tabuleiro do Destino (Yami Bakura — Mensagens Espirituais reais + Santuário Negro)
        CartaYugioh(70, "Mensagem Espiritual \"I\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_I", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (1ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(71, "Mensagem Espiritual \"N\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_N", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (2ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(72, "Mensagem Espiritual \"A\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_A", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (3ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(73, "Mensagem Espiritual \"L\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_L", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (4ª mensagem da sequência I-N-A-L). Ao entrar em campo com F-I-N-A, você vence o duelo!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(74, "Santuário Negro (Dark Sanctuary)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SANTUARIO_NEGRO", "Magia de Campo: permite colocar Mensagens Espirituais nas Zonas de Monstros (imunes a efeitos e ataques, sem bloquear ataques diretos). Quando um monstro do oponente declara ataque: gire uma moeda; se sair cara, nega o ataque e causa metade do ATK dele como dano ao oponente.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),

        // Cartas Oficiais Faltantes dos Decks Clássicos
        CartaYugioh(75, "Paladino Negro (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2900, 2400, "PALADINO_NEGRO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Mago Negro e Buster Blader. Ganha 500 de ATK para cada monstro Dragão nos campos e nos Cemitérios de ambos os jogadores.", TipoMonstroYugioh.MAGO, ehFusao = true, ehTrevas = true),
        CartaYugioh(76, "Flauta de Invocação de Dragões", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FLAUTA_DRAGOES", "Enquanto Senhor dos Dragões estiver face para cima em campo: Invoca Especialmente até 2 monstros do tipo Dragão da sua mão (sem tributo)."),
        CartaYugioh(77, "Dragão Bebê (Baby Dragon)", TipoCartaYugioh.MONSTRO, 3, 1200, 700, null, "Pequeno dragão parceiro do Mago do Tempo na fusão do Dragão Milenar.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(78, "Dragão Milenar (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Mago do Tempo e Dragão Bebê.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(79, "Egoísta Elegante (Elegant Egotist)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EGOISTA_ELEGANTE", "Se houver uma Dama Harpia face para cima em campo: Invoca Especialmente 1 Irmãs de Harpia ou 1 Dama Harpia da sua mão ou do seu Deck."),
        CartaYugioh(80, "Campo de Caça das Harpias", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CAMPO_HARPIAS", "Magia de Campo: todos os monstros Besta Alada ganham +200 ATK e +200 DEF. Quando Dama Harpia ou Irmãs de Harpia é Invocada Normalmente ou Especialmente: destrói 1 carta de Magia ou Armadilha do oponente.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(81, "Sereia Toon (Toon Mermaid)", TipoCartaYugioh.MONSTRO, 4, 1400, 1500, null, "Não pode ser Invocada Normalmente/Baixada. Invocada Especialmente da mão sem tributo enquanto você controla Mundo Toon. Não ataca no turno em que entra; pague 500 LP para atacar. Destruída se Mundo Toon for destruído.", TipoMonstroYugioh.AQUA, ehToon = true),
        CartaYugioh(82, "Índice de Conteúdo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INDICE_TOON", "Adicione 1 carta Toon (Mundo Toon ou monstro Toon) do seu Deck à sua mão."),
        CartaYugioh(83, "Herói Elemental Trovão Gigante (Fusão)", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "TROVAO_GIGANTE", "Monstro de Fusão do Deck Adicional: exige Polimerização, Herói Elemental Sparkman e Herói Elemental Clayman. Uma vez por turno: descarte 1 carta para destruir 1 monstro face para cima do oponente com ATK original menor que o ATK atual deste card.", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(84, "Sangan", TipoCartaYugioh.MONSTRO, 3, 1000, 600, "SANGAN", "Atributo Trevas (1000 ATK). Quando enviado do campo ao Cemitério: adicione 1 monstro com 1500 ou menos de ATK do seu Deck à sua mão (1 vez por turno).", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(85, "Invocação Dupla (Double Summon)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INVOCACAO_DUPLA", "Você pode realizar até 2 Invocações Normais ou Baixar neste turno em vez de apenas 1."),

        // Fusões Clássicas de Matadores/Mestres de Dragões + Ritual do Lustro Negro + Magias Clássicas
        CartaYugioh(86, "Gaia, o Cavaleiro Impetuoso", TipoCartaYugioh.MONSTRO, 7, 2300, 2100, null, "Cavaleiro lendário cuja montaria corre mais rápido que o vento. Material de Gaia, o Matador de Dragões.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(87, "Maldição do Dragão", TipoCartaYugioh.MONSTRO, 5, 2000, 1500, null, "Dragão sombrio das trevas. Material de Gaia, o Matador de Dragões e de Buster Blader Destruidor de Dragões.", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(88, "Gaia, o Matador de Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2600, 2100, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Gaia o Cavaleiro Impetuoso e Maldição do Dragão.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(89, "Buster Blader, o Espadachim Destruidor de Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2800, 2500, "BUSTER_DESTRUIDOR_DRAGOES", "Monstro de Fusão do Deck Adicional: exige Polimerização, Buster Blader e 1 monstro Dragão. Não pode atacar diretamente. Ganha +1000 ATK/DEF por cada Dragão no campo ou Cemitério do oponente, muda Dragões rivais para Defesa e causa dano perfurante.", TipoMonstroYugioh.GUERREIRO, ehFusao = true),
        CartaYugioh(90, "Soldado do Lustro Negro (Ritual)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "SOLDADO_LUSTRO_NEGRO", "Monstro de Ritual: Invocado com Ritual do Lustro Negro tributando níveis somados >= 8 da mão ou campo. Material de Cavaleiro Mestre dos Dragões.", TipoMonstroYugioh.GUERREIRO, ehRitual = true),
        CartaYugioh(91, "Ritual do Lustro Negro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RITUAL_LUSTRO_NEGRO", "Magia de Ritual: tributa monstros da sua mão ou campo cuja soma dos Níveis seja 8 ou mais para Invocar por Invocação-Ritual Soldado do Lustro Negro da sua mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RITUAL),
        CartaYugioh(92, "Cavaleiro Mestre dos Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 12, 5000, 5000, "CAVALEIRO_MESTRE_DRAGOES", "Monstro de Fusão do Deck Adicional: exige Polimerização (ou Espelho do Dragão), Soldado do Lustro Negro e Dragão Branco Supremo. Ganha +500 ATK por cada outro monstro Dragão que você controla.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(93, "Espelho do Dragão (Dragon's Mirror)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPELHO_DRAGAO", "Invoca por Invocação-Fusão 1 Monstro de Fusão do Tipo Dragão do seu Deck Adicional banindo os materiais de Fusão do seu campo ou Cemitério."),
        CartaYugioh(94, "Desfazer Magia (De-Spell)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_DESFAZER_MAGIA", "Escolha 1 carta de Magia face para cima ou 1 carta baixada oculta no campo do oponente; se for baixada, revela-a e destrói se for uma Magia."),
        CartaYugioh(95, "Mil Facas (Thousand Knives)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MIL_FACAS", "Se você controla Mago Negro face para cima: escolha 1 monstro do oponente e destrua esse alvo."),
        CartaYugioh(96, "Explosão Branca de Destruição", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EXPLOSAO_BRANCA", "Se você controla Dragão Branco de Olhos Azuis face para cima: destrói todos os monstros do oponente. Dragões Brancos que você controla não podem atacar neste turno."),
        CartaYugioh(97, "Bola de Fogo Infernal", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_BOLA_FOGO_INFERNAL", "Se você controla Dragão Negro de Olhos Vermelhos face para cima: causa 2400 de dano direto ao oponente. Esse Dragão Negro não pode atacar neste turno."),

        // =====================================================================
        // NOVAS CARTAS OFICIAIS VARIADAS (IDs 98 a 159 — APENAS ACRÉSCIMO!)
        // Cobre TODOS os tipos e subtipos oficiais Konami:
        // Monstros: Normal, Efeito, Ritual, Fusão, Sincro, Xyz, Pêndulo, Link
        // Habilidades: Virar (Flip), Toon, Espírito, União, Gêmeos, Regulador
        // Magias: Normal, Rápida, Contínua, Equipamento, Campo, Ritual
        // Armadilhas: Normal, Contínua, Resposta (Counter)
        // =====================================================================

        // Novos Monstros Normais Clássicos e Variados (diversos Tipos de Monstro)
        CartaYugioh(98, "Dragão Branco de Olhos Azuis Toon", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, null, "Monstro Toon lendário do Pegasus! Invocado Especialmente da mão tributando 2 monstros enquanto você controla Mundo Toon. Não ataca no turno em que entra; pague 500 LP para atacar.", TipoMonstroYugioh.DRAGAO, ehToon = true),
        CartaYugioh(99, "Guardião Celta (Celtic Guardian)", TipoCartaYugioh.MONSTRO, 4, 1400, 1200, null, "Um elfo que aprendeu a manejar a espada e confunde inimigos com ataques relâmpago.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(100, "Dragão Alado, Guardião da Fortaleza nº 1", TipoCartaYugioh.MONSTRO, 4, 1400, 1200, null, "Dragão guardião clássico do Yugi que protege fortalezas nas montanhas.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(101, "Castor Guerreiro (Beaver Warrior)", TipoCartaYugioh.MONSTRO, 4, 1200, 1500, null, "Pequeno guerreiro corajoso com grande capacidade defensiva nas planícies.", TipoMonstroYugioh.BESTA_GUERREIRA),
        CartaYugioh(102, "Dragão Zumbi (Dragon Zombie)", TipoCartaYugioh.MONSTRO, 3, 1600, 0, null, "Um dragão revivido por magia sombria cujo hálito corrói armaduras.", TipoMonstroYugioh.ZUMBI, ehTrevas = true),
        CartaYugioh(103, "Sabersaurus", TipoCartaYugioh.MONSTRO, 4, 1900, 500, null, "Dinossauro feroz de nível 4 sem tributo com altíssimo poder de ataque.", TipoMonstroYugioh.DINOSSAURO),
        CartaYugioh(104, "Dragão Alexandrita (Alexandrite Dragon)", TipoCartaYugioh.MONSTRO, 4, 2000, 100, null, "Dragão revestido de joias raríssimas com 2000 de ataque sem exigir tributo.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(105, "Grande Tubarão Branco (Great White)", TipoCartaYugioh.MONSTRO, 4, 1600, 800, null, "Predador implacável dos oceanos.", TipoMonstroYugioh.PEIXE),
        CartaYugioh(106, "Gagagigo", TipoCartaYugioh.MONSTRO, 4, 1850, 1000, null, "Réptil guerreiro que recebeu poderes sombrios para proteger seus aliados.", TipoMonstroYugioh.REPTIL),

        // Monstros Virar (Flip), Espírito (Spirit), Gêmeos (Gemini), União (Union) e Reguladores (Tuner)
        CartaYugioh(107, "Inseto Devorador de Homens (Man-Eater Bug)", TipoCartaYugioh.MONSTRO, 2, 450, 600, "VIRAR_MAN_EATER", "VIRAR: Escolha 1 monstro no campo do oponente e destrua esse alvo!", TipoMonstroYugioh.INSETO, ehVirar = true),
        CartaYugioh(108, "Mago da Fé (Magician of Faith)", TipoCartaYugioh.MONSTRO, 1, 300, 400, "VIRAR_MAGO_FE", "VIRAR: Escolha 1 Carta de Magia no seu Cemitério e adicione-a de volta à sua mão!", TipoMonstroYugioh.MAGO, ehVirar = true),
        CartaYugioh(109, "Soldado Pinguim (Penguin Soldier)", TipoCartaYugioh.MONSTRO, 2, 750, 500, "VIRAR_PINGUIM", "VIRAR: Devolve 1 monstro do campo do oponente de volta à mão dele!", TipoMonstroYugioh.AQUA, ehVirar = true),
        CartaYugioh(110, "Tsukuyomi (Espírito)", TipoCartaYugioh.MONSTRO, 4, 1100, 1400, "SPIRIT_TSUKUYOMI", "Monstro Espírito: não pode ser Invocado Especialmente. Ao ser Invocado Normalmente, vira 1 monstro face para cima do oponente para Defesa oculta. Retorna à sua mão na Fase Final.", TipoMonstroYugioh.MAGO, ehTrevas = true, ehEspirito = true),
        CartaYugioh(111, "Susa, o Soldado (Espírito)", TipoCartaYugioh.MONSTRO, 4, 2000, 1600, "SPIRIT_SUSA", "Monstro Espírito de 2000 ATK sem tributo: não pode ser Invocado Especialmente e retorna automaticamente à sua mão durante a Fase Final.", TipoMonstroYugioh.TROVAO, ehEspirito = true),
        CartaYugioh(112, "Cavaleiro da Chama Pesada (Gêmeos)", TipoCartaYugioh.MONSTRO, 4, 1800, 200, "GEMEOS_CHAMA", "Monstro Gêmeos: começa como Normal e libera seu poder para destruir monstros Invocados Especialmente em batalha.", TipoMonstroYugioh.ZUMBI, ehGemeos = true),
        CartaYugioh(113, "Herói Elemental Neos Alius (Gêmeos)", TipoCartaYugioh.MONSTRO, 4, 1900, 1300, "GEMEOS_NEOS_ALIUS", "Monstro Gêmeos Herói Elemental de 1900 ATK sem tributo; combina com Arranha-Céu.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true, ehGemeos = true),
        CartaYugioh(114, "Plataforma de Suporte Mecânico Pesado (União)", TipoCartaYugioh.MONSTRO, 3, 500, 500, "UNIAO_MECH", "Monstro União: na Fase Principal, pode conceder +500 ATK e +500 DEF permanentes a 1 monstro Máquina seu em campo (1 vez por turno).", TipoMonstroYugioh.MAQUINA, ehTrevas = true, ehUniao = true),
        CartaYugioh(115, "Sincron Sucata (Junk Synchron)", TipoCartaYugioh.MONSTRO, 3, 1300, 500, "REGULADOR_SUCATA", "Monstro Regulador (Tuner) Nível 3 para Invocação-Sincro! Ao ser Invocado Normalmente, revive 1 monstro de Nível 2 ou menor do seu Cemitério em Defesa.", TipoMonstroYugioh.GUERREIRO, ehTrevas = true, ehRegulador = true),
        CartaYugioh(116, "Dragão Detrito (Debris Dragon)", TipoCartaYugioh.MONSTRO, 4, 1000, 2000, "REGULADOR_DETRITO", "Monstro Regulador (Tuner) Nível 4 com 2000 DEF, ideal para Invocação-Sincro de Dragão Poeira Estelar e Dragão da Rosa Negra.", TipoMonstroYugioh.DRAGAO, ehRegulador = true),
        CartaYugioh(117, "Rosa, Guerreira da Vingança (Regulador)", TipoCartaYugioh.MONSTRO, 4, 1600, 600, "REGULADOR_ROSA", "Monstro Regulador (Tuner) Nível 4 ofensivo; causa 300 de dano extra ao oponente quando inflige dano de batalha.", TipoMonstroYugioh.GUERREIRO, ehRegulador = true),

        // Monstros Pêndulo (Pendulum)
        CartaYugioh(118, "Mago Observador das Estrelas (Pêndulo)", TipoCartaYugioh.MONSTRO, 5, 1200, 2400, "PENDULO_ESCALA", "Monstro Pêndulo de Escala 1: pode ser ativado na Zona de Magia como Escala Pêndulo 1 ou invocado como monstro.", TipoMonstroYugioh.MAGO, ehTrevas = true, ehPendulo = true, escalaPendulo = 1),
        CartaYugioh(119, "Mago Observador do Tempo (Pêndulo)", TipoCartaYugioh.MONSTRO, 3, 1200, 600, "PENDULO_ESCALA", "Monstro Pêndulo de Escala 8: pode ser ativado na Zona de Magia como Escala Pêndulo 8 para permitir Invocação-Pêndulo de monstros da mão!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehPendulo = true, escalaPendulo = 8),
        CartaYugioh(120, "Dragão Pêndulo de Olhos Anômalos", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, "ODD_EYES_PENDULUM", "Monstro Pêndulo de Escala 4: pode ser ativado como Escala Pêndulo 4 ou invocado como monstro; dobra o dano de batalha que causa contra monstros do oponente!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehPendulo = true, escalaPendulo = 4),

        // Mais Monstros de Ritual e Efeito Variados (Fada, Psíquico, Wyrm, Planta, Piro, Serpente Marinha, Ciberso, Ilusão)
        CartaYugioh(121, "Mago do Caos Negro (Ritual)", TipoCartaYugioh.MONSTRO, 8, 2800, 2600, "MAGO_CAOS_NEGRO", "Monstro de Ritual clássico do Yugi: invocado com Ritual de Magia Negra ou Forma do Caos tributando níveis somados >= 8.", TipoMonstroYugioh.MAGO, ehTrevas = true, ehRitual = true),
        CartaYugioh(122, "Dragão do Caos Máximo de Olhos Azuis (Ritual)", TipoCartaYugioh.MONSTRO, 8, 4000, 0, "CAOS_MAXIMO", "Monstro de Ritual do Kaiba: invocado com Forma do Caos tributando níveis >= 8. Não pode ser escolhido como alvo de efeitos e causa dano perfurante DOBRADO contra monstros em Defesa!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehRitual = true),
        CartaYugioh(123, "Anjo Brilhante (Shining Angel)", TipoCartaYugioh.MONSTRO, 4, 1400, 800, "ANJO_BRILHANTE", "Monstro Fada: quando destruído em batalha, recupera 500 LP para você.", TipoMonstroYugioh.FADA),
        CartaYugioh(124, "Mago Ciberso (Cyberse Wizard)", TipoCartaYugioh.MONSTRO, 4, 1800, 800, "MAGO_CIBERSO", "Monstro Ciberso de 1800 ATK: uma vez por turno, pode mudar 1 monstro em Ataque do oponente para Defesa.", TipoMonstroYugioh.CIBERSO),
        CartaYugioh(125, "Valquíria do Mago (Magician's Valkyria)", TipoCartaYugioh.MONSTRO, 4, 1600, 1800, "VALQUIRIA_MAGO", "Enquanto face para cima, fortalece sua defesa mágica com +200 ATK para cada outro Mago em seu campo.", TipoMonstroYugioh.MAGO),
        CartaYugioh(126, "Comandante Psíquico (Psychic Commander)", TipoCartaYugioh.MONSTRO, 3, 1400, 800, "REGULADOR_PSIQUICO", "Monstro Psíquico Regulador (Tuner) Nível 3 versátil para Invocações Sincro e Xyz de Classe 3.", TipoMonstroYugioh.PSIQUICO, ehRegulador = true),
        CartaYugioh(127, "Dragão Armado Metafísico (Wyrm)", TipoCartaYugioh.MONSTRO, 7, 2800, 1000, null, "Ser espiritual do tipo Wyrm envolto em luz etérea e ataque poderoso.", TipoMonstroYugioh.WYRM),
        CartaYugioh(128, "Gigaplant (Gêmeos)", TipoCartaYugioh.MONSTRO, 6, 2400, 1200, "GEMEOS_GIGAPLANT", "Monstro Planta Gêmeos de 1 tributo com 2400 ATK.", TipoMonstroYugioh.PLANTA, ehGemeos = true),
        CartaYugioh(129, "Dragão da Chama Solar (Solar Flare Dragon)", TipoCartaYugioh.MONSTRO, 4, 1500, 1000, "SOLAR_FLARE", "Monstro Piro: durante cada sua Fase Final, causa 500 de dano direto aos Pontos de Vida do oponente!", TipoMonstroYugioh.PIRO),
        CartaYugioh(130, "Guerreiro Serpente Marinha das Trevas", TipoCartaYugioh.MONSTRO, 4, 1800, 1500, null, "Guardião abissal do tipo Serpente Marinha de 1800 ATK sem tributo.", TipoMonstroYugioh.SERPENTE_MARINHA, ehTrevas = true),
        CartaYugioh(131, "Mago do Pesadelo (Nightmare Magician)", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, "MAGO_ILUSAO", "Monstro do tipo Ilusão: ao atacar um monstro do oponente, reduz o ATK do defensor em 500 pontos durante o combate!", TipoMonstroYugioh.ILUSAO, ehTrevas = true),

        // Monstros do Deck Adicional: SINCRO (Synchro), XYZ e LINK
        CartaYugioh(132, "Dragão Poeira Estelar (Stardust Dragon)", TipoCartaYugioh.MONSTRO, 8, 2500, 2000, "SINCRO_STARDUST", "Monstro Sincro (Deck Adicional): 1 Regulador + 1 ou mais não-Reguladores com soma de níveis igual a 8. Pode se sacrificar para proteger seus monstros contra efeitos destrutivos.", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(133, "Guerreiro Sucata (Junk Warrior)", TipoCartaYugioh.MONSTRO, 5, 2300, 1300, "SINCRO_JUNK", "Monstro Sincro (Deck Adicional): 1 Regulador + 1 ou mais não-Reguladores com soma de níveis igual a 5. Ganha bônus de ATK pelos seus monstros de Nível 2 ou menor em campo.", TipoMonstroYugioh.GUERREIRO, ehTrevas = true, ehSincro = true),
        CartaYugioh(134, "Dragão da Rosa Negra (Black Rose Dragon)", TipoCartaYugioh.MONSTRO, 7, 2400, 1800, "SINCRO_BLACK_ROSE", "Monstro Sincro (Deck Adicional): 1 Regulador + 1 ou mais não-Reguladores com soma de níveis igual a 7. Ao entrar em campo, pode destruir todas as cartas de Magia e Armadilha do oponente!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(135, "Número 39: Utopia (Xyz)", TipoCartaYugioh.MONSTRO, 4, 2500, 2000, "XYZ_UTOPIA", "Monstro Xyz Classe 4 (Deck Adicional): 2 monstros de Nível 4 no campo. Entra com 2 matérias Xyz; quando atacado, pode desassociar 1 matéria para negar o ataque!", TipoMonstroYugioh.GUERREIRO, ehXyz = true, classeXyz = 4),
        CartaYugioh(136, "Dragão Xyz da Rebelião Negra (Xyz)", TipoCartaYugioh.MONSTRO, 4, 2500, 2000, "XYZ_REBELLION", "Monstro Xyz Classe 4 (Deck Adicional): 2 monstros de Nível 4 no campo. Uma vez por turno, desassocie 1 matéria Xyz: reduz pela metade o ATK de 1 monstro do oponente e soma esse valor ao ATK deste dragão!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehXyz = true, classeXyz = 4),
        CartaYugioh(137, "Número 17: Dragão Leviatã (Xyz)", TipoCartaYugioh.MONSTRO, 3, 2000, 0, "XYZ_LEVIATHAN", "Monstro Xyz Classe 3 (Deck Adicional): 2 monstros de Nível 3 no campo. Uma vez por turno, desassocie 1 matéria Xyz para ganhar +500 ATK permanentemente!", TipoMonstroYugioh.DRAGAO, ehXyz = true, classeXyz = 3),
        CartaYugioh(138, "Codificar Transmissor (Decode Talker - Link)", TipoCartaYugioh.MONSTRO, 0, 2300, 0, "LINK_DECODE", "Monstro Link-3 (Deck Adicional): exige 3 monstros no campo (ou 2 incluindo Link-2). Nunca vai para Defesa; ganha +500 ATK por cada outro monstro seu em campo!", TipoMonstroYugioh.CIBERSO, ehTrevas = true, ehLink = true, valorLink = 3),
        CartaYugioh(139, "Aranha Link (Link Spider - Link)", TipoCartaYugioh.MONSTRO, 0, 1000, 0, "LINK_SPIDER", "Monstro Link-1 (Deck Adicional): exige apenas 1 Monstro Normal em campo. Permite Invocar Especialmente 1 Monstro Normal Nível 4 ou menor da mão!", TipoMonstroYugioh.CIBERSO, ehLink = true, valorLink = 1),
        CartaYugioh(140, "Cavaleiro Pesadelo Fênix (Knightmare Phoenix - Link)", TipoCartaYugioh.MONSTRO, 0, 1900, 0, "LINK_PHOENIX", "Monstro Link-2 (Deck Adicional): exige 2 monstros com nomes diferentes em campo. Ao ser Invocado-Link, destrói 1 Magia ou Armadilha do oponente!", TipoMonstroYugioh.DEMONIO, ehLink = true, valorLink = 2),

        // Novas Magias de TODOS os Subtipos (Equipamento, Rápida, Ritual, Campo, Contínua, Normal)
        CartaYugioh(141, "Machado do Desespero (Axe of Despair)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EQUIP_MACHADO", "Magia de Equipamento: equipa-se a 1 monstro seu face para cima concedendo +1000 de ATK!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO),
        CartaYugioh(142, "Unidos Resistiremos (United We Stand)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EQUIP_UNIDOS", "Magia de Equipamento: equipa-se a 1 monstro seu concedendo +800 ATK e +800 DEF por cada monstro face para cima que você controla!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO),
        CartaYugioh(143, "Poder do Mago (Mage Power)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EQUIP_MAGE", "Magia de Equipamento: equipa-se a 1 monstro seu concedendo +500 ATK e +500 DEF por cada Magia ou Armadilha que você controla!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO),
        CartaYugioh(144, "Livro da Lua (Book of Moon)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_LIVRO_LUA", "Magia Rápida: escolha 1 monstro face para cima do oponente (exceto Link) e coloque-o em Posição de Defesa oculta!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(145, "Investida Imprudente (Rush Recklessly)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INVESTIDA", "Magia Rápida: escolha 1 monstro seu face para cima; ele ganha +700 ATK até o final do turno!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(146, "Forma do Caos (Chaos Form)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RITUAL_CAOS", "Magia de Ritual: tributa monstros da mão ou campo com soma de níveis >= 8 para Invocar por Ritual Dragão do Caos Máximo de Olhos Azuis ou Mago do Caos Negro da sua mão!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RITUAL),
        CartaYugioh(147, "Ritual de Magia Negra (Black Magic Ritual)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RITUAL_MAGIA_NEGRA", "Magia de Ritual: tributa monstros da mão ou campo com soma de níveis >= 8 para Invocar por Ritual Mago do Caos Negro da sua mão!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RITUAL),
        CartaYugioh(148, "Yami (Trevas)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CAMPO_YAMI", "Magia de Campo: todos os monstros Mago e Demônio ganham +200 ATK e +200 DEF; monstros Fada perdem 200 ATK e DEF.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(149, "Montanha (Mountain)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CAMPO_MONTANHA", "Magia de Campo: todos os monstros Dragão, Besta Alada e Trovão ganham +200 ATK e +200 DEF.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(150, "Solidariedade (Solidarity)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SOLIDARIEDADE", "Magia Contínua: enquanto todos os seus monstros face para cima em campo forem do mesmo Tipo, eles ganham +800 ATK!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(151, "Fissura (Fissure)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FISSURA", "Magia Normal: destrói o monstro face para cima do oponente que tiver o menor ATK no campo."),
        CartaYugioh(152, "Troca de Coração (Change of Heart)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_TROCA_CORACAO", "Magia Normal (Limitada a 1 cópia): toma o controle de 1 monstro do oponente até o final deste turno!"),

        // Novas Armadilhas de TODOS os Subtipos (Resposta/Counter, Contínua, Normal)
        CartaYugioh(153, "Julgamento Solene (Solemn Judgment)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_JULGAMENTO_SOLENE", "Armadilha de Resposta (Counter Trap): quando o oponente invoca um monstro, pague metade dos seus LP para anular e destruir o monstro imediatamente!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RESPOSTA),
        CartaYugioh(154, "Suborno Sombrio (Dark Bribe)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_SUBORNO_SOMBRIO", "Armadilha de Resposta (Counter Trap): quando o oponente ativa uma Carta de Magia, anula e destrói essa Magia, e o oponente compra 1 carta!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RESPOSTA),
        CartaYugioh(155, "Sete Ferramentas do Bandido", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_SETE_FERRAMENTAS", "Armadilha de Resposta (Counter Trap): pague 1000 LP para anular e destruir uma Armadilha do oponente quando ela tentar ativar!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RESPOSTA),
        CartaYugioh(156, "Chamado dos Assombrados (Call of the Haunted)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_CHAMADO_ASSOMBRADOS", "Armadilha Contínua: a partir do turno seguinte ao que foi baixada, ative face para cima para Invocar Especialmente o monstro mais forte do seu Cemitério em Posição de Ataque!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(157, "Tributo Torrencial (Torrential Tribute)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_TRIBUTO_TORRENCIAL", "Armadilha Normal: quando o oponente invoca um monstro, destrói TODOS os monstros no campo de ambos os jogadores!"),
        CartaYugioh(158, "Dispositivo de Evacuação Obrigatória", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_EVACUACAO", "Armadilha Normal: quando um monstro do oponente declara ataque, devolve o atacante diretamente para a mão do dono!"),
        CartaYugioh(159, "Armadura Sakuretsu (Sakuretsu Armor)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_SAKURETSU", "Armadilha Normal: quando um monstro do oponente declara ataque, destrói o monstro atacante!"),

        // =====================================================================
        // EXPANSÃO ADITIVA DE CARTAS LENDÁRIAS DA INTERNET (IDs 160 a 240)
        // Todas as 159 cartas anteriores foram 100% preservadas!
        // =====================================================================

        // Heróis Elementais completos + GX Clássicos (IDs 160 a 167)
        CartaYugioh(160, "Herói Elemental Avian", TipoCartaYugioh.MONSTRO, 3, 1000, 1000, null, "Herói Elemental alado que domina os céus. Material de Homem-Chama Alado.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(161, "Herói Elemental Burstinatrix", TipoCartaYugioh.MONSTRO, 3, 1200, 800, null, "Heroína Elemental que manipula chamas intensas. Material de Homem-Chama Alado.", TipoMonstroYugioh.PIRO, ehHeroiElemental = true),
        CartaYugioh(162, "Herói Elemental Bubbleman", TipoCartaYugioh.MONSTRO, 4, 800, 1200, "HERO_BUBBLEMAN", "Herói Elemental: quando invocado com a mão vazia, compra 2 cartas do seu Deck!", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(163, "Herói Elemental Stratos", TipoCartaYugioh.MONSTRO, 4, 1800, 300, "HERO_STRATOS", "Herói Elemental: ao ser Invocado Normalmente, adiciona 1 monstro Herói Elemental do seu Deck à sua mão!", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(164, "Herói Elemental Homem-Chama Alado (Fusão)", TipoCartaYugioh.MONSTRO, 6, 2100, 1200, "HERO_FLAME_WINGMAN", "Monstro de Fusão (Deck Adicional): Avian + Burstinatrix. Quando destrói um monstro em batalha, causa dano extra ao oponente igual ao ATK original do monstro destruído!", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(165, "Herói Elemental Homem-Chama Brilhante (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2500, 2100, "HERO_SHINING_FLARE", "Monstro de Fusão (Deck Adicional): Homem-Chama Alado + Sparkman. Ganha +300 ATK por cada Herói Elemental no seu Cemitério e causa dano extra ao destruir em batalha!", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(166, "Kuriboh Alado (Winged Kuriboh)", TipoCartaYugioh.MONSTRO, 1, 300, 200, "KURIBOH", "Efeito rápido da mão: durante o cálculo de dano de um ataque do oponente, descarte esta carta da mão para anular todo o dano de batalha!", TipoMonstroYugioh.FADA),
        CartaYugioh(167, "Golem de Mecanismo Antigo (Ancient Gear Golem)", TipoCartaYugioh.MONSTRO, 8, 3000, 3000, "ANCIENT_GEAR_GOLEM", "Causa dano perfurante contra monstros em Defesa e impede o oponente de ativar Armadilhas quando declara ataque!", TipoMonstroYugioh.MAQUINA),

        // Clássicos de Yugi, Kaiba, Joey e Pegasus (IDs 168 a 190)
        CartaYugioh(168, "Alfa, o Guerreiro Magnético", TipoCartaYugioh.MONSTRO, 4, 1400, 1700, null, "Um dos três Guerreiros Magnéticos clássicos do Yugi.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(169, "Beta, o Guerreiro Magnético", TipoCartaYugioh.MONSTRO, 4, 1700, 1600, null, "Um dos três Guerreiros Magnéticos clássicos do Yugi.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(170, "Gama, o Guerreiro Magnético", TipoCartaYugioh.MONSTRO, 4, 1500, 1800, null, "Um dos três Guerreiros Magnéticos clássicos do Yugi.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(171, "Valkyrion, o Guerreiro Magna", TipoCartaYugioh.MONSTRO, 8, 3500, 3850, "VALKYRION", "Guerreiro Magnético supremo de 3500 ATK e 3850 DEF! Pode ser invocado com 2 tributos ou reunindo os Guerreiros Magnéticos.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(172, "Guardião do Portão (Gate Guardian)", TipoCartaYugioh.MONSTRO, 11, 3750, 3400, "GATE_GUARDIAN", "Colosso lendário de 3750 ATK e 3400 DEF formado pelos guardiões Sanga, Kazejin e Suijin.", TipoMonstroYugioh.GUERREIRO, ehTrevas = true),
        CartaYugioh(173, "Mago Negro do Caos (Dark Magician of Chaos)", TipoCartaYugioh.MONSTRO, 8, 2800, 2600, "DMOC", "Ao ser Invocado Normalmente: recupera 1 Carta de Magia do seu Cemitério para a mão!", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(174, "Mago Silencioso (Silent Magician)", TipoCartaYugioh.MONSTRO, 4, 1000, 1000, "SILENT_MAGICIAN", "Ganha +500 de ATK para cada carta na sua mão!", TipoMonstroYugioh.MAGO),
        CartaYugioh(175, "Espadachim Silencioso (Silent Swordsman)", TipoCartaYugioh.MONSTRO, 4, 1000, 1000, "SILENT_SWORDSMAN", "Ganha +500 de ATK permanentemente em cada Fase de Espera!", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(176, "Soldado do Lustro Negro - Enviado do Princípio", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "BLS_ENVIADO", "Guerreiro lendário do Caos com 3000 ATK e 2500 DEF!", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(177, "Dragão Imperador do Caos - Enviado do Fim", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "CHAOS_EMPEROR", "Dragão lendário de 3000 ATK e 2500 DEF que domina o caos!", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(178, "Dragão Branco Alternativo de Olhos Azuis", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "BLUE_EYES_ALT", "Evolução do Dragão Branco de Olhos Azuis com 3000 ATK e 2500 DEF!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(179, "Dragão de Olhos Azuis Gêmeo Explosivo (Fusão)", TipoCartaYugioh.MONSTRO, 10, 3000, 2500, "BLUE_EYES_TWIN", "Monstro de Fusão (Deck Adicional): 2 Dragões Brancos de Olhos Azuis! Não pode ser destruído em batalha!", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(180, "Dragão Espiritual de Olhos Azuis (Sincro)", TipoCartaYugioh.MONSTRO, 9, 2500, 3000, "SINCRO_BLUE_EYES_SPIRIT", "Monstro Sincro Nível 9 (Deck Adicional): 1 Regulador + 1 ou mais não-Reguladores com soma 9!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(181, "Dragão de Cinco Cabeças (Five-Headed Dragon - Fusão)", TipoCartaYugioh.MONSTRO, 12, 5000, 5000, "FIVE_HEADED_DRAGON", "Monstro de Fusão (Deck Adicional): exige Polimerização ou Espelho do Dragão e 3 monstros Dragão. Colosso de 5000 ATK / 5000 DEF!", TipoMonstroYugioh.DRAGAO, ehFusao = true, ehTrevas = true),
        CartaYugioh(182, "Dragão de Metal das Trevas de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 10, 2800, 2400, "REDMD", "Dragão poderoso de 2800 ATK: ao ser invocado, revive 1 monstro Dragão do seu Cemitério se houver zona livre!", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(183, "Dragão Meteoro Negro (Meteor Black Dragon - Fusão)", TipoCartaYugioh.MONSTRO, 8, 3500, 2000, "MONSTRO_FUSAO", "Monstro de Fusão (Deck Adicional): Dragão Negro de Olhos Vermelhos + Dragão Meteoro! 3500 ATK / 2000 DEF.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(184, "Dragão Meteoro (Meteor Dragon)", TipoCartaYugioh.MONSTRO, 6, 1800, 2000, null, "Dragão que caiu dos céus como um meteoro. Material de Fusão do Dragão Meteoro Negro.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(185, "Dragão Cibernético Duplo (Cyber Twin Dragon - Fusão)", TipoCartaYugioh.MONSTRO, 8, 2800, 2100, "CYBER_TWIN", "Monstro de Fusão (Deck Adicional): 2 Dragões Cibernéticos! 2800 ATK / 2100 DEF.", TipoMonstroYugioh.MAQUINA, ehFusao = true),
        CartaYugioh(186, "Dragão Cibernético Infinito (Cyber Dragon Infinity - Xyz)", TipoCartaYugioh.MONSTRO, 6, 2100, 1600, "XYZ_CYBER_INFINITY", "Monstro Xyz Classe 6 (Deck Adicional): 2 monstros de Nível 6! Ganha +200 ATK por cada matéria Xyz acoplada!", TipoMonstroYugioh.MAQUINA, ehXyz = true, classeXyz = 6),
        CartaYugioh(187, "Renunciado (Relinquished - Ritual)", TipoCartaYugioh.MONSTRO, 1, 0, 0, "RELINQUISHED", "Monstro de Ritual do Pegasus: invocado com Ritual da Ilusão Negra tributando qualquer monstro. Absorve o ATK e DEF do monstro mais forte do oponente!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehRitual = true),
        CartaYugioh(188, "Ritual da Ilusão Negra (Black Illusion Ritual)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RITUAL_ILUSAO", "Magia de Ritual: tributa 1 monstro da mão ou campo (Nível 1 ou mais) para Invocar por Ritual Renunciado da sua mão!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RITUAL),
        CartaYugioh(189, "Mil-Olhos Restritos (Thousand-Eyes Restrict - Fusão)", TipoCartaYugioh.MONSTRO, 1, 0, 0, "THOUSAND_EYES", "Monstro de Fusão (Deck Adicional): Renunciado + Ídolo dos Mil Olhos! Absorve o poder do monstro mais forte do oponente ao entrar!", TipoMonstroYugioh.MAGO, ehFusao = true, ehTrevas = true),
        CartaYugioh(190, "Ídolo dos Mil Olhos (Thousand-Eyes Idol)", TipoCartaYugioh.MONSTRO, 1, 0, 0, null, "Entidade misteriosa usada na fusão de Mil-Olhos Restritos.", TipoMonstroYugioh.MAGO, ehTrevas = true),

        // Exodia Evoluído, Lendários, Hand Traps, Pêndulos, Sincros, Xyz e Links Icônicos (IDs 191 a 215)
        CartaYugioh(191, "Exodia Necross", TipoCartaYugioh.MONSTRO, 4, 1800, 0, "EXODIA_NECROSS", "Ganha +500 de ATK por cada peça de Exodia no seu Cemitério!", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(192, "O Exódia Lendário Encarnado", TipoCartaYugioh.MONSTRO, 10, 0, 0, "EXODIA_INCARNADO", "Ganha 1000 de ATK para cada peça de Exodia no seu Cemitério! Não pode ser escolhido como alvo de efeitos.", TipoMonstroYugioh.MAGO, ehTrevas = true),
        CartaYugioh(193, "Dragão Arco-Íris (Rainbow Dragon)", TipoCartaYugioh.MONSTRO, 10, 4000, 0, "RAINBOW_DRAGON", "Dragão Cristalino lendário de 4000 ATK vindo do Yu-Gi-Oh! GX!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(194, "Dragão Armado LV7 (Armed Dragon LV7)", TipoCartaYugioh.MONSTRO, 7, 2800, 1000, "ARMED_DRAGON_LV7", "Dragão evoluído de Chazz Princeton com 2800 ATK!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(195, "Dragão do Julgamento (Judgment Dragon)", TipoCartaYugioh.MONSTRO, 8, 3000, 2600, "JUDGMENT_DRAGON", "Dragão Luminoso supremo com 3000 ATK e 2600 DEF!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(196, "Gorz, o Emissário das Trevas", TipoCartaYugioh.MONSTRO, 7, 2700, 2500, "GORZ", "Emissário sombrio de 2700 ATK e 2500 DEF!", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(197, "Jinzo - Senhor (Jinzo - Lord)", TipoCartaYugioh.MONSTRO, 8, 2600, 1600, "JINZO", "Enquanto estiver face para cima, cartas de Armadilha e seus efeitos no campo não podem ser ativados e são anulados!", TipoMonstroYugioh.MAQUINA, ehTrevas = true),
        CartaYugioh(198, "Dragão de Fótons de Olhos das Galáxias", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "GALAXY_EYES", "Dragão principal de Kite Tenjo (Yu-Gi-Oh! ZEXAL) com 3000 ATK e 2500 DEF!", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(199, "Florescer de Cinzas e Primavera Feliz (Ash Blossom)", TipoCartaYugioh.MONSTRO, 3, 0, 1800, "ASH_BLOSSOM", "Monstro Regulador (Tuner) Nível 3 e Hand Trap famosa: quando o oponente ativa Pote da Ganância ou Caridade Graciosa, descarte da mão automaticamente para anular!", TipoMonstroYugioh.ZUMBI, ehRegulador = true),
        CartaYugioh(200, "Ocultador de Efeitos (Effect Veiler)", TipoCartaYugioh.MONSTRO, 1, 0, 0, "EFFECT_VEILER", "Monstro Regulador (Tuner) Nível 1 clássico, versátil para Invocações Sincro de Nível 5 a 9!", TipoMonstroYugioh.MAGO, ehRegulador = true),
        CartaYugioh(201, "Coringa Acrobata Camarartista (Pêndulo)", TipoCartaYugioh.MONSTRO, 4, 1800, 100, "PENDULO_ESCALA", "Monstro Pêndulo de Escala 8 e 1800 ATK sem tributo (Yu-Gi-Oh! ARC-V)!", TipoMonstroYugioh.MAGO, ehTrevas = true, ehPendulo = true, escalaPendulo = 8),
        CartaYugioh(202, "Mago Dragão Oafdragon (Pêndulo)", TipoCartaYugioh.MONSTRO, 6, 2100, 1400, "PENDULO_ESCALA", "Monstro Pêndulo de Escala 2 (Yu-Gi-Oh! ARC-V) para combos de Invocação-Pêndulo!", TipoMonstroYugioh.MAGO, ehPendulo = true, escalaPendulo = 2),
        CartaYugioh(203, "Dragão Vermelho Arquidemônio (Sincro)", TipoCartaYugioh.MONSTRO, 8, 3000, 2000, "SINCRO_RED_DRAGON", "Monstro Sincro Nível 8 (Deck Adicional) de Jack Atlas: 1 Regulador + não-Reguladores soma 8. Ao atacar um monstro em Defesa, destrói TODOS os monstros em Defesa do oponente!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehSincro = true),
        CartaYugioh(204, "Dragão da Asa Clara Sincro (Sincro)", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, "SINCRO_CLEAR_WING", "Monstro Sincro Nível 7 (Deck Adicional): 1 Regulador + não-Reguladores soma 7. 2500 ATK / 2000 DEF!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(205, "Dragão de Asas Negras (Sincro)", TipoCartaYugioh.MONSTRO, 8, 2800, 1600, "SINCRO_BLACK_WINGED", "Monstro Sincro Nível 8 (Deck Adicional) de Crow Hogan: 1 Regulador + não-Reguladores soma 8. 2800 ATK / 1600 DEF!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehSincro = true),
        CartaYugioh(206, "Dragão da Ferramenta Elétrica (Sincro)", TipoCartaYugioh.MONSTRO, 7, 2300, 2500, "SINCRO_POWER_TOOL", "Monstro Sincro Nível 7 (Deck Adicional): 1 Regulador + não-Reguladores soma 7. 2300 ATK / 2500 DEF!", TipoMonstroYugioh.MAQUINA, ehSincro = true),
        CartaYugioh(207, "Dragão Estrela Cadente (Shooting Star Dragon - Sincro)", TipoCartaYugioh.MONSTRO, 10, 3300, 2500, "SINCRO_SHOOTING_STAR", "Monstro Sincro Nível 10 (Deck Adicional): evolução de Dragão Poeira Estelar! 1 Regulador + não-Reguladores soma 10. 3300 ATK / 2500 DEF!", TipoMonstroYugioh.DRAGAO, ehSincro = true),
        CartaYugioh(208, "Número 101: Arca da Honra Silenciosa (Xyz)", TipoCartaYugioh.MONSTRO, 4, 2100, 1000, "XYZ_101", "Monstro Xyz Classe 4 (Deck Adicional): 2 monstros Nível 4. Desassocie 2 matérias para destruir 1 monstro em Ataque do oponente!", TipoMonstroYugioh.AQUA, ehXyz = true, classeXyz = 4),
        CartaYugioh(209, "Número 107: Dragão Taquiônico de Olhos das Galáxias (Xyz)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "XYZ_107", "Monstro Xyz Classe 8 (Deck Adicional): 2 monstros Nível 8! 3000 ATK / 2500 DEF!", TipoMonstroYugioh.DRAGAO, ehXyz = true, classeXyz = 8),
        CartaYugioh(210, "Dragão Vórtice de Olhos Anômalos (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2500, 3000, "MONSTRO_FUSAO", "Monstro de Fusão (Deck Adicional): Dragão Pêndulo de Olhos Anômalos + 1 monstro Mago ou Dragão! 2500 ATK / 3000 DEF.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(211, "Codificar Transmissor de Acesso (Accesscode Talker)", TipoCartaYugioh.MONSTRO, 0, 2300, 0, "LINK_ACCESSCODE", "Monstro Link-4 (Deck Adicional): exige 3 monstros (ou 2 incluindo Link-2/Link-3). Ao ser Invocado-Link, ganha +2000 ATK permanentemente (4300 ATK)!", TipoMonstroYugioh.CIBERSO, ehTrevas = true, ehLink = true, valorLink = 4),
        CartaYugioh(212, "Dragão Carregabala (Borreload Dragon - Link)", TipoCartaYugioh.MONSTRO, 0, 3000, 0, "LINK_BORRELOAD", "Monstro Link-4 (Deck Adicional) de 3000 ATK: não pode ser escolhido como alvo de efeitos de cartas!", TipoMonstroYugioh.DRAGAO, ehTrevas = true, ehLink = true, valorLink = 4),
        CartaYugioh(213, "Apollousa, Arco da Deusa (Link)", TipoCartaYugioh.MONSTRO, 0, 2400, 0, "LINK_APOLLOUSA", "Monstro Link-4 (Deck Adicional) com 2400 ATK!", TipoMonstroYugioh.FADA, ehLink = true, valorLink = 4),
        CartaYugioh(214, "Dragão Cortador de Firewall (Firewall Dragon - Link)", TipoCartaYugioh.MONSTRO, 0, 2500, 0, "LINK_FIREWALL", "Monstro Link-4 (Deck Adicional) de 2500 ATK: ao ser Invocado-Link, devolve 1 monstro do oponente à mão!", TipoMonstroYugioh.CIBERSO, ehLink = true, valorLink = 4),
        CartaYugioh(215, "Sábio com Olhos de Azul (Sage with Eyes of Blue)", TipoCartaYugioh.MONSTRO, 1, 0, 1500, "SABIO_OLHOS_AZUIS", "Monstro Regulador (Tuner) Nível 1: ao ser Invocado Normalmente, busca 1 Dragão Branco de Olhos Azuis ou monstro Nível 1 do seu Deck!", TipoMonstroYugioh.MAGO, ehRegulador = true),

        // Novas Magias e Armadilhas Icônicas Buscadas na Internet (IDs 216 a 240)
        CartaYugioh(216, "Tempestade Pesada (Heavy Storm)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_TEMPESTADE_PESADA", "Magia Normal: destrói TODAS as Cartas de Magia e Armadilha no campo de ambos os jogadores!"),
        CartaYugioh(217, "Ciclone Cósmico (Cosmic Cyclone)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CICLONE_COSMICO", "Magia Rápida: pague 1000 LP; escolha 1 Carta de Magia ou Armadilha do oponente e bana-a!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(218, "Super Polimerização (Super Polymerization)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SUPER_POLI", "Magia Rápida: descarte 1 carta da mão para fazer uma Invocação-Fusão do Deck Adicional sem que armadilhas possam responder!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RAPIDA),
        CartaYugioh(219, "Caridade Graciosa (Graceful Charity)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CARIDADE_GRACIOSA", "Magia Normal (Limitada a 1 cópia): compre 3 cartas do seu Deck e depois descarte 2 cartas da sua mão ao Cemitério!"),
        CartaYugioh(220, "Enterro Prematuro (Premature Burial)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ENTERRO_PREMATURO", "Magia de Equipamento: pague 800 LP para Invocar Especialmente o monstro mais forte do seu Cemitério em Posição de Ataque!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO),
        CartaYugioh(221, "Sarcófago Dourado (Gold Sarcophagus)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SARCOFAGO", "Magia Normal: busca o monstro ou magia mais forte disponível do seu Deck e adiciona à sua mão!"),
        CartaYugioh(222, "Pote da Dualidade (Pot of Duality)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POTE_DUALIDADE", "Magia Normal: olha as 3 cartas do topo do Deck, adiciona a mais forte à sua mão e embaralha as outras duas de volta!"),
        CartaYugioh(223, "Portão de Monstros (Monster Gate)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_PORTAO_MONSTROS", "Magia Normal: tribute 1 monstro seu em campo; escava cartas do topo do Deck até achar um monstro invocável e o Invoca Especialmente!"),
        CartaYugioh(224, "Círculo Mágico Negro (Dark Magical Circle)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CIRCULO_NEGRO", "Magia Contínua: ao ser ativada, busca 1 Mago Negro ou Feiticeira Negra do seu Deck para a mão!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(225, "Ataque de Magia Negra (Dark Magic Attack)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ATAQUE_MAGIA_NEGRA", "Magia Normal: se você controla Mago Negro face para cima, destrói TODAS as Magias e Armadilhas que o oponente controla!"),
        CartaYugioh(226, "Cortina de Magia Negra (Dark Magic Curtain)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CORTINA_NEGRA", "Magia Normal: pague metade dos seus LP para Invocar Especialmente 1 Mago Negro diretamente do seu Deck!"),
        CartaYugioh(227, "A Melodia do Dragão que Desperta", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MELODIA_DRAGAO", "Magia Normal: descarte 1 carta da mão para adicionar até 2 monstros Dragão com 3000 ou mais de ATK do seu Deck à mão!"),
        CartaYugioh(228, "Chifre do Unicórnio (Horn of the Unicorn)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EQUIP_CHIFRE", "Magia de Equipamento: equipa-se a 1 monstro seu face para cima concedendo +700 ATK e +700 DEF!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO),
        CartaYugioh(229, "Fusão Milagrosa (Miracle Fusion)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FUSAO_MILAGROSA", "Magia Normal: Invoca por Fusão 1 Monstro de Fusão Herói Elemental banindo os materiais do seu campo ou Cemitério!"),
        CartaYugioh(230, "Arranha-Céu 2 - Cidade dos Heróis", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CIDADE_HEROIS", "Magia de Campo: ao ser ativada, Invoca Especialmente 1 monstro Herói Elemental do seu Cemitério se houver zona livre!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(231, "Anel da Destruição (Ring of Destruction)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_ANEL_DESTRUICAO", "Armadilha Normal: quando um monstro do oponente declara ataque, destrói esse monstro e causa dano igual ao ATK dele a ambos os duelistas!"),
        CartaYugioh(232, "Golpe Solene (Solemn Strike)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_GOLPE_SOLENE", "Armadilha de Resposta (Counter Trap): pague 1500 LP quando o oponente invoca um monstro para anular a invocação e destruí-lo imediatamente!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RESPOSTA),
        CartaYugioh(233, "Força Espelho Afogadora (Drowning Mirror Force)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_FORCA_AFOGADORA", "Armadilha Normal: quando o oponente declara um ataque direto, embaralha TODOS os monstros em Ataque do oponente de volta no Deck!"),
        CartaYugioh(234, "Força Espelho Flamejante (Blazing Mirror Force)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_FORCA_FLAMEJANTE", "Armadilha Normal: quando um monstro do oponente ataca, destrói todos os monstros em Ataque dele e causa metade da soma dos ATKs como dano a ambos!"),
        CartaYugioh(235, "Buraco Armadilha Sem Fundo (Bottomless Trap Hole)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_BURACO_SEM_FUNDO", "Armadilha Normal: quando o oponente invoca um monstro com 1500 ou mais de ATK, destrói e BANE esse monstro!"),
        CartaYugioh(236, "Prisão Dimensional (Dimensional Prison)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_PRISAO_DIMENSIONAL", "Armadilha Normal: quando um monstro do oponente declara ataque, BANE o monstro atacante diretamente!"),
        CartaYugioh(237, "Alma Eterna (Eternal Soul)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_ALMA_ETERNA", "Armadilha Contínua: ative no turno seguinte para Invocar Especialmente 1 Mago Negro da sua mão ou do Cemitério!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(238, "Dreno Mágico (Magic Drain)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DRENO_MAGICO", "Armadilha de Resposta (Counter Trap): anula e destrói a próxima Carta de Magia ativada pelo oponente!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.RESPOSTA),
        CartaYugioh(239, "Escudo Drenante (Draining Shield)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_ESCUDO_DRENANTE", "Armadilha Normal: quando um monstro do oponente declara ataque, nega o ataque e você ganha Pontos de Vida iguais ao ATK do atacante!"),
        CartaYugioh(240, "Decreto Real (Royal Decree)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DECRETO_REAL", "Armadilha Contínua: enquanto estiver ativa face para cima, anula os efeitos de todas as outras Armadilhas no campo!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA)
    ) + CatalogoYugiohExpansao.cartas241a360

    val cartasDeckPrincipalCatalogo: List<CartaYugioh>
        get() = todasAsCartas.filter { !it.pertenceAoDeckAdicional }

    val cartasExtraDeckPadrao: List<CartaYugioh>
        get() = todasAsCartas.filter { it.pertenceAoDeckAdicional }

    /**
     * Monta automaticamente um Deck Adicional oficial (até 15 cartas) sob medida para um Deck Principal,
     * priorizando todas as Fusões cujos materiais existem no deck escolhido e completando com Sincros, Xyz e Links úteis.
     */
    fun gerarExtraDeckParaDeck(idsDeckPrincipal: List<Int>): List<Int> {
        val conjuntoMain = idsDeckPrincipal.toSet()
        val tiposMain = idsDeckPrincipal.map { buscarCartaPorId(it).tipoMonstro }.toSet()
        val escolhidos = LinkedHashSet<Int>()

        // 1. Todas as Fusões cujos materiais específicos aparecem no deck (ou cadeia de fusão)
        for (rec in CatalogoFusoesYugioh.receitas) {
            val idsOk = rec.idsMateriaisExigidos.isEmpty() || rec.idsMateriaisExigidos.all { it in conjuntoMain || it in escolhidos }
            val tiposOk = rec.tiposMateriaisExigidos.all { it in tiposMain }
            if (idsOk && tiposOk && (rec.idsMateriaisExigidos.isNotEmpty() || rec.tiposMateriaisExigidos.isNotEmpty())) {
                escolhidos.add(rec.idMonstroFusao)
                if (escolhidos.size >= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK) break
            }
        }
        // 2. Segunda passada para fusões em cadeia (ex.: Cavaleiro Mestre dos Dragões usa Dragão Branco Supremo; Homem-Chama Brilhante usa Homem-Chama Alado)
        if (escolhidos.size < PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK) {
            for (rec in CatalogoFusoesYugioh.receitas) {
                if (rec.idMonstroFusao in escolhidos) continue
                val idsOk = rec.idsMateriaisExigidos.isNotEmpty() && rec.idsMateriaisExigidos.all { it in conjuntoMain || it in escolhidos }
                val tiposOk = rec.tiposMateriaisExigidos.all { it in tiposMain }
                if (idsOk && tiposOk) {
                    escolhidos.add(rec.idMonstroFusao)
                    if (escolhidos.size >= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK) break
                }
            }
        }
        // 3. Completa até 15 cartas com Extra Deck genérico versátil (Xyz Classe 4/3/8, Links, Sincros)
        val genericos = listOf(135, 136, 208, 288, 137, 139, 140, 138, 291, 296, 211, 132, 133, 134, 248)
        for (idGen in genericos) {
            if (escolhidos.size >= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK) break
            if (todasAsCartas.any { it.id == idGen && it.pertenceAoDeckAdicional }) {
                escolhidos.add(idGen)
            }
        }
        for (c in cartasExtraDeckPadrao) {
            if (escolhidos.size >= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK) break
            escolhidos.add(c.id)
        }
        return escolhidos.take(PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK)
    }

    // Todos os 11 Decks Predefinidos preservando 100% das cartas atuais E restaurando todos os monstros/cartas antigos (somente acréscimo, sem sobrescrever/remover nada!)
    val decksPredefinidos: List<DeckPredefinidoYugioh> = listOf(
        DeckPredefinidoYugioh(
            id = 1,
            nomeDeck = "Deck 1: Yugi Muto (Magia das Trevas)",
            personagem = "Yugi Muto",
            descricao = "Deck completo do Yugi com 2 Magos Negros, Feiticeira Negra, Buster Blader, Rei Caveira, Dragão Negro, Gearfried, Gaia + Maldição do Dragão, Soldado e Ritual do Lustro Negro, Mil Facas, Raigeki, Espelho do Dragão e armadilhas clássicas.",
            idsCartasPadrao = listOf(1, 1, 2, 3, 4, 5, 5, 6, 7, 84, 86, 87, 90, 91, 21, 23, 24, 25, 65, 65, 67, 69, 93, 94, 95, 28, 11, 8, 22, 27, 29, 30, 31)
        ),
        DeckPredefinidoYugioh(
            id = 2,
            nomeDeck = "Deck 2: Seto Kaiba (Poder dos Dragões)",
            personagem = "Seto Kaiba",
            descricao = "Deck completo do Kaiba com 3 Dragões Brancos, 2 Senhor dos Dragões, 2 Flautas de Invocação de Dragões, Vorse Raider, La Jinn, Saggi, Soldado e Ritual do Lustro Negro, Espelho do Dragão, Explosão Branca, Raigeki, Vírus Esmagador e defesas clássicas.",
            idsCartasPadrao = listOf(13, 13, 13, 14, 14, 15, 15, 16, 16, 35, 35, 84, 90, 91, 76, 76, 21, 23, 24, 45, 65, 65, 67, 93, 96, 46, 22, 28, 29, 30, 31)
        ),
        DeckPredefinidoYugioh(
            id = 3,
            nomeDeck = "Deck 3: Joey Wheeler (Guerreiros e Sorte)",
            personagem = "Joey Wheeler",
            descricao = "Deck completo do Joey com Dragão Negro, Bola de Fogo Infernal, Rei Caveira, Espadachim das Chamas, Mago do Tempo + Dragão Bebê, 2 Jinzo, Gearfried, Giga Tech Wolf, Espelho do Dragão e armadilhas clássicas.",
            idsCartasPadrao = listOf(8, 8, 4, 9, 10, 10, 77, 77, 11, 11, 12, 12, 21, 23, 24, 26, 65, 65, 67, 69, 93, 97, 28, 29, 19, 27, 30, 31)
        ),
        DeckPredefinidoYugioh(
            id = 4,
            nomeDeck = "Deck 4: Luna (Magia Acessível e Duelo)",
            personagem = "Luna (8 anos)",
            descricao = "Deck completo e variado da Luna com 3 Dragões Brancos, Mago Negro + Feiticeira Negra, Buster Blader, Dama Harpia, Gaia + Maldição do Dragão, Mago do Tempo + Dragão Bebê, Espelho do Dragão, Sangan, MST e Espanador.",
            idsCartasPadrao = listOf(1, 2, 3, 5, 6, 7, 10, 77, 86, 87, 13, 13, 13, 84, 21, 23, 24, 25, 65, 67, 68, 93, 28, 29, 27, 17, 30, 31)
        ),
        DeckPredefinidoYugioh(
            id = 5,
            nomeDeck = "Deck 5: Mai Valentine (Asas das Harpias)",
            personagem = "Mai Valentine",
            descricao = "Deck completo da Mai com 3 Damas Harpia, 2 Irmãs de Harpia, Gearfried, Giga Tech Wolf, 2 Egoísta Elegante, 2 Campo de Caça das Harpias, Raigeki, Espanador de Penas da Harpia e MST.",
            idsCartasPadrao = listOf(17, 17, 17, 18, 18, 11, 11, 6, 7, 84, 79, 79, 80, 80, 21, 23, 24, 67, 68, 28, 29, 31, 19, 22, 25, 27, 30)
        ),
        DeckPredefinidoYugioh(
            id = 6,
            nomeDeck = "Deck 6: Maximillion Pegasus (Reino dos Toons)",
            personagem = "Maximillion Pegasus",
            descricao = "Deck completo do Pegasus com 3 Mundo Toon, 2 Índice de Conteúdo Toon, 3 Sereias Toon, Crânio Invocado Toon, Manga Ryu-Ran Toon, Dragão Branco Toon, Soldado Gigante de Pedra e MST.",
            idsCartasPadrao = listOf(81, 81, 81, 33, 33, 34, 34, 35, 35, 6, 84, 32, 32, 32, 82, 82, 23, 24, 25, 67, 28, 29, 7, 21, 27, 30, 31, 98)
        ),
        DeckPredefinidoYugioh(
            id = 7,
            nomeDeck = "Deck 7: Yami Bakura (Ocultismo do Destino)",
            personagem = "Yami Bakura",
            descricao = "Deck completo de Bakura com Demônios (Cavaleiro Sem Cabeça, La Jinn, Rei Caveira, Kuriboh, Sangan, Diabound Kernel, Necrofear das Trevas), Elfo Místico, Tabuleiro do Destino, as 4 Mensagens Espirituais I-N-A-L, Santuário Negro e MST.",
            idsCartasPadrao = listOf(36, 36, 36, 16, 16, 5, 5, 84, 37, 37, 38, 38, 70, 71, 72, 73, 74, 74, 24, 25, 67, 39, 39, 28, 4, 6, 21, 23, 27, 29, 30, 31)
        ),
        DeckPredefinidoYugioh(
            id = 8,
            nomeDeck = "Deck 8: Yami Marik (Tormento das Trevas)",
            personagem = "Yami Marik",
            descricao = "Deck completo de Marik com O Dragão Alado de Rá, Lava Golem, 2 Invocações Duplas, Sangan, Dragão Revólver, Vorse Raider, La Jinn, Renascimento do Monstro, Máscara da Fraqueza, Pesadelo de Marik e MST.",
            idsCartasPadrao = listOf(42, 20, 40, 40, 15, 16, 11, 6, 7, 35, 84, 85, 85, 21, 22, 24, 25, 43, 67, 41, 28, 29, 23, 27, 30, 31)
        ),
        DeckPredefinidoYugioh(
            id = 9,
            nomeDeck = "Deck 9: Jaden Yuki (Heróis Elementais - GX)",
            personagem = "Jaden Yuki",
            descricao = "Deck completo de Heróis Elementais com 3 Sparkman, 3 Clayman, 2 Neos, Neos Alius, Senhor dos Dragões, Vorse Raider, Elfo Místico, Espadachim das Chamas, 2 Arranha-Céu, 2 Polimerizações e MST.",
            idsCartasPadrao = listOf(54, 54, 55, 55, 55, 56, 56, 56, 11, 7, 84, 57, 57, 65, 65, 21, 23, 24, 67, 85, 28, 29, 14, 15, 6, 9, 25, 27, 30, 113)
        ),
        DeckPredefinidoYugioh(
            id = 10,
            nomeDeck = "Deck 10: Yugi Muto (O Selo Supremo do Exodia)",
            personagem = "Yugi Muto e Solomon",
            descricao = "Deck completo do Exodia com 1 cópia de cada uma das 5 peças proibidas, 2 Sangan para buscar peças no Deck, Pote da Ganância, Espadas da Luz, Raigeki, Renascimento e defesas.",
            idsCartasPadrao = listOf(60, 61, 62, 63, 64, 84, 84, 5, 5, 6, 7, 24, 24, 25, 25, 21, 67, 28, 29, 30, 7, 22, 23, 31)
        ),
        DeckPredefinidoYugioh(
            id = 11,
            nomeDeck = "Deck 11: Faraó Atem (Os Três Deuses Egípcios)",
            personagem = "Faraó Atem (Yami Yugi)",
            descricao = "Deck divino completo com Slifer, Obelisco e O Dragão Alado de Rá, Mago Negro, Feiticeira Negra, Espadachim das Chamas, Mago do Tempo, Soldado e Ritual do Lustro Negro, 2 Sangan, 2 Invocações Duplas e Mil Facas.",
            idsCartasPadrao = listOf(58, 59, 42, 1, 2, 5, 5, 6, 6, 7, 11, 84, 84, 90, 91, 85, 85, 21, 23, 24, 25, 67, 94, 95, 28, 29, 9, 10, 22, 27, 30)
        )
    )

    fun buscarCartaPorId(id: Int): CartaYugioh {
        return todasAsCartas.firstOrNull { it.id == id } ?: todasAsCartas.first()
    }

    /**
     * Gera dinamicamente um Deck válido de 20 cartas para a Luna, respeitando:
     * - Zero Monstros do Deck Adicional (Fusão, Sincro, Xyz, Link) no Deck Principal
     * - Máximo de 3 cópias (e 1 para cartas Limitadas)
     * - Exclui cartas de combo altamente específico sem suporte
     */
    fun gerarDeckAleatorioLuna(cartasAprendidas: List<Int> = emptyList()): List<CartaYugioh> {
        val rng = Random(System.nanoTime())
        val elegiveisMain = todasAsCartas.filter {
            !it.pertenceAoDeckAdicional &&
                !it.ehRitual &&
                !it.ehMensagemEspiritual &&
                it.id !in setOf(60, 61, 62, 63, 64) &&
                it.codigoEfeito !in setOf(
                    "NECROFEAR", "IRMAS_HARPIA", "MAGIA_MUNDO_TOON",
                    "MAGIA_EGOISTA_ELEGANTE", "MAGIA_FLAUTA_DRAGOES",
                    "MAGIA_INDICE_TOON", "MAGIA_SANTUARIO_NEGRO",
                    "MAGIA_CAMPO_HARPIAS", "ARM_DESTINO_BAKURA", "ARM_VIRUS_KAIBA",
                    "MAGIA_RITUAL_LUSTRO_NEGRO", "MAGIA_RITUAL_CAOS", "MAGIA_RITUAL_MAGIA_NEGRA",
                    "MAGIA_ESPELHO_DRAGAO",
                    "MAGIA_MIL_FACAS", "MAGIA_EXPLOSAO_BRANCA", "MAGIA_BOLA_FOGO_INFERNAL"
                ) &&
                !it.ehToon
        }
        val semTributo = elegiveisMain.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 && it.codigoEfeito != "LAVA_GOLEM" }
        val comTributo = elegiveisMain.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios in 1..2 && it.codigoEfeito != "LAVA_GOLEM" }
        val magias = elegiveisMain.filter { it.tipo == TipoCartaYugioh.MAGIA && it.codigoEfeito != "MAGIA_POLIMERIZACAO" }
        val armadilhas = elegiveisMain.filter { it.tipo == TipoCartaYugioh.ARMADILHA }

        val cartasDeck = mutableListOf<CartaYugioh>()

        fun podeAdicionar(c: CartaYugioh): Boolean {
            if (c.pertenceAoDeckAdicional || c.limiteCopiasNoDeck <= 0) return false
            return cartasDeck.count { it.id == c.id } < c.limiteCopiasNoDeck
        }

        for (idCarta in cartasAprendidas.take(4)) {
            val cartaCopiada = todasAsCartas.firstOrNull { it.id == idCarta }
            if (cartaCopiada != null && podeAdicionar(cartaCopiada)) {
                cartasDeck.add(cartaCopiada)
                if (cartaCopiada.id in listOf(24, 25) && podeAdicionar(cartaCopiada)) {
                    cartasDeck.add(cartaCopiada)
                }
            }
        }

        fun sortearComLimite(listaOrigem: List<CartaYugioh>, qtd: Int) {
            var inseridas = 0
            var tentativas = 0
            while (inseridas < qtd && tentativas < 250 && cartasDeck.size < 20) {
                tentativas++
                val candidata = listaOrigem.random(rng)
                if (podeAdicionar(candidata)) {
                    cartasDeck.add(candidata)
                    inseridas++
                }
            }
        }

        sortearComLimite(semTributo, 7)
        sortearComLimite(comTributo, 5)
        sortearComLimite(magias, 5)
        sortearComLimite(armadilhas, 3)

        while (cartasDeck.size < 20) {
            val cand = semTributo.random(rng)
            if (podeAdicionar(cand)) {
                cartasDeck.add(cand)
            }
        }

        return cartasDeck.take(20).shuffled(rng)
    }
}

object CatalogoFusoesYugioh {
    val receitas: List<ReceitaFusaoYugioh> = listOf(
        ReceitaFusaoYugioh(
            idMonstroFusao = 92,
            nomeFusao = "Cavaleiro Mestre dos Dragões (Fusão)",
            idsMateriaisExigidos = listOf(90, 44),
            descricaoReceita = "Exige Polimerização (ou Espelho do Dragão), Soldado do Lustro Negro e Dragão Branco Supremo. 5000 ATK / 5000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 44,
            nomeFusao = "Dragão Branco Supremo (Fusão)",
            idsMateriaisExigidos = listOf(13, 13, 13),
            descricaoReceita = "Exige Polimerização e 3 Dragões Brancos de Olhos Azuis (na mão ou campo). 4500 ATK / 3800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 52,
            nomeFusao = "Dragão Cibernético Final (Cyber End Dragon)",
            idsMateriaisExigidos = listOf(51, 51, 51),
            descricaoReceita = "Exige Polimerização e 3 Dragões Cibernéticos (na mão ou campo). 4000 ATK / 2800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 66,
            nomeFusao = "Dragão Caveira Negro (Fusão)",
            idsMateriaisExigidos = listOf(4, 8),
            descricaoReceita = "Exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos (na mão ou campo). 3200 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 75,
            nomeFusao = "Paladino Negro (Fusão)",
            idsMateriaisExigidos = listOf(1, 3),
            descricaoReceita = "Exige Polimerização, Mago Negro e Buster Blader (na mão ou campo). 2900 ATK / 2400 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 89,
            nomeFusao = "Buster Blader, o Espadachim Destruidor de Dragões (Fusão)",
            idsMateriaisExigidos = listOf(3),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Buster Blader e 1 monstro do tipo Dragão (na mão ou campo). 2800 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 88,
            nomeFusao = "Gaia, o Matador de Dragões (Fusão)",
            idsMateriaisExigidos = listOf(86, 87),
            descricaoReceita = "Exige Polimerização, Gaia o Cavaleiro Impetuoso e Maldição do Dragão (na mão ou campo). 2600 ATK / 2100 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 78,
            nomeFusao = "Dragão Milenar (Fusão)",
            idsMateriaisExigidos = listOf(10, 77),
            descricaoReceita = "Exige Polimerização, Mago do Tempo e Dragão Bebê (na mão ou campo). 2400 ATK / 2000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 83,
            nomeFusao = "Herói Elemental Trovão Gigante (Fusão)",
            idsMateriaisExigidos = listOf(55, 56),
            descricaoReceita = "Exige Polimerização, Herói Elemental Sparkman e Herói Elemental Clayman (na mão ou campo). 2400 ATK / 1500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 50,
            nomeFusao = "Rei Ojama (Fusão)",
            idsMateriaisExigidos = listOf(47, 48, 49),
            descricaoReceita = "Exige Polimerização, Ojama Amarelo, Ojama Preto e Ojama Verde (na mão ou campo). 0 ATK / 3000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 164,
            nomeFusao = "Herói Elemental Homem-Chama Alado (Fusão)",
            idsMateriaisExigidos = listOf(160, 161),
            descricaoReceita = "Exige Polimerização, Herói Elemental Avian e Herói Elemental Burstinatrix. 2100 ATK / 1200 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 165,
            nomeFusao = "Herói Elemental Homem-Chama Brilhante (Fusão)",
            idsMateriaisExigidos = listOf(164, 55),
            descricaoReceita = "Exige Polimerização, Homem-Chama Alado e Herói Elemental Sparkman. 2500 ATK / 2100 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 179,
            nomeFusao = "Dragão de Olhos Azuis Gêmeo Explosivo (Fusão)",
            idsMateriaisExigidos = listOf(13, 13),
            descricaoReceita = "Exige Polimerização e 2 Dragões Brancos de Olhos Azuis. 3000 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 181,
            nomeFusao = "Dragão de Cinco Cabeças (Fusão)",
            idsMateriaisExigidos = emptyList(),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO, TipoMonstroYugioh.DRAGAO, TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização (ou Espelho do Dragão) e 3 monstros do tipo Dragão. 5000 ATK / 5000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 183,
            nomeFusao = "Dragão Meteoro Negro (Fusão)",
            idsMateriaisExigidos = listOf(8, 184),
            descricaoReceita = "Exige Polimerização, Dragão Negro de Olhos Vermelhos e Dragão Meteoro. 3500 ATK / 2000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 185,
            nomeFusao = "Dragão Cibernético Duplo (Fusão)",
            idsMateriaisExigidos = listOf(51, 51),
            descricaoReceita = "Exige Polimerização e 2 Dragões Cibernéticos. 2800 ATK / 2100 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 189,
            nomeFusao = "Mil-Olhos Restritos (Fusão)",
            idsMateriaisExigidos = listOf(187, 190),
            descricaoReceita = "Exige Polimerização, Renunciado e Ídolo dos Mil Olhos."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 210,
            nomeFusao = "Dragão Vórtice de Olhos Anômalos (Fusão)",
            idsMateriaisExigidos = listOf(120),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.MAGO),
            descricaoReceita = "Exige Polimerização, Dragão Pêndulo de Olhos Anômalos e 1 monstro do tipo Mago. 2500 ATK / 3000 DEF."
        )
    ) + CatalogoYugiohExpansao.receitasFusaoExpansao
}
