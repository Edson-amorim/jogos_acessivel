# Handoff — Projeto Jogos Acessíveis (`C:\jogos_acessivels`)

> **Instrução para a próxima sessão:** ao abrir uma nova conversa para continuar este projeto, leia primeiro `C:\jogos_acessivels\agents.md` e este `C:\jogos_acessivels\handoff.md`. **Lembre-se da regra de ouro:** nunca inventar nada sem consultar o usuário antes, seguir **TDD obrigatório** e manter acessibilidade em padrão de mercado em tudo.

---

## 1. Contexto Geral do Projeto

- **Pasta local:** `C:\jogos_acessivels`
- **Repositório GitHub (destino):** `https://github.com/Edson-amorim/jogos_acessivel`
- **Distribuição de binários (`.apk` / `.exe`):** Google Drive do usuário
- **Idioma obrigatório:** Português do Brasil (`pt-BR`)
- **Frentes do projeto:**
  1. **Android principal:** `JogosDaLuna_Android` (Dominó, Truco Paulista, Academia Python, Yu-Gi-Oh!, Guerra Estratégica: Rei do Crime, Fazenda Gado de Corte Acessível, Sala Bluetooth)
  2. **Android standalone:** `AcademiaPython_Android`
  3. **Python Desktop / Console:** `menu_principal.py`, `domino.py`, `dominó.py`, `forca.py`, `guerra_crime.py`, `academia_python_luna.py`, `academia_python/modulos/`
  4. **Web:** `index.html`, `domino.html`

---

## 2. Tudo que Já Foi Feito e Validado nesta Sessão

### 2.1 Diretrizes e Processo
- Criado **`C:\jogos_acessivels\agents.md`** contendo:
  - Acessibilidade obrigatória em todas as plataformas.
  - Pesquisa obrigatória na internet para substituir componentes não aprovados/deprecados por padrões aceitos no mercado.
  - **TDD obrigatório** (`JUnit` no Android e `pytest` no Python — ciclo Red → Green → Refactor).
  - Proibição de inventar funcionalidades ou alterações sem consultar o usuário.
  - Regras de distribuição para GitHub e Google Drive + continuidade via `handoff.md`.

### 2.2 Substituição de Componentes Não Aceitos pela Comunidade
- **Python (Windows — Python 3.13.2):**
  - **Removido** `accessible-output2` (v0.17, legado) e **instalado `accessible-output3` (v0.1.2)** (nota: `cytolk` não possui wheel/distribuição no PyPI para Python 3.13).
  - Criado adaptador unificado **`acessibilidade_py.py`** (prioriza `cytolk` → `accessible_output3`, sem SAPI paralelo).
  - Atualizados: `academia_python/modulos/voz_sons.py` (também corrigido o bug `ImportError` de `som_campeao`), `academia_python_luna.py` (corrigido `SyntaxWarning`), `menu_principal.py` (fala real no leitor de tela + prompt `1-7`), `forca.py` (leitura acessível + sons `.wav`), `domino.py`, `dominó.py`, `guerra_crime.py`, `DominoAcessivel.spec`.
- **Web (`index.html` e `domino.html` — WCAG 2.2 AA):**
  - Adicionados skip link, landmarks (`<header>`, `<main>`, `<nav>`, `<footer>`), `:focus-visible`, `prefers-reduced-motion`, `aria-hidden="true"` nos emojis, contraste ≥ 4,5:1, hierarquia correta de títulos (`h1` → `h2`), aviso de nova aba/download e correções de CSS/texto.
- **Android — Eliminação de APIs deprecadas e antipadrões do TalkBack:**
  - **`JogosDaLuna_Android/GerenciadorAudioVoz.kt` + `MainActivity.kt`:** removidos `View.announceForAccessibility()` e `AccessibilityEvent.TYPE_ANNOUNCEMENT` (deprecados oficialmente no Android 16 / API 36). Substituídos por estado observável `AnuncioAcessibilidade` + `BarraAnuncioLiveRegion` visível com `LiveRegionMode.Assertive` / `LiveRegionMode.Polite` + `paneTitle` em todas as 13 telas (`TelaJogo`).
  - **`AcademiaPython_Android/audio/GerenciadorAudioVoz.kt` + `MainActivity.kt`:** removido o motor `TextToSpeech` interno (concorria com TalkBack), migrado para `LiveRegionMode` + `paneTitle` + `heading()`.
  - **`ComponentesAcessiveis.kt` (ambos apps):** limpeza de símbolos/emojis da `contentDescription`, `clearAndSetSemantics {}` nos textos visuais internos (fim da fala duplicada no TalkBack), altura mínima `48.dp` e `heading()` no bloco de código.
  - **`TabuleiroCanvas.kt`:** `minimumInteractiveComponentSize()` (48dp) nas pedras clicáveis de Dominó e `clearAndSetSemantics {}` nos textos/símbolos internos da `CartaTrucoVisual`.
  - **`TelaAcademiaPython.kt`:** botões da forca corrigidos de `44.dp` para `48.dp × 48.dp` + `clearAndSetSemantics {}`.
  - **`GerenciadorBluetoothDuelo.kt`:** removido `BluetoothAdapter.getDefaultAdapter()` (deprecado na API 31), usando apenas `bluetoothManager?.adapter`.
  - **`TelaYugiohLuna.kt` (`obterIdRecursoCarta`):** substituído `Resources.getIdentifier()` (`DiscouragedApi`, risco com `isShrinkResources = true`) por mapa estático `MAPA_IMAGENS_CARTAS_YUGIOH` (`R.drawable.carta_1` .. `R.drawable.carta_64`).
  - **Dependências AndroidX atualizadas (ambos `app/build.gradle.kts`):** `compose-bom:2025.05.00`, `core-ktx:1.15.0`, `lifecycle-runtime-ktx:2.8.7`, `activity-compose:1.10.1` (mantendo `minSdk = 21` e `compileSdk = 35`).
  - **APKs de Release gerados e validados (`assembleRelease` + `lintVitalRelease` + 22/22 testes JUnit):** `C:\jogos_acessivels\JogosDaLuna.apk` (atualizado também na raiz `G:\Meu Drive\JogosDaLuna.apk`) e `C:\jogos_acessivels\AcademiaPythonLuna.apk`.

