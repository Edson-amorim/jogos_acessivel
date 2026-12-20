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
