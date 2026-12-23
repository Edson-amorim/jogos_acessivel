package com.edson.dominoacessivel

import kotlin.random.Random

object CatalogoYugiohLuna {

    val todasAsCartas: List<CartaYugioh> = listOf(
        // Monstros Clássicos de Yugi e Joey
        CartaYugioh(1, "Mago Negro", TipoCartaYugioh.MONSTRO, 7, 2500, 2100, "MAGO_NEGRO", "O mago definitivo em termos de ataque e defesa.", TipoMonstroYugioh.MAGO),
        CartaYugioh(2, "Feiticeira Negra", TipoCartaYugioh.MONSTRO, 6, 2000, 1700, "FEITICEIRA", "Ganha 300 de Ataque para cada Mago Negro nos cemitérios de ambos os jogadores.", TipoMonstroYugioh.MAGO),
        CartaYugioh(3, "Buster Blader", TipoCartaYugioh.MONSTRO, 7, 2600, 2300, "BUSTER", "Ganha 500 de Ataque para cada monstro Dragão no campo ou no cemitério do oponente.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(4, "Rei Caveira", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Um demônio que usa poderes sombrios para confundir os inimigos.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(5, "Kuriboh", TipoCartaYugioh.MONSTRO, 1, 300, 200, "KURIBOH", "Efeito rápido da mão: durante o cálculo de dano de um ataque do oponente, descarte esta carta da mão para anular todo o dano de batalha.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(6, "Elfo Místico", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Elfo delicado com defesa mística poderosa.", TipoMonstroYugioh.MAGO),
        CartaYugioh(7, "Soldado Gigante de Pedra", TipoCartaYugioh.MONSTRO, 3, 1300, 2000, null, "Guerreiro gigante formado de rocha sólida.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(8, "Dragão Negro de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, null, "Um dragão feroz com ataque mortal.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(9, "Espadachim das Chamas", TipoCartaYugioh.MONSTRO, 5, 1800, 1600, null, "Guerreiro manipulador de chamas.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(10, "Mago do Tempo", TipoCartaYugioh.MONSTRO, 2, 500, 400, "MAGO_TEMPO", "Uma vez por turno, face para cima: gire a moeda. Se acertar, destrói todos os monstros do oponente. Se errar, destrói seus monstros e você sofre dano igual à metade da soma do ATK deles.", TipoMonstroYugioh.MAGO),
        CartaYugioh(11, "Gearfried, o Cavaleiro de Ferro", TipoCartaYugioh.MONSTRO, 4, 1800, 1600, "GEARFRIED", "Se qualquer Carta de Equipamento for equipada a este monstro, destrói esse Equipamento imediatamente.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(12, "Jinzo", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "JINZO", "Enquanto estiver face para cima, cartas de Armadilha e seus efeitos no campo não podem ser ativados e são anulados.", TipoMonstroYugioh.MAQUINA),

        // Monstros de Kaiba
        CartaYugioh(13, "Dragão Branco de Olhos Azuis", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, null, "Este dragão lendário é uma poderosa máquina de destruição.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(14, "Senhor dos Dragões", TipoCartaYugioh.MONSTRO, 4, 1200, 1100, "SENHOR_DRAGOES", "Enquanto estiver face para cima, monstros Dragão no campo não podem ser escolhidos como alvo de efeitos de cartas.", TipoMonstroYugioh.MAGO),
        CartaYugioh(15, "Vorse Raider", TipoCartaYugioh.MONSTRO, 4, 1900, 1200, null, "Besta-Guerreira impiedosa de ataque veloz.", TipoMonstroYugioh.BESTA_GUERREIRA),
        CartaYugioh(16, "La Jinn, o Gênio Místico da Lâmpada", TipoCartaYugioh.MONSTRO, 4, 1800, 1000, null, "Um gênio da lâmpada que obedece ao seu mestre.", TipoMonstroYugioh.DEMONIO),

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
        CartaYugioh(37, "Necrofear das Trevas", TipoCartaYugioh.MONSTRO, 8, 2200, 2800, "NECROFEAR", "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão banindo 3 monstros Demônio do seu Cemitério. Na Fase Final, se foi destruído na Zona de Monstros por uma carta do oponente neste turno: equipa-se a 1 monstro face para cima do oponente e toma o controle dele.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(38, "Diabound Kernel", TipoCartaYugioh.MONSTRO, 5, 1800, 1200, "DIABOUND", "Quando declara ataque: ganha 600 de ATK. Uma vez por turno: escolha 1 monstro face para cima do oponente; ele perde ATK igual ao ATK atual de Diabound até o fim do turno e Diabound é banido até a próxima Fase de Espera.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(39, "Tabuleiro do Destino (Destiny Board)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DESTINO_BAKURA", "Armadilha Contínua: ao ser ativada face para cima (a partir do turno seguinte ao que foi baixada), coloca a letra F. Ao final de cada turno do oponente, coloca I, N, A e L em ordem. Ao completar F-I-N-A-L você vence o duelo. Se sair do campo, todas as mensagens vão ao Cemitério.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),

        // Monstros e Magias de Marik
        CartaYugioh(40, "Dragão Revólver (Barrel Dragon)", TipoCartaYugioh.MONSTRO, 7, 2600, 2200, "REVOLVER_DRAGON", "Uma vez por turno, face para cima: escolha 1 monstro do oponente e jogue 3 moedas. Se sair 2 ou mais caras, destrói o alvo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(41, "Máscara da Fraqueza", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_MASCARA_FRAQUEZA", "Quando um monstro do oponente ataca: reduz o ATK desse monstro em 700 pontos até o final do turno."),
        CartaYugioh(42, "O Dragão Alado de Rá", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DRAGAO_RA", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem Invocado Especialmente. Na Invocação Normal, pague LP até ficar com 100 LP para ganhar esse valor em ATK/DEF. Pague 1000 LP na Fase Principal para destruir 1 monstro rival.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(43, "Pesadelo de Marik", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_PESADELO_MARIK", "Causa 800 de dano direto aos Pontos de Vida do oponente."),

        // Monstros e Magias de Kaiba
        CartaYugioh(44, "Dragão Branco Supremo (Fusão)", TipoCartaYugioh.MONSTRO, 12, 4500, 3800, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Brancos de Olhos Azuis.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(45, "Controlador de Inimigos (Enemy Controller)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CONTROLE_KAIBA", "Escolha 1 monstro face para cima do oponente e mude sua posição de batalha entre Ataque e Defesa."),
        CartaYugioh(46, "Vírus Esmagador de Cartas (Crush Card Virus)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_VIRUS_KAIBA", "Tribute 1 monstro de Atributo Trevas com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh): destrói todos os monstros com 1500 ou mais de ATK no campo e na mão do oponente."),

        // Monstros de Chazz Princeton e Zane Truesdale (Yu-Gi-Oh! GX)
        CartaYugioh(47, "Ojama Amarelo", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(48, "Ojama Preto", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(49, "Ojama Verde", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(50, "Rei Ojama (Fusão)", TipoCartaYugioh.MONSTRO, 6, 0, 3000, "REI_OJAMA", "Monstro de Fusão do Deck Adicional: exige Polimerização, Ojama Amarelo, Ojama Preto e Ojama Verde. Bloqueia até 2 Zonas de Monstro livres do oponente enquanto face para cima.", TipoMonstroYugioh.BESTA, ehFusao = true),
        CartaYugioh(51, "Dragão Cibernético (Cyber Dragon)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, "CYBER_DRAGON", "Se apenas o oponente controlar monstros e seu campo estiver vazio, você pode Invocar esta carta por Invocação-Especial da mão sem tributo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(52, "Dragão Cibernético Final (Cyber End Dragon)", TipoCartaYugioh.MONSTRO, 10, 4000, 2800, "CYBER_END_DRAGON", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Cibernéticos. Causa dano de batalha perfurante quando ataca um monstro em Posição de Defesa.", TipoMonstroYugioh.MAQUINA, ehFusao = true),
        CartaYugioh(53, "Limiter Removal (Remoção de Limitador)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_LIMITER_REMOVAL", "Dobra o ATK de todos os monstros do tipo Máquina que você controla até o final do turno. Na Fase Final, destrói esses monstros."),

        // Monstros de Jaden Yuki (Heróis Elementais - Yu-Gi-Oh! GX)
        CartaYugioh(54, "Herói Elemental Neos", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, null, "Herói Elemental vindo do Neo Space.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(55, "Herói Elemental Sparkman", TipoCartaYugioh.MONSTRO, 4, 1600, 1400, null, "Herói Elemental que manipula eletricidade.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(56, "Herói Elemental Clayman", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Herói Elemental com corpo de argila de alta defesa.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(57, "Arranha-Céu (Skyscraper)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SKYSCRAPER", "Magia de Campo: quando um Herói Elemental seu ataca um monstro com ATK maior que o dele, o Herói ganha 1000 de ATK apenas durante o cálculo de dano.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),

        // Deuses Egípcios Adicionais
        CartaYugioh(58, "Slifer, o Dragão Celeste", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DEUS_SLIFER", "Deus Egípcio: exige 3 tributos e não pode ser Baixado. ATK e DEF iguais a 1000 por carta na mão. Monstros que o oponente invoca em Ataque perdem 2000 ATK e são destruídos se chegarem a 0.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(59, "Obelisco, o Atormentador", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "DEUS_OBELISCO", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem ser alvo de efeitos. Na Fase Principal, pode tributar 2 outros monstros seus para destruir todos os monstros do oponente (não pode atacar nesse turno).", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),

        // As Cinco Partes Proibidas do Exodia (Limitadas a 1 cópia por Deck)
        CartaYugioh(60, "Exodia, o Proibido", TipoCartaYugioh.MONSTRO, 3, 1000, 1000, "EXODIA_CABECA", "Se você tiver as 5 partes de Exodia na sua mão simultaneamente, você vence o duelo imediatamente. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(61, "Braço Direito de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(62, "Braço Esquerdo de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(63, "Perna Direita de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(64, "Perna Esquerda de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),

        // Cartas de Invocação-Fusão
        CartaYugioh(65, "Polimerização (Polymerization)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POLIMERIZACAO", "Envia monstros materiais da sua mão ou campo ao cemitério para Invocar por Invocação-Fusão um monstro do seu Deck Adicional sem gastar Invocação Normal."),
        CartaYugioh(66, "Dragão Caveira Negro (Fusão)", TipoCartaYugioh.MONSTRO, 9, 3200, 2500, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos.", TipoMonstroYugioh.DRAGAO, ehFusao = true),

        // Cartas Oficiais de Remoção de Magias e Armadilhas
        CartaYugioh(67, "Tufão Espacial Místico (MST)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MST", "Escolha 1 carta de Magia ou Armadilha no campo do oponente (face para cima, baixada oculta ou Magia de Campo) e destrua esse alvo."),
        CartaYugioh(68, "Espanador de Penas da Harpia", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPANADOR_HARPIA", "Destrói todas as cartas de Magia e Armadilha que o oponente controla (incluindo Magia de Campo). Limitada a 1 cópia por Deck."),
        CartaYugioh(69, "Remover Armadilha (Remove Trap)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_REMOVER_ARMADILHA", "Escolha 1 carta de Armadilha face para cima no campo do oponente (como Tabuleiro do Destino ou Parede de Espelhos) e destrua esse alvo."),

        // Cartas Oficiais do Tabuleiro do Destino (Yami Bakura — Mensagens Espirituais reais + Santuário Negro)
        CartaYugioh(70, "Mensagem Espiritual \"I\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_I", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (1ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(71, "Mensagem Espiritual \"N\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_N", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (2ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(72, "Mensagem Espiritual \"A\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_A", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (3ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(73, "Mensagem Espiritual \"L\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_L", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (4ª mensagem da sequência I-N-A-L). Ao entrar em campo com F-I-N-A, você vence o duelo!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(74, "Santuário Negro (Dark Sanctuary)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SANTUARIO_NEGRO", "Magia de Campo: permite colocar Mensagens Espirituais nas Zonas de Monstros (imunes a efeitos e ataques, sem bloquear ataques diretos). Quando um monstro do oponente declara ataque: gire uma moeda; se sair cara, nega o ataque e causa metade do ATK dele como dano ao oponente.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),

        // Cartas Oficiais Faltantes dos Decks Clássicos (Yugi, Kaiba, Joey, Mai, Pegasus, Jaden, Exodia, Deuses)
        CartaYugioh(75, "Paladino Negro (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2900, 2400, "PALADINO_NEGRO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Mago Negro e Buster Blader. Ganha 500 de ATK para cada monstro Dragão nos campos e nos Cemitérios de ambos os jogadores.", TipoMonstroYugioh.MAGO, ehFusao = true, ehTrevas = true),
        CartaYugioh(76, "Flauta de Invocação de Dragões", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FLAUTA_DRAGOES", "Enquanto Senhor dos Dragões estiver face para cima em campo: Invoca Especialmente até 2 monstros do tipo Dragão da sua mão (sem tributo)."),
        CartaYugioh(77, "Dragão Bebê (Baby Dragon)", TipoCartaYugioh.MONSTRO, 3, 1200, 700, null, "Pequeno dragão parceiro do Mago do Tempo na fusão do Dragão Milenar.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(78, "Dragão Milenar (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Mago do Tempo e Dragão Bebê.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(79, "Egoísta Elegante (Elegant Egotist)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EGOISTA_ELEGANTE", "Se houver uma Dama Harpia face para cima em campo: Invoca Especialmente 1 Irmãs de Harpia ou 1 Dama Harpia da sua mão ou do seu Deck."),
        CartaYugioh(80, "Campo de Caça das Harpias", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CAMPO_HARPIAS", "Magia de Campo: todos os monstros Besta Alada ganham +200 ATK e +200 DEF. Quando Dama Harpia ou Irmãs de Harpia é Invocada Normalmente ou Especialmente: destrói 1 carta de Magia ou Armadilha do oponente.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(81, "Sereia Toon (Toon Mermaid)", TipoCartaYugioh.MONSTRO, 4, 1400, 1500, null, "Não pode ser Invocada Normalmente/Baixada. Invocada Especialmente da mão sem tributo enquanto você controla Mundo Toon. Não ataca no turno em que entra; pague 500 LP para atacar. Destruída se Mundo Toon for destruído.", TipoMonstroYugioh.MAGO, ehToon = true),
        CartaYugioh(82, "Índice de Conteúdo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INDICE_TOON", "Adicione 1 carta Toon (Mundo Toon ou monstro Toon) do seu Deck à sua mão."),
        CartaYugioh(83, "Herói Elemental Trovão Gigante (Fusão)", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "TROVAO_GIGANTE", "Monstro de Fusão do Deck Adicional: exige Polimerização, Herói Elemental Sparkman e Herói Elemental Clayman. Uma vez por turno: descarte 1 carta para destruir 1 monstro face para cima do oponente com ATK original menor que o ATK atual deste card.", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(84, "Sangan", TipoCartaYugioh.MONSTRO, 3, 1000, 600, "SANGAN", "Atributo Trevas (1000 ATK). Quando enviado do campo ao Cemitério: adicione 1 monstro com 1500 ou menos de ATK do seu Deck à sua mão (1 vez por turno).", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(85, "Invocação Dupla (Double Summon)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INVOCACAO_DUPLA", "Você pode realizar até 2 Invocações Normais ou Baixar neste turno em vez de apenas 1."),

        // Três Fusões Clássicas de Matadores/Mestres de Dragões + Ritual do Lustro Negro + Magias Clássicas
        CartaYugioh(86, "Gaia, o Cavaleiro Impetuoso", TipoCartaYugioh.MONSTRO, 7, 2300, 2100, null, "Cavaleiro lendário cuja montaria corre mais rápido que o vento. Material de Gaia, o Matador de Dragões.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(87, "Maldição do Dragão", TipoCartaYugioh.MONSTRO, 5, 2000, 1500, null, "Dragão sombrio das trevas. Material de Gaia, o Matador de Dragões e de Buster Blader Destruidor de Dragões.", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(88, "Gaia, o Matador de Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2600, 2100, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Gaia o Cavaleiro Impetuoso e Maldição do Dragão.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(89, "Buster Blader, o Espadachim Destruidor de Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2800, 2500, "BUSTER_DESTRUIDOR_DRAGOES", "Monstro de Fusão do Deck Adicional: exige Polimerização, Buster Blader e 1 monstro Dragão. Não pode atacar diretamente. Ganha +1000 ATK/DEF por cada Dragão no campo ou Cemitério do oponente, muda Dragões rivais para Defesa e causa dano perfurante.", TipoMonstroYugioh.GUERREIRO, ehFusao = true),
        CartaYugioh(90, "Soldado do Lustro Negro (Ritual)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "SOLDADO_LUSTRO_NEGRO", "Monstro de Ritual: Invocado com Ritual do Lustro Negro tributando níveis somados >= 8 da mão ou campo. Material de Cavaleiro Mestre dos Dragões.", TipoMonstroYugioh.GUERREIRO, ehRitual = true),
        CartaYugioh(91, "Ritual do Lustro Negro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RITUAL_LUSTRO_NEGRO", "Magia de Ritual: tributa monstros da sua mão ou campo cuja soma dos Níveis seja 8 ou mais para Invocar por Invocação-Ritual Soldado do Lustro Negro da sua mão."),
        CartaYugioh(92, "Cavaleiro Mestre dos Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 12, 5000, 5000, "CAVALEIRO_MESTRE_DRAGOES", "Monstro de Fusão do Deck Adicional: exige Polimerização (ou Espelho do Dragão), Soldado do Lustro Negro e Dragão Branco Supremo. Ganha +500 ATK por cada outro monstro Dragão que você controla.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(93, "Espelho do Dragão (Dragon's Mirror)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPELHO_DRAGAO", "Invoca por Invocação-Fusão 1 Monstro de Fusão do Tipo Dragão do seu Deck Adicional banindo os materiais de Fusão do seu campo ou Cemitério."),
        CartaYugioh(94, "Desfazer Magia (De-Spell)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_DESFAZER_MAGIA", "Escolha 1 carta de Magia face para cima ou 1 carta baixada oculta no campo do oponente; se for baixada, revela-a e destrói se for uma Magia."),
        CartaYugioh(95, "Mil Facas (Thousand Knives)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MIL_FACAS", "Se você controla Mago Negro face para cima: escolha 1 monstro do oponente e destrua esse alvo."),
        CartaYugioh(96, "Explosão Branca de Destruição", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EXPLOSAO_BRANCA", "Se você controla Dragão Branco de Olhos Azuis face para cima: destrói todos os monstros do oponente. Dragões Brancos que você controla não podem atacar neste turno."),
        CartaYugioh(97, "Bola de Fogo Infernal", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_BOLA_FOGO_INFERNAL", "Se você controla Dragão Negro de Olhos Vermelhos face para cima: causa 2400 de dano direto ao oponente. Esse Dragão Negro não pode atacar neste turno.")
    )

    val cartasDeckPrincipalCatalogo: List<CartaYugioh>
        get() = todasAsCartas.filter { !it.ehFusao }

    val cartasExtraDeckPadrao: List<CartaYugioh>
        get() = todasAsCartas.filter { it.ehFusao }

    // Todos os 11 Decks Predefinidos auditados (20 a 26 cartas válidas no Speed Duel, 0 Fusões no Main Deck, todas as peças de combo presentes!)
    val decksPredefinidos: List<DeckPredefinidoYugioh> = listOf(
        DeckPredefinidoYugioh(
            id = 1,
            nomeDeck = "Deck 1: Yugi Muto (Magia das Trevas)",
            personagem = "Yugi Muto",
            descricao = "Deck oficial completo do Yugi com 2 Magos Negros, Feiticeira Negra, Buster Blader, Gaia o Cavaleiro Impetuoso, Maldição do Dragão (Paladino Negro, Gaia Matador de Dragões e Buster Blader Destruidor de Dragões no Extra Deck), Soldado e Ritual do Lustro Negro, Mil Facas, Espelho do Dragão, Desfazer Magia e Remover Armadilha.",
            idsCartasPadrao = listOf(1, 1, 2, 3, 4, 5, 5, 6, 7, 84, 86, 87, 90, 91, 21, 23, 24, 25, 65, 65, 67, 69, 93, 94, 95, 28)
        ),
        DeckPredefinidoYugioh(
            id = 2,
            nomeDeck = "Deck 2: Seto Kaiba (Poder dos Dragões)",
            personagem = "Seto Kaiba",
            descricao = "Deck oficial do Kaiba com 3 Dragões Brancos, 2 Senhor dos Dragões, 2 Flautas de Invocação de Dragões, Soldado e Ritual do Lustro Negro + Espelho do Dragão (Dragão Branco Supremo e Cavaleiro Mestre dos Dragões no Extra Deck), Explosão Branca de Destruição, Saggi e Vírus Esmagador.",
            idsCartasPadrao = listOf(13, 13, 13, 14, 14, 15, 15, 16, 16, 35, 35, 84, 90, 91, 76, 76, 21, 23, 24, 45, 65, 65, 67, 93, 96, 46)
        ),
        DeckPredefinidoYugioh(
            id = 3,
            nomeDeck = "Deck 3: Joey Wheeler (Guerreiros e Sorte)",
            personagem = "Joey Wheeler",
            descricao = "Deck oficial do Joey com Dragão Negro, Bola de Fogo Infernal, Rei Caveira, Mago do Tempo + Dragão Bebê (Dragão Milenar e Dragão Caveira Negro), Espelho do Dragão, 2 Jinzo, Gearfried, Tufão Espacial Místico e Remover Armadilha.",
            idsCartasPadrao = listOf(8, 8, 4, 9, 10, 10, 77, 77, 11, 11, 12, 12, 21, 23, 24, 26, 65, 65, 67, 69, 93, 97, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 4,
            nomeDeck = "Deck 4: Luna (Magia Acessível e Duelo)",
            personagem = "Luna (8 anos)",
            descricao = "Deck variado da Luna com 3 Dragões Brancos, Mago Negro + Feiticeira Negra, Buster Blader, Gaia + Maldição do Dragão, Mago do Tempo + Dragão Bebê, Espelho do Dragão, Sangan, Tufão Espacial Místico e Espanador de Penas da Harpia.",
            idsCartasPadrao = listOf(1, 2, 3, 5, 6, 7, 10, 77, 86, 87, 13, 13, 13, 84, 21, 23, 24, 25, 65, 67, 68, 93, 28, 29, 27)
        ),
        DeckPredefinidoYugioh(
            id = 5,
            nomeDeck = "Deck 5: Mai Valentine (Asas das Harpias)",
            personagem = "Mai Valentine",
            descricao = "Deck oficial da Mai com 3 Damas Harpia, 2 Irmãs de Harpia, 2 Egoísta Elegante, 2 Campo de Caça das Harpias, Espanador de Penas da Harpia e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(17, 17, 17, 18, 18, 11, 11, 6, 7, 84, 79, 79, 80, 80, 21, 23, 24, 67, 68, 28, 29, 31)
        ),
        DeckPredefinidoYugioh(
            id = 6,
            nomeDeck = "Deck 6: Maximillion Pegasus (Reino dos Toons)",
            personagem = "Maximillion Pegasus",
            descricao = "Deck oficial do Pegasus com 3 Mundo Toon, 2 Índice de Conteúdo Toon, 3 Sereias Toon, Crânio Invocado Toon, Manga Ryu-Ran Toon e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(81, 81, 81, 33, 33, 34, 34, 35, 35, 6, 84, 32, 32, 32, 82, 82, 23, 24, 25, 67, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 7,
            nomeDeck = "Deck 7: Yami Bakura (Ocultismo do Destino)",
            personagem = "Yami Bakura",
            descricao = "Deck oficial completo de Bakura com 12 monstros Demônio (Cavaleiro Sem Cabeça, La Jinn, Kuriboh, Sangan, Diabound Kernel, Necrofear das Trevas), Tabuleiro do Destino, as 4 cartas reais Mensagem Espiritual I-N-A-L, Santuário Negro e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(36, 36, 36, 16, 16, 5, 5, 84, 37, 37, 38, 38, 70, 71, 72, 73, 74, 74, 24, 25, 67, 39, 39, 28)
        ),
        DeckPredefinidoYugioh(
            id = 8,
            nomeDeck = "Deck 8: Yami Marik (Tormento das Trevas)",
            personagem = "Yami Marik",
            descricao = "Deck oficial de Marik com O Dragão Alado de Rá, Lava Golem, 2 Invocações Duplas, Sangan, Dragão Revólver, Máscara da Fraqueza, Pesadelo de Marik e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(42, 20, 40, 40, 15, 16, 11, 6, 7, 35, 84, 85, 85, 21, 22, 24, 25, 43, 67, 41, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 9,
            nomeDeck = "Deck 9: Jaden Yuki (Heróis Elementais - GX)",
            personagem = "Jaden Yuki",
            descricao = "Deck oficial de Heróis Elementais com 3 Sparkman, 3 Clayman, 2 Neos, 2 Arranha-Céu e 2 Polimerizações para Herói Elemental Trovão Gigante no Extra Deck, Invocação Dupla e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(54, 54, 55, 55, 55, 56, 56, 56, 11, 7, 84, 57, 57, 65, 65, 21, 23, 24, 67, 85, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 10,
            nomeDeck = "Deck 10: Yugi Muto (O Selo Supremo do Exodia)",
            personagem = "Yugi Muto e Solomon",
            descricao = "Deck oficial do Exodia com 1 cópia de cada uma das 5 peças proibidas, 2 Sangan para buscar peças no Deck, Pote da Ganância, Espadas da Luz e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(60, 61, 62, 63, 64, 84, 84, 5, 5, 6, 7, 24, 24, 25, 25, 21, 67, 28, 29, 30)
        ),
        DeckPredefinidoYugioh(
            id = 11,
            nomeDeck = "Deck 11: Faraó Atem (Os Três Deuses Egípcios)",
            personagem = "Faraó Atem (Yami Yugi)",
            descricao = "Deck divino completo com Slifer, Obelisco e O Dragão Alado de Rá, Soldado e Ritual do Lustro Negro, 2 Sangan, 2 Invocações Duplas, Mil Facas, Desfazer Magia e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(58, 59, 42, 1, 2, 5, 5, 6, 6, 7, 11, 84, 84, 90, 91, 85, 85, 21, 23, 24, 25, 67, 94, 95, 28, 29)
        )
    )

    fun buscarCartaPorId(id: Int): CartaYugioh {
        return todasAsCartas.firstOrNull { it.id == id } ?: todasAsCartas.first()
    }

    /**
     * Gera dinamicamente um Deck válido de 20 cartas para a Luna, respeitando:
     * - Zero Monstros de Fusão no Deck Principal
     * - Máximo de 3 cópias (e 1 para peças de Exodia / Espanador)
     * - Exclui cartas de combo altamente específico sem suporte
     */
    fun gerarDeckAleatorioLuna(cartasAprendidas: List<Int> = emptyList()): List<CartaYugioh> {
        val rng = Random(System.nanoTime())
        val elegiveisMain = todasAsCartas.filter {
            !it.ehFusao &&
                !it.ehRitual &&
                !it.ehMensagemEspiritual &&
                it.id !in setOf(60, 61, 62, 63, 64) &&
                it.codigoEfeito !in setOf(
                    "NECROFEAR", "IRMAS_HARPIA", "MAGIA_MUNDO_TOON",
                    "MAGIA_EGOISTA_ELEGANTE", "MAGIA_FLAUTA_DRAGOES",
                    "MAGIA_INDICE_TOON", "MAGIA_SANTUARIO_NEGRO",
                    "MAGIA_CAMPO_HARPIAS", "ARM_DESTINO_BAKURA", "ARM_VIRUS_KAIBA",
                    "MAGIA_RITUAL_LUSTRO_NEGRO", "MAGIA_ESPELHO_DRAGAO",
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
            if (c.ehFusao || c.limiteCopiasNoDeck <= 0) return false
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
        )
    )
}