### 2.3 Correção de Erros Graves nos Jogos Android + TDD (JUnit)
- Adicionado `testImplementation("junit:junit:4.13.2")` em ambos `app/build.gradle.kts`.
- **Yu-Gi-Oh! (`MotorYugioh.kt` e `TelaYugiohLuna.kt`) — 10 testes em `MotorYugiohTest.kt`:**
  1. Removidos setters perigosos `monstroJogador = ...` / `monstroOponente = ...` que davam `clear()` e apagavam os 3 monstros do campo ao destruir/reviver 1 carta. Criados `destruirMonstro()`, `aplicarBuracoNegro()`, `aplicarRaigeki()`, `aplicarRenascimentoDoMonstro()`, `aplicarEspadasDaLuz()`.
  2. Criados `obterProximoMonstroAtacanteJogador()` e `obterProximoMonstroMudarPosicaoJogador()` para permitir atacar e mudar posição do 2º e 3º monstros em campo.
  3. Corrigido foco do TalkBack na mão (`key(carta.id, idx)` sem `sel`) + `heading()` + `clearAndSetSemantics {}`.
  4. Corrigido vazamento visual e no TalkBack de cartas ocultas do oponente em `CardMonstroVisual` (e exibição real de `atkAtual`/`defAtual`).
  5. Alinhados os códigos dos 3 Deuses Egípcios (`DEUS_SLIFER`, `DEUS_OBELISCO`, `DRAGAO_RA`) e `FEITICEIRA` no catálogo + `aplicarEfeitoInvocacao()`.
  6. Armadilhas condicionais (`ARM_BURACO >= 1000`, `ARM_VIRUS_KAIBA >= 1500`) não são mais destruídas quando condição falha; `Jinzo` só anula armadilhas quando face para cima (`!oculto`); `Parede de Espelhos` anuncia redução de ATK.
  7. `obterFusoesPossiveisJogador()` exige `Polimerização` na mão; `Pote da Ganância` removido antes das compras; `avancarFaseTorneio` verifica Exodia; `CancellationException` relançada corretamente na corrotina da IA; texto do personalizador corrigido de "32 cartas" para 66 cartas; atalho `KEYCODE_0` para Deck 10.
  8. Corrigido modo `DUELO_BLUETOOTH` do Yu-Gi-Oh! (agora envia `"JOGAR"`, `"ATACAR"` e `"PASSAR"` e não executa a IA ao passar o turno).
- **Dominó e Truco (`MainActivity.kt`) — testes em `MotorDominoTest.kt` e `MotorTrucoTest.kt`:**
  - Corrigido o mesmo bug de perda de foco do TalkBack ao selecionar peças/cartas: removidos `estaSelecionada` (Dominó) e `selecionada` (Truco) das chamadas `key(...)`.
- **Guerra Estratégica: Rei do Crime (`MotorGuerraCrime.kt` e `TelaGuerraCrime.kt`) — testes em `MotorGuerraCrimeTest.kt`:**
  - Corrigido bug de recomposição do Jetpack Compose: `espionarCidade`, `realizarAtaque`, `finalizarTurno` e `GUERRA_CIDADE_TOMADA` agora substituem o elemento na `SnapshotStateList` (`cidades[idx] = cidade.copy(...)`) para atualizar o mapa imediatamente.
  - Adicionada validação contra quantidades negativas de tropas em `realizarAtaque`.
  - Corrigido componente reutilizável `BotaoAcessivel` em `TelaGuerraCrime.kt`: limpeza de emojis na `contentDescription`, `clearAndSetSemantics {}` no texto interno (sem fala duplicada), `defaultMinSize(minHeight = 58.dp)` (compatível com fontes grandes) e `heading()` nos títulos.
- **Bluetooth Universal (`TelaBluetoothUniversal.kt`):**
  - Adicionado `heading()` no título principal sem leitura do emoji decorativo e `clearAndSetSemantics {}` nos rótulos internos dos jogos da sala Bluetooth.

### 2.4 Novo Jogo: Fazenda Gado de Corte Acessível (Android + Bluetooth + TDD)
- Criado **`MotorFazendaGado.kt`** baseado em dados reais da pecuária brasileira (EMBRAPA, SENAR e CEPEA/ESALQ):
  - Ciclo completo (**Cria, Recria, Engorda e Matrizes**), raças **Nelore, Angus e Cruzamento F1 (Angus x Nelore)**, rendimento de carcaça (52% a 54%) e cálculo comercial da arroba (15 kg de carcaça).
  - Estações das **Águas** e **Seca**, 3 piquetes com **pastejo rotacionado** (recuperação natural em descanso + reforma/adubação), nutrição (**Pasto + Sal Mineral, Suplemento Proteico-Energético e Confinamento Intensivo**), sanidade (**vacinação contra clostridioses e vermifugação/carrapaticida**), reprodução própria com **Touro Nelore PO ou Angus PO** e cotação dinâmica da arroba (R$ 310 a R$ 410).
  - Protocolo **Bluetooth** (`FAZENDA_SYNC`, `FAZENDA_OFERTA`, `FAZENDA_OFERTA_ACEITA`, `FAZENDA_OFERTA_RECUSADA`, `FAZENDA_AJUDA_RACAO`, `FAZENDA_DESAFIO_INICIAR`) para comércio de lotes entre fazendas, envio de ração e **Desafio da Safra** (150 arrobas).
- Criado **`TelaFazendaGado.kt`** com acessibilidade nativa TalkBack + visual inclusivo para videntes e baixa visão:
  - `heading()`, `isTraversalGroup`, `stateDescription`, `clearAndSetSemantics {}` (zero emojis falados), alvos `>= 50dp`, `key(id)` estável, botão **Ouvir Resumo** (e atalhos de teclado `R`/`O`), alternância entre **Tema Fazenda** e **Modo Alto Contraste** e `PainelVisualFazenda` em Canvas ilustrativo sincronizado com estação, pasto e rebanho.
- Gerados 4 novos sons `.wav` em `res/raw/` (`mugido_gado.wav`, `sino_leilao.wav`, `chuva_pasto.wav`, `caminhao_boiadeiro.wav`) e integrados em `GerenciadorAudioVoz.kt`.
- **Progressão de Níveis, Caminhões Boiadeiros e Compra de Fazendas:**
  - Sistema de **5 níveis e XP** (`Pequeno Criador` até `Lenda da Pecuária Brasileira`), evoluindo ao cuidar do rebanho, reformar pasto, vender arrobas e expandir.
  - **3 Caminhões Boiadeiros** desbloqueados por nível + dinheiro (`Toco` Nv. 2, `Truck` Nv. 3, `Carreta 2 Andares` Nv. 4), com bônus real na venda ao frigorífico, desconto em compras, renda mensal de fretes, som próprio e ilustração no cenário da fazenda.
  - **Expansão de Fazendas** (`Fazenda São João` inicial + `Fazenda Boa Vista` Nv. 2, `Estância Pantanal` Nv. 3 e `Fazenda Imperial do Cerrado` Nv. 4), adicionando piquetes, capacidade, renda mensal e confinamento, além de botão **Continuar Jogando (Modo Império)** após alcançar a vitória.
- Integrado em `MainActivity.kt` (opção 6 do menu, `TelaJogo.FAZENDA_GADO`, SQLite `FAZENDA_GADO`), `GerenciadorBluetoothDuelo.kt` (`JogoBluetooth.FAZENDA_GADO`) e `TelaBluetoothUniversal.kt`.
- **TDD + Release validados:** 23 testes unitários em **`MotorFazendaGadoTest.kt`** (total **45/45 testes JUnit passando**), `lintVitalRelease` e `assembleRelease` concluídos com sucesso. APK atualizado em `C:\jogos_acessivels\JogosDaLuna.apk` e `G:\Meu Drive\JogosDaLuna.apk`.
- **Rebalanceamento econômico da Fazenda (Caminhões, Fazendas, Gado, Ração e Touro Reprodutor — TDD):**
  - Reduzido o custo dos caminhões boiadeiros e melhorado o retorno mensal e bônus de venda para permitir a compra logo após o primeiro ciclo sem zerar o capital de giro:
    - **Caminhão Boiadeiro Toco (Nv. 2):** de R$ 45.000 para **R$ 18.000**, frete mensal de R$ 600 para **R$ 900**, bônus de venda de 6% para **8%** e desconto de compra de 4% para **5%**.
    - **Caminhão Boiadeiro Truck (Nv. 3):** de R$ 95.000 para **R$ 42.000**, frete mensal de R$ 1.500 para **R$ 2.200** e bônus de venda de 10% para **12%**.
    - **Carreta Boiadeira 2 Andares (Nv. 4):** de R$ 180.000 para **R$ 85.000**, frete mensal de R$ 3.500 para **R$ 4.500** e bônus de venda de 14% para **16%**.
  - Ajustada a escada de preços das fazendas em harmonia com os caminhões: **Fazenda Boa Vista** (R$ 48.000), **Estância Pantanal** (R$ 95.000) e **Fazenda Imperial do Cerrado** (R$ 160.000).
  - Ajustados os preços de compra de gado (`Nelore` R$ 2.600, `Cruzamento F1` R$ 3.050, `Angus` R$ 3.400; multiplicadores `Recria` 1.32, `Engorda` 1.58, `Matrizes` 1.55) para garantir lucro líquido positivo em todas as fases (Cria, Recria e Engorda).
  - Reduzidos os custos de **ração/nutrição** e **touro reprodutor**: pacote de 20 sacos de ração de R$ 2.400 para **R$ 1.200** (emergencial de R$ 160 para **R$ 85/saco**; valor em patrimônio ajustado para R$ 60/saco), manutenção mensal de nutrição ajustada (Pasto R$ 40, Suplemento R$ 85, Confinamento R$ 160), **Touro Nelore PO** de R$ 9.500 para **R$ 4.800** e **Touro Angus PO** de R$ 12.500 para **R$ 6.500**.

### 2.5 Adequação Fiel do Yu-Gi-Oh! às Regras Oficiais Konami / Speed Duel (TDD)
- **Arquivos atualizados:** `MotorYugioh.kt`, `TelaYugiohLuna.kt` e `MotorYugiohTest.kt` (**25 testes JUnit novos/atualizados; total geral do app: 60/60 testes passando**).
- **Estrutura de Duelo, Turnos, Fases e Deck (Speed Duel oficial):**
  - 4000 LP, **4 cartas** na mão inicial (Turno 1 sem compra e sem Fase de Batalha), contagem individual de turnos (Turno 1 Jogador, Turno 2 Oponente, Turno 3 Jogador...).
  - Fases oficiais do turno (`FASE_PRINCIPAL`, `FASE_BATALHA`, `FASE_FINAL`): ao atacar entra na Fase de Batalha e bloqueia ações da Fase Principal (Speed Duel sem Main Phase 2).
  - **Limite máximo de 6 cartas na mão** na Fase Final (descarte automático do excesso ao cemitério).
  - **Deck Principal de 20 a 30 cartas** (antes aceitava mínimo 12), **1 cópia** para cada uma das 5 peças do Exodia (Limited = 1), máximo **3 cópias** para demais cartas e **Deck Adicional (Extra Deck)** separado para os 4 Monstros de Fusão (removidos dos decks principais e do gerador aleatório da Luna).
- **Campo, Zonas, Tributos e Invocações:**
  - Proibição de substituir monstro com as 3 Zonas de Monstro cheias (só abre espaço via Tributo ou Fusão usando material em campo).
  - **3 Zonas de Magia/Armadilha** (sem substituição ilegal) + **1 Zona de Magia de Campo**; Armadilhas registram `turnoColocada` e nunca ativam no mesmo turno em que foram baixadas.
  - Tributos oficiais: Níveis 1–4 = 0, 5–6 = 1, 7+ = 2; **3 tributos** apenas para os 3 Deuses Egípcios (que não podem ser Baixados em Defesa oculta).
  - Invocação-Especial (Fusão, Renascimento, Dragão Cibernético, Lava Golem) entra **sempre face para cima**; Invocação-Virar (Flip Summon) revela monstro oculto e dispara efeitos contínuos e Buraco Armadilha.
- **Armadilhas, Magias, Combate e Efeitos Oficiais:**
  - **Buraco Armadilha (Trap Hole)** agora ativa na Invocação-Normal ou Invocação-Virar (ATK >= 1000), e não na batalha nem em Invocação-Especial.
  - **Kuriboh** descartado da mão durante o cálculo de dano anula todo o dano de batalha.
  - **Raigeki** destrói **todos** os monstros do oponente; **Espadas da Luz Reveladora** dura **3 turnos** do oponente e revela todos os ocultos (tanto jogador quanto IA); **Hinotama** renomeada corretamente (500 de dano); **Limiter Removal** dobra ATK de Máquinas e destrói na End Phase; **Controlador de Inimigos** muda posição de batalha; **Arranha-Céu** é Magia de Campo (+1000 ATK para Herói Elemental apenas durante cálculo de dano contra ATK maior); **Mundo Toon** custa 1000 LP e permite ataque direto Toon.
  - **Parede de Espelhos** contínua (metade do ATK apenas no combate, manutenção 2000 LP na Standby Phase); **Máscara da Fraqueza** (-700 ATK até End Phase); **Tabuleiro do Destino** simétrico com 5 letras `F-I-N-A-L`.
  - **Deuses Egípcios oficiais:** Slifer (ATK/DEF dinâmico = `1000 × cartas na mão` e `-2000 ATK` em invocações rivais em Ataque, destruindo se chegar a 0), Obelisco (não-alvo, tributa 2 outros monstros para destruir todos do rival sem atacar no turno), O Dragão Alado de Rá (paga LP até 100 para ganhar ATK/DEF, sem Invocação Especial, paga 1000 LP para destruir 1 monstro); Slifer/Obelisco revividos vão ao cemitério na End Phase.
  - **Efeitos contínuos e de ignição corrigidos:** Feiticeira Negra (+300 dinâmico por Mago Negro em ambos cemitérios), Buster Blader (+500 dinâmico por Dragão no campo/cemitério rival), Senhor dos Dragões (protege Dragões de alvos), Dragão Cibernético (Invocação Especial da mão), Lava Golem (tributa 2 do oponente e causa 1000 de dano na Standby Phase), Mago do Tempo (apenas face para cima), Dragão Revólver (3 moedas, 2+ caras destrói alvo).
  - **Receitas oficiais de Fusão:** Dragão Branco Supremo (3 Dragões Brancos), Dragão Cibernético Final (3 Dragões Cibernéticos), Rei Ojama (Ojama Amarelo + Preto + Verde), Dragão Caveira Negro (Rei Caveira + Dragão Negro).
  - **Escolha de atacante e alvo do ataque** acessível na tela da Arena (além de botões de Ataque Direto Toon e habilidades de Ignição). IA e Bluetooth unificados com o motor oficial.

### 2.6 Correção do Deck de Bakura, Tabuleiro do Destino, Remoção de Armadilhas, Novas Fusões/Ritual e Auditoria Completa dos 11 Decks Yu-Gi-Oh! (TDD)
- **Arquivos atualizados:** `MotorYugioh.kt`, `TelaYugiohLuna.kt`, `MotorYugiohTest.kt` e `.gitignore` (**43 testes JUnit no Yu-Gi-Oh!; total geral do app: 78/78 testes passando**; catálogo ampliado para **97 cartas oficiais**, sendo **10 Monstros de Fusão no Deck Adicional**).
- **Três Fusões Clássicas de Matadores/Mestres de Dragões + Invocação-Ritual + Magias Clássicas (IDs 86 a 97):**
  - **Gaia, o Matador de Dragões (ID 88):** Fusão de **Gaia, o Cavaleiro Impetuoso (ID 86)** + **Maldição do Dragão (ID 87)**.
  - **Buster Blader, o Espadachim Destruidor de Dragões (ID 89):** Fusão de **Buster Blader (ID 3)** + **qualquer 1 monstro Dragão** (suporte a material por Tipo em `ReceitaFusaoYugioh`). Não pode atacar diretamente, força Dragões rivais face para cima à Posição de Defesa, ganha `+1000 ATK/DEF` por Dragão no campo/cemitério rival e causa dano perfurante.
  - **Soldado do Lustro Negro (ID 90)** + **Ritual do Lustro Negro (ID 91)** (Invocação-Ritual tributando níveis somados >= 8 da mão ou campo) + **Cavaleiro Mestre dos Dragões (ID 92)** (Fusão de Soldado do Lustro Negro + Dragão Branco Supremo, 5000/5000, `+500 ATK` por cada outro Dragão seu em campo).
  - **Espelho do Dragão (ID 93):** Invocação-Fusão de qualquer Dragão de Fusão banindo materiais do campo ou Cemitério.
  - **Desfazer Magia (ID 94)**, **Mil Facas (ID 95)**, **Explosão Branca de Destruição (ID 96)** e **Bola de Fogo Infernal (ID 97)** adicionadas aos decks correspondentes (Yugi, Kaiba, Joey, Luna e Faraó Atem).
- **Tabuleiro do Destino com as 4 Cartas Reais de Mensagem Espiritual (`I`, `N`, `A`, `L`) + Santuário Negro:**
  - Adicionadas as 4 cartas reais de Magia Contínua (**Mensagem Espiritual "I", "N", "A" e "L"**, IDs 70–73): não podem ser ativadas/baixadas manualmente da mão; são puxadas da mão ou do Deck pelo Tabuleiro do Destino na ordem exata `I -> N -> A -> L` (embaralhando o Deck ao puxar do Deck); se a próxima letra não estiver na mão nem no Deck, o Tabuleiro não avança.
  - Adicionada a Magia de Campo oficial **Santuário Negro (Dark Sanctuary, ID 74)**: permite colocar Mensagens Espirituais nas Zonas de Monstro (imunes a efeitos e ataques, sem bloquear ataques diretos, resolvendo o formato Speed Duel de 3 zonas) e faz o cara-ou-coroa defensivo ao sofrer ataque (se sair cara, nega o ataque e causa metade do ATK como dano).
  - Ao destruir o Tabuleiro do Destino **ou qualquer única Mensagem Espiritual** (via Tufão Espacial Místico, Espanador de Penas da Harpia ou Campo de Caça das Harpias), o Tabuleiro e todas as Mensagens Espirituais em campo vão imediatamente ao Cemitério.
- **Nova Mecânica Oficial de Remoção de Magias e Armadilhas:**
  - Adicionadas 3 cartas oficiais ao catálogo (IDs 67 a 69): **Tufão Espacial Místico (MST)**, **Espanador de Penas da Harpia** (Limitada a 1 cópia) e **Remover Armadilha**, com seleção acessível de alvo na Arena e uso inteligente pela IA + Bluetooth.
- **Auditoria Completa e Correção de Todos os 11 Decks Predefinidos (20 a 24 cartas válidas no Speed Duel, 0 Fusões no Main Deck, 7 Fusões no Deck Adicional):**
  - Adicionadas 16 cartas faltantes essenciais ao catálogo (IDs 70 a 85): Mensagens Espirituais I, N, A, L, Santuário Negro, **Paladino Negro (Fusão)**, **Flauta de Invocação de Dragões**, **Dragão Bebê**, **Dragão Milenar (Fusão)**, **Egoísta Elegante**, **Campo de Caça das Harpias**, **Sereia Toon**, **Índice de Conteúdo Toon**, **Herói Elemental Trovão Gigante (Fusão)**, **Sangan** e **Invocação Dupla**.
  - **Deck 1 (Yugi):** 2x Mago Negro + Buster Blader + Polimerização (**Paladino Negro** no Extra Deck), Sangan, Invocação Dupla, MST e Remover Armadilha.
  - **Deck 2 (Kaiba):** 3x Dragão Branco + 2x Senhor dos Dragões + 2x **Flauta de Invocação de Dragões** + 2x Saggi e Sangan para **Vírus Esmagador de Cartas oficial** (tributa Trevas <= 1000 ATK e destrói >= 1500 ATK no campo e na mão).
  - **Deck 3 (Joey):** Dragão Negro + Rei Caveira + 2x Mago do Tempo + 2x **Dragão Bebê** (**Dragão Milenar** e **Dragão Caveira Negro** no Extra Deck), 2x Jinzo, MST e Remover Armadilha.
  - **Deck 4 (Luna):** Mago Negro + Feiticeira Negra, Dragão Bebê + Mago do Tempo, 3x Dragão Branco, Sangan, MST e Espanador.
  - **Deck 5 (Mai):** 3x Dama Harpia + 2x **Irmãs de Harpia** (agora Invocação-Especial oficial via **Egoísta Elegante**) + 2x **Egoísta Elegante** + 2x **Campo de Caça das Harpias** (+200 ATK/DEF Besta Alada e destrói Magia/Armadilha ao invocar Harpia) + Espanador + MST.
  - **Deck 6 (Pegasus):** 3x Mundo Toon + 2x **Índice de Conteúdo Toon** + 3x **Sereia Toon** (sem tributo) + Crânio Toon + Manga Ryu-Ran Toon (com enjoo de invocação, 500 LP por ataque e autodestruição se Mundo Toon cair).
  - **Deck 7 (Bakura):** 12 monstros Demônio (incluindo Sangan, Kuriboh, Cavaleiro Sem Cabeça, La Jinn, **Diabound Kernel** com 2º efeito oficial de reduzir ATK e banir até a Standby, **Necrofear das Trevas** com Invocação-Especial oficial banindo 3 Demônios e posse de controle na End Phase), 2x Tabuleiro do Destino, as 4 cartas reais I-N-A-L, 2x Santuário Negro e MST.
  - **Deck 8 (Marik):** 7 monstros sem tributo + 2x **Invocação Dupla** + Sangan para viabilizar os 3 tributos de Rá, Lava Golem + Slifer integrados e MST.
  - **Deck 9 (Jaden):** removido Senhor dos Dragões inútil; adicionados 3x Sparkman + 3x Clayman + 2x Polimerização para **Herói Elemental Trovão Gigante** (com efeito oficial de descartar 1 e destruir alvo), 2x Arranha-Céu e Invocação Dupla.
  - **Deck 10 (Exodia):** 5 peças limitadas a 1 cópia + 2x **Sangan** (busca monstros <= 1500 ATK ao ir ao cemitério, priorizando peças do Exodia) + MST.
  - **Deck 11 (Deuses Egípcios):** 3 Deuses + 2x Sangan + 2x **Invocação Dupla** + tributos rápidos + MST.
  - **Outros ajustes oficiais:** **Dragão Cibernético Final** com dano perfurante; **Rei Ojama** bloqueando 2 Zonas de Monstro livres do oponente; **Parede de Espelhos** com botão de manter/destruir e proteção sob Jinzo; prioridade de armadilhas e imunidade de alvo corrigidas; **Gearfried** destruindo Equipamento da Necrofear; limpeza de emojis duplicados no TalkBack.

### 2.7 Novo Modo Independente: Torneio Carreira com Loja de Cartas + Motor de IA Inteligente da Luna (TDD)
- **Modos existentes 100% preservados:** `DUELO_AVULSO`, `TORNEIO` (Torneio da Luna clássico) e `DUELO_BLUETOOTH` permaneceram intactos.
- **Arquivos criados/atualizados:**
  - `MotorCarreiraYugioh.kt`: economia completa da Carreira (**Moedas de Duelo**, saldo inicial `300 MD`, Deck Inicial básico de `20 cartas` na coleção), raridades e preços (**Comum** 80 MD, **Rara** 180 MD, **Super Rara** 350 MD, **Lendária** 600 MD; venda por 50% com proteção de mínimo de 20 cartas), **4 Pacotes Surpresa** (3 cartas cada com garantia de raridade: Clássico 200 MD, Dragões e Heróis 280 MD, Sombras e Armadilhas 280 MD, Lendas e Deuses 450 MD), construtor de Deck Carreira restrito à coleção do jogador e `GeradorTorneioCarreiraYugioh` que **sorteia a Luna Inteligente aleatoriamente em qualquer rodada** (Quartas de Final, Semifinal ou Grande Final).
  - **Premiação do Torneio Carreira:** Quartas = `150 MD` (+100 MD se vencer a Luna), Semifinal = `250 MD` (+100 MD se vencer a Luna), Grande Final = `500 MD` (+150 MD se vencer a Luna), Derrota = `60 MD` de participação.
  - `MotorIaYugioh.kt`: novo motor tático inteligente em 10 etapas ordenadas para a Luna (e oponentes do Torneio Carreira):
    1. Compra/busca/campos antes de agir.
    2. Dano direto letal imediato.
    3. Remoção cirúrgica de backrow por prioridade (`Tabuleiro do Destino`/`Mensagens Espirituais` > `Necrofear` equipada > `Espadas da Luz` > `Mundo Toon` > `Parede de Espelhos` > `Campo` > oculta).
    4. Limpeza de campo estratégica (`Raigeki`, `Explosão Branca`, `Mil Facas`, `Lava Golem` e `Buraco Negro` usado **antes** de invocar e apenas em desvantagem, nunca desperdiçado vencendo).
    5. Invocações Especiais/Ritual/Fusão/Normal/Tributo com postura defensiva inteligente quando mais fraca e prioridade para `Jinzo` contra armadilhas.
    6. Renascimento pós-limpeza, cura e `Espadas da Luz`.
    7. Uso tático de efeitos de ignição (`Rá`, `Revólver`, `Trovão Gigante`, `Diabound`, `Mago do Tempo` apenas em desvantagem, `Vírus Esmagador`).
    8. `Controlador de Inimigos` virando monstros de alto ATK e baixa DEF para Defesa para destruí-los em batalha.
    9. Mudança de posição, `Limiter Removal` após invocar Máquinas e seleção prioritária de armadilhas.
    10. Ordem de combate otimizada (do menor ATK para o maior), considerando `Diabound +600`, `Arranha-Céu +1000`, dano perfurante e ataques diretos Toon.
    - `gerarDeckInteligenteLuna` monta deck equilibrado de 20 cartas com mínimo de 7–8 monstros sem tributo, remoção de backrow e contra-estratégia baseada nas jogadas aprendidas do usuário.
  - `BancoDadosJogosLuna.kt` (SQLite versão 2): novas tabelas `carreira_yugioh_perfil`, `carreira_yugioh_colecao` e `carreira_yugioh_deck` com migração segura (`CREATE TABLE IF NOT EXISTS`) em `onCreate` e `onUpgrade`, preservando todos os dados anteriores.
  - `TelaCarreiraLojaYugioh.kt` + integração em `TelaYugiohLuna.kt` e `MotorYugioh.kt` (`ModoJogoYugioh.TORNEIO_CARREIRA`): novas telas acessíveis (`CARREIRA_HUB`, `LOJA_CARTAS` com pacotes/filtros/compra/venda, `DECK_CARREIRA`, banner na Arena e tela pós-duelo com premiação e acesso direto à Loja).
  - **TDD + Release validados:** `MotorCarreiraEIaYugiohTest.kt` (8 testes novos) somados à suíte completa = **86/86 testes JUnit passando (0 falhas, 0 erros)**, `lintVitalRelease` e `assembleRelease` verdes.

### 2.8 Refatoração Estrutural Completa do Aplicativo Android
- **Objetivo:** eliminar os 3 arquivos monolíticos acima de 3.600 linhas (`MainActivity.kt`, `MotorYugioh.kt` e `TelaYugiohLuna.kt`), preservando 100% das regras, da API pública, do pacote `com.edson.dominoacessivel` e da acessibilidade TalkBack.
- **Modularização do Motor de Yu-Gi-Oh! (`MotorYugioh.kt` de 3.666 → 1.640 linhas):**
  - `ModelosYugioh.kt`: enums, modelos de carta, monstro em campo, backrow, decks, torneio, resultados e receitas de fusão.
  - `CatalogoYugioh.kt`: catálogo oficial de 97 cartas, 11 decks predefinidos, gerador aleatório da Luna e `CatalogoFusoesYugioh` (10 receitas).
  - `MotorYugiohEfeitos.kt`: extensões de `PartidaYugiohLuna` para ativação de magias e habilidades de ignição.
  - `MotorYugiohCombate.kt`: extensões de `PartidaYugiohLuna` para resolução unificada de combate e dano de LP.
  - `MotorYugiohFusoes.kt`: extensões de `PartidaYugiohLuna` para Polimerização e Espelho do Dragão.
- **Modularização das Telas de Yu-Gi-Oh! (`TelaYugiohLuna.kt` de 3.627 → ~865 linhas):**
  - `EstadoYugiohLuna.kt`: enum `SubTelaYugioh` e controlador `EstadoYugiohLuna` (duelos, torneios, carreira, Bluetooth e teclado).
  - `ComponentesYugioh.kt`: `MAPA_IMAGENS_CARTAS_YUGIOH`, `obterIdRecursoCarta` e `CardMonstroVisual`.
  - `TelaArenaYugioh.kt`: `SecaoArenaDueloYugioh`.
  - `TelaYugiohLuna.kt`: casca principal, seleção de deck, personalizador, sala Bluetooth e fim de duelo, com limpeza de emojis falados pelo TalkBack (`heading()` + `clearAndSetSemantics {}` em `SecaoBluetoothYugioh` e `SecaoFimDueloYugioh`).
- **Modularização de `MainActivity.kt` (de 3.667 → ~1.000 linhas):**
  - `TelaMenusPrincipais.kt`: `BarraAnuncioLiveRegion`, tela de nome, seleção de jogos, menu principal do Dominó, escolha de parceiro e tela de ajuda.
  - `TelaDominoLuna.kt`: lógica completa e telas Compose do Dominó Acessível (`TelaPartida`, `TelaFimPartida`).
  - `TelaTrucoLuna.kt`: lógica completa e telas Compose do Truco Paulista (`TelaPartidaTruco`, `TelaFimPartidaTruco`).
- **Validação final:** **86/86 testes JUnit passando (0 falhas, 0 erros)**, `lintVitalRelease` e `assembleRelease` sem erros nem avisos, APK atualizado em `C:\jogos_acessivels\JogosDaLuna.apk` e `G:\Meu Drive\JogosDaLuna.apk`, e enviado ao GitHub (`origin/main`).

### 2.9 Ampliação Aditiva do Yu-Gi-Oh!: Todos os Tipos Oficiais de Cartas, Restauração dos Decks e Montador de Baralho Próprio com Filtros (TDD)
- **Regra seguida à risca:** alterado **exclusivamente** o jogo Yu-Gi-Oh! (nenhum outro jogo foi modificado) e de forma **100% aditiva** (nenhuma carta existente dos IDs 1–97 nem dos 11 decks foi removida).
- **Restauração dos monstros nos 11 Decks Predefinidos:** mantidas todas as cartas da auditoria anterior e restaurados os monstros e cartas clássicas que haviam sido retirados anteriormente (ex.: Gearfried e Dragão Negro no Yugi, Giga Tech Wolf no Joey e na Mai, Dama Harpia na Luna, Soldado Gigante de Pedra e Dragão Branco Toon no Pegasus, Rei Caveira e Elfo Místico no Bakura, Senhor dos Dragões, Vorse Raider, Elfo Místico e Espadachim das Chamas no Jaden, Espadachim das Chamas e Mago do Tempo nos Deuses Egípcios). Limite máximo do Deck Principal ampliado para `20 a 60 cartas` e Deck Adicional para até `15 cartas`.
- **Pesquisa e implementação de TODOS os tipos oficiais de cartas do Yu-Gi-Oh! (catálogo ampliado de 97 para 360 cartas oficiais, IDs 98–240 em `CatalogoYugioh.kt` + IDs 241–360 em `CatalogoYugiohExpansao.kt`, 100% aditivo sem remover nada):**
  - **8 tipos de Monstro:** Normal, Efeito, Ritual (`Mago do Caos Negro`, `Dragão do Caos Máximo de Olhos Azuis`, `Renunciado`, `Fortaleza Baleia`, `Mago do Caos da Magia Negra`), Fusão (34 Monstros de Fusão com receitas reais incluindo `Armityle`, `Dragão Negro de Olhos Vermelhos Dragoon`, `Os Magos Negros`, `Mago Negro Cavaleiro Dragão`, `Amuleto do Dragão`, `Dragão Tirano de Olhos Azuis`, `Dragão Negro Cometa Meteoro`, `Rei Supremo Z-ARC`, `Cavaleiro Coringa Arcana`, `Herói do Destino Dragoon Final`, `Herói Elemental Zero Absoluto`, `Herói Mascarado Lei Negra`, `Neos do Arco-Íris`, `Chimeratech Rampage`, `Golem de Mecanismo Antigo Definitivo`), Sincro (`Odin`, `Thor`, `Loki`, `Baronne de Fleur`, `Trishula`, `Brionac`, `Dragão Fada Antigo`, `Dragão de Quasar Cadente`, `Dragão Nova Vermelha`, `Dragão de Sucata`, `Borreload Savage`, `Fórmula Sincron` + todos anteriores), Xyz (`AA-ZEUS`, `Número 62`, `Número 38`, `Cifra`, `Dragão Cibernético Nova`, `Gustav Max`, `Olhos Anômalos Absoluto`, `Número 11 Big Eye`, `Castel`, `Exciton` + todos anteriores), Pêndulo (`Astrógrafo`, `Maga da Harmonização`, `Olho da Sabedoria`, `Mestre Pêndulo` + todos anteriores) e Link (`Linkuriboh`, `I:P Masquerena`, `Cavaleiro Pesadelo Unicórnio`, `Borrelsword`, `Selene`, `Verte Anaconda`, `S:P Pequeno Cavaleiro`, `Accesscode Talker`, `Borreload`, `Apollousa`, `Firewall Dragon` + todos anteriores).
  - **6 habilidades de Monstro + clássicos lendários:** Virar/Flip, Toon, Espírito/Spirit, União/Union, Gêmeos/Gemini, Regulador/Tuner, Bestas Sagradas (`Uria`, `Hamon`, `Raviel`), Guardiões (`Sanga`, `Kazejin`, `Suijin`), Três Mosqueteiros (`Rainha`, `Rei`, `Valete`), `Inseto Rainha`, `Grande Mariposa Definitiva`, `Pescador Lendário`, `Vampiro Lorde`, `Doomking Balerdroch`, `Heróis do Destino`, `Bestas Cristalinas`, `Modo Esfera de Rá`, `Esfinges`, Hand Traps (`Ash Blossom`, `Maxx "C"`, `Nibiru`, `Ghost Ogre`, `Ghost Belle`, `Droll`, `Effect Veiler`) e todos os clássicos anteriores.
  - **6 tipos de Magia e 3 tipos de Armadilha completos:** incluindo `O Selo de Orichalcos`, `Reino Toon`, `Mundo Zumbi`, `Umi`, `Tempestade Relâmpago`, `Reforço do Exército`, `Enterro Tolo`, `Pote dos Desejos`, `Pote da Prosperidade`, `Chamado pela Tumba`, `Gota Proibida`, `Fusão de Olhos Vermelhos`, `Fusão Instantânea`, `Impermanência Infinita`, `Força Espelho Trêmula`, `Metalmorph`, `Drenar Habilidades`, `Igualmente Equilibrado`, `Julgamento de Anúbis` + todas anteriores.
- **Deck 12 na lista de decks ("Deck 12: Montar Meu Baralho Próprio") + Filtro Completo de Tipos de Cartas (`TelaYugiohLuna.kt` + `TelaMontadorBaralhoYugioh.kt` + `BancoDadosJogosLuna.kt` v3):**
  - A opção de montar e usar o baralho próprio fica diretamente **dentro da lista de decks** logo após o Deck 11 (com atalho de teclado `=`), salvando Deck Principal (20–60) e Deck Adicional (até 15) no SQLite (`baralho_proprio_yugioh`).
  - Componente acessível `PainelFiltroTiposCartasYugioh` com filtros rápidos (`Todas`, `No Baralho`, `Monstros`, `Magias`, `Armadilhas`, `Deck Adicional`) e painel expansível com todos os tipos específicos e habilidades oficiais, também integrado ao **Montar Deck da Carreira** e à **Loja de Cartas**.
- **Mecânicas jogáveis na Arena (`MotorYugiohExtraDeck.kt`, `TelaArenaYugioh.kt`):** suporte real a Invocação-Sincro, Invocação-Xyz com matérias e desassociação, Invocação-Link (sem DEF), Escalas e Invocação-Pêndulo, efeitos Virar, Espírito, Equipamento e Armadilhas de Resposta.
- **Validação final:** **98/98 testes JUnit passando (0 falhas, 0 erros)** incluindo 12 novos testes em `MotorBaralhoTiposYugiohTest.kt`, `lintVitalRelease` e `assembleRelease` verdes sem avisos, APK local atualizado em `C:\jogos_acessivels\JogosDaLuna.apk` (pendente aprovação do usuário para copiar ao Google Drive e fazer commit/push ao GitHub).

### 2.10 Auditoria Completa e Correção de Regras Oficiais do Yu-Gi-Oh! (TDD)
- **Escopo exclusivo:** somente arquivos do Yu-Gi-Oh! (`ModelosYugioh.kt`, `CatalogoYugioh.kt`, `MotorYugioh.kt`, `MotorYugiohCombate.kt`, `MotorYugiohExtraDeck.kt`, `MotorYugiohFusoes.kt`, `MotorYugiohEfeitos.kt`, `MotorIaYugioh.kt`, `EstadoYugiohLuna.kt`, `TelaArenaYugioh.kt`, `MotorBaralhoTiposYugiohTest.kt`), sem retirar nenhuma carta nem tocar em outros jogos.
- **Regras de Combate e Imunidades corrigidas (`MotorYugiohCombate.kt`):**
  - Regra oficial Konami de **0 ATK contra 0 ATK** em Posição de Ataque (nenhum dos dois monstros é destruído).
  - Proteção completa contra destruição em batalha para `Dragão de Olhos Azuis Gêmeo Explosivo`, `Armityle` e `Borrelsword` em todos os cenários (atacando, defendendo em Ataque, empate e Defesa).
  - Imunidade real a Armadilhas de `Dragão Tirano de Olhos Azuis` (ignora Força Espelho, Parede de Espelhos, Buraco Armadilha, Tributo Torrencial, etc.).
  - `Homem-Chama Alado`, `Homem-Chama Brilhante` e `Hamon` agora também causam dano extra ao destruir monstros em Posição de Defesa; `Dragão Vermelho Arquidemônio` destrói monstros em Defesa mesmo sem superar a DEF; `Besta Cristalina Tigre Topázio` ganha +400 ATK ao atacar; `Anjo Brilhante` ativa apenas ao ser destruído em batalha.
- **Regras de Armadilhas, Magias, Rituais e Efeitos Contínuos corrigidas (`MotorYugioh.kt`, `MotorYugiohEfeitos.kt`):**
  - **Golpe Solene (Solemn Strike)** corrigido para anular apenas **Invocação-Especial** (não Invocação-Normal), sem disparar efeitos de saída de campo (`Sangan`/`Necrofear`). **Julgamento Solene** agora anula Invocações (Normal, Virar, Especial) e também **Cartas de Magia**.
  - Armadilhas de resposta à invocação (`Julgamento Solene`, `Golpe Solene`, `Buraco Sem Fundo`, `Tributo Torrencial`) integradas a **todas** as Invocações Especiais e à Invocação-Virar; efeitos de entrada não disparam se a invocação for anulada.
  - Consequências oficiais unificadas ao destruir ou banir backrow (incluindo `Ciclone Cósmico`): sair `Reino Toon` ou `Mundo Toon` destrói os Toons; sair `Chamado dos Assombrados` ou `Enterro Prematuro` destrói o monstro revivido vinculado.
  - `Drenar Habilidades` cobra 1000 LP e anula efeitos contínuos e de ignição de monstros em campo; `Metalmorph` equipa no monstro mais forte concedendo +300 ATK/+300 DEF e metade do ATK do alvo ao declarar ataque; `Espadas da Luz Reveladora` dispara efeitos **Virar (Flip)** dos monstros revelados.
  - `Espada das Trevas da Destruição` exige monstro de Atributo Trevas; `Forma do Caos` e `Ritual de Magia Negra` agora suportam `Mago do Caos da Magia Negra` (ID 303) e `Fortaleza Baleia` (ID 304); `Ritual da Ilusão Negra` (Renunciado) respeita limite de zonas e resposta à invocação; `Fusão de Olhos Vermelhos` consome os materiais do Deck/mão/campo e impede Invocação Normal no turno; `Fusão Instantânea` impede atacar no turno; `Renascimento do Monstro` respeita `limiteZonasMonstro` (Rei Ojama) e preserva o **dono original** ao reviver do Cemitério rival.
  - `Dragão Poeira Estelar` se sacrifica para anular efeitos destrutivos (Raigeki, Buraco Negro, Explosão Branca, Tempestade Relâmpago, Força Espelho, Tributo Torrencial, Sakuretsu, Anel da Destruição) e retorna na Fase de Espera.
- **Regras de Extra Deck, Fusões e Efeitos de Monstros corrigidas (`MotorYugiohExtraDeck.kt`, `MotorYugiohFusoes.kt`, `CatalogoYugioh.kt`, `EstadoYugiohLuna.kt`, `TelaArenaYugioh.kt`):**
  - `gerarExtraDeckParaDeck` gera Extra Deck oficial de até **15 cartas sob medida** para cada um dos 11 Decks Predefinidos, garantindo que todas as fusões de cada deck fiquem disponíveis.
  - Matérias Xyz reais são armazenadas e enviadas ao Cemitério ao desassociar ou quando o Xyz sai do campo; implementados os efeitos de `AA-ZEUS`, `Cyber Dragon Nova`, `Gustav Max` e `Castel`.
  - Algoritmo oficial de **Link Rating** para Link-1 a Link-4 (corrigindo `Borrelsword`, `Unicórnio`, `Selene` e exigindo Nível 1 em `Linkuriboh`); implementados efeitos de entrada de `Aranha Link`, `Unicórnio`, `Selene`, `S:P Pequeno Cavaleiro`, `Baronne de Fleur`, `Trishula`, `Dragão Fada Antigo`, `Fórmula Sincron`, `Os Magos Negros`, `Cometa Meteoro`, `Mil-Olhos Restritos`, `Rei Supremo Z-ARC`, `Chimeratech Rampage`, `Uria`, `Aprendiz de Mago Ilusório`, `Bastão do Mago`, `Cavaleiro do Rei`, `A Pedra Branca da Lenda`, `Herói Elemental Zero Absoluto`, `Plataforma de Suporte Mecânico Pesado` e `Mago Ciberso`.
  - Remoção de emojis falados por voz em `EstadoYugiohLuna.kt` e filtro correto de Mensagens Espirituais nas seleções da Arena.
- **Validação final:** **101/101 testes JUnit passando (0 falhas, 0 erros)**, `lintVitalRelease` e `assembleRelease` verdes sem avisos, APK atualizado em `C:\jogos_acessivels\JogosDaLuna.apk` e `G:\Meu Drive\JogosDaLuna.apk` (`8.639.311` bytes) e enviado ao GitHub (`origin/main`).

---

## 3. Pendências e Próximos Passos (Consultar o Usuário Antes de Executar)

1. **Testar no celular Android** o novo `JogosDaLuna.apk` já disponível na raiz do Google Drive (`G:\Meu Drive\JogosDaLuna.apk`) e na pasta local.
2. **Imagens faltantes do Yu-Gi-Oh!:** `res/drawable` tem `carta_1.png` até `carta_64.png`; faltam `carta_65.png` (*Polimerização*) e `carta_66.png` (*Dragão Caveira Negro*), atualmente usando fallback `carta_1`.
3. **Testes TDD em Python (`pytest`):** criar suíte automatizada em Python para `acessibilidade_py.py`, `forca.py`, `domino.py`, `guerra_crime.py` e `academia_python_luna.py`.
4. **Melhorias opcionais no repositório GitHub (consultar o usuário antes):**
   - Atualizar `README.md` (atualmente tem apenas 1 linha).
   - Remover senhas padrão de keystore hardcoded nos dois `app/build.gradle.kts` (`"android123"`).
   - Confirmar com o usuário se `dominó.py` (com acento) e `domino.py` (sem acento) devem ser unificados.
   - Confirmar se a subpasta `G:\Meu Drive\jogos_acessivels` deve ser removida ou mantida no Google Drive.

---

## 4. Comandos Úteis de Verificação Rápida

- **Testes unitários Android (TDD):**
  ```powershell
  cd C:\jogos_acessivels\JogosDaLuna_Android
  .\gradlew.bat testDebugUnitTest compileDebugKotlin
  ```
- **Compilação AcademiaPython Android:**
  ```powershell
  cd C:\jogos_acessivels\AcademiaPython_Android
  .\gradlew.bat compileDebugKotlin
  ```
- **Validação Python:**
  ```powershell
  cd C:\jogos_acessivels
  python -m py_compile acessibilidade_py.py menu_principal.py forca.py domino.py "dominó.py" guerra_crime.py academia_python_luna.py academia_python\modulos\voz_sons.py
  ```
