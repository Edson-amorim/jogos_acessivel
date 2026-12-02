# Diretrizes para Agentes — Projeto Jogos Acessíveis

Este documento define as regras obrigatórias que qualquer agente de IA ou colaborador deve seguir ao criar, alterar, auditar ou preparar entregas neste projeto (`C:\jogos_acessivels`).

---

## 1. Acessibilidade Obrigatória em Tudo

**Tudo o que for criado ou modificado neste projeto deve ser pensado e implementado com acessibilidade desde o início**, abrangendo todas as frentes do repositório (Python/Desktop, Android e Web):

- **Compatibilidade total com leitores de tela nativos:**
  - **Windows / PC:** NVDA, JAWS e Narrador do Windows, sem sobreposição de vozes (evitar sintetizadores SAPI paralelos que atropelem o leitor de tela ativo).
  - **Android:** TalkBack e recursos nativos de acessibilidade do Android / Jetpack Compose.
  - **Web:** Leitores de tela (NVDA, JAWS, VoiceOver, TalkBack) e navegação 100% por teclado, seguindo **WCAG 2.2 nível AA**.
- **Navegação clara e previsível:**
  - Controle completo por teclado (setas, Tab, Enter, Espaço, Esc e atalhos documentados).
  - Áreas clicáveis/tocáveis com tamanho mínimo de **48dp × 48dp** no Android e foco visível (`:focus-visible`) na Web.
  - Contraste mínimo de **4,5:1** para texto normal e **3:1** para texto grande/elementos de interface.
  - Semântica limpa: usar cabeçalhos reais (`heading()` no Compose, `<h1>`–`<h2>` sem pular níveis no HTML), landmarks (`<header>`, `<main>`, `<nav>`, `<footer>`) e ocultar emojis/ícones decorativos da leitura falada (`aria-hidden="true"` na Web; `clearAndSetSemantics` nos textos decorativos no Compose) para não poluir a fala do leitor de tela.
- **Feedback multimodal:** sempre combinar leitura acessível clara com pistas sonoras não invasivas e texto legível na tela.

---

## 2. Pesquisa Obrigatória na Internet e Substituição de Componentes Não Aprovados

Antes de manter, reutilizar ou adicionar qualquer biblioteca, API ou componente de acessibilidade no projeto, o agente DEVE:

1. **Inspecionar os componentes de acessibilidade existentes no projeto.**
2. **Pesquisar na internet** o status atual de manutenção, aprovação oficial (Google/Android, W3C/WCAG, comunidade Python/NVDA) e aceitação de mercado de cada componente.
3. **Identificar componentes não aprovados, obsoletos, sem manutenção ou marcados como antipadrão (`deprecated`).**
4. **Propor e realizar a substituição por componentes consolidados e aceitos no mercado**, sempre consultando o usuário antes de mudanças estruturais ou instalações de novas dependências.

### Referência de Auditoria de Mercado (Atualizada — Componentes Substituídos)

| Plataforma | Componente / Prática Não Aprovada ou Obsoleta | Problema Identificado | Substituto de Aceitação no Mercado (Aplicado) |
| :--- | :--- | :--- | :--- |
| **Python (Windows)** | `accessible_output2` | Projeto legado / sem manutenção ativa recente | **`accessible-output3`** (instalado e ativo em `acessibilidade_py.py` e `DominoAcessivel.spec`; `accessible-output2` removido) + suporte pronto para `cytolk` |
| **Python (Windows)** | Síntese SAPI / `winsound.Beep` isolado no lugar de fala | Atropela o leitor de tela ou não comunica o texto ao usuário cego | Saída direta para o leitor de tela ativo (`accessible_output3` / `cytolk`) + efeitos sonoros `.wav` leves |
| **Android (Kotlin / Compose)** | `View.announceForAccessibility()` e `AccessibilityEvent.TYPE_ANNOUNCEMENT` | **Deprecados oficialmente pelo Google no Android 16 (API 36)**; causam sobreposição de fala no TalkBack | **`Modifier.semantics { liveRegion = LiveRegionMode.Polite / Assertive }`** (`BarraAnuncioLiveRegion`) e **`paneTitle`** em todas as telas |
| **Android (Kotlin / Compose)** | `TextToSpeech` interno rodando junto com o TalkBack | Sobrepõe e compete com a voz do TalkBack configurado pelo usuário | Removido de `AcademiaPython_Android` e `JogosDaLuna_Android`; leitura delegada à árvore semântica nativa + Live Region do TalkBack |
| **Android (Kotlin / Compose)** | `Modifier.semantics { contentDescription = ... }` somado a `Text` filho com emojis/símbolos e alvos `< 48dp` | Faz o TalkBack ler o conteúdo duplicado ou pronunciar símbolos decorativos (`◀`, `▶`, `✔`, `🔊`, `↩`, `🂠`, `★`) | Rótulos falados limpos + `clearAndSetSemantics {}` nos textos puramente visuais, `heading()` nos títulos e `minimumInteractiveComponentSize()` / `48.dp` mínimos |
| **Web (HTML / CSS)** | Falta de landmarks, pulo de `<h1>` para `<h3>`, contraste < 4,5:1, emojis sem `aria-hidden` e ausência de `:focus-visible` | Viola diretrizes **WCAG 2.2 AA** | HTML5 semântico (`<header>`, `<main>`, `<nav>`, `<footer>`), skip link, hierarquia correta de títulos, contraste ≥ 4,5:1, `aria-hidden="true"` em ícones decorativos, `:focus-visible` e `@media (prefers-reduced-motion: reduce)` |

---

## 3. TDD Obrigatório (Test-Driven Development)

Todo desenvolvimento de novas funcionalidades, correções de bugs ou refatorações neste projeto **DEVE seguir TDD (Desenvolvimento Guiado por Testes) de forma obrigatória**:

1. **Red (Teste que falha primeiro):** antes de corrigir um erro ou criar uma regra/componente, escrever um teste automatizado que reproduza o erro ou especifique o comportamento esperado (incluindo requisitos de acessibilidade).
2. **Green (Implementação mínima correta):** implementar a correção ou funcionalidade no código de produção até que todos os testes passem.
3. **Refactor (Refatoração segura):** limpar e melhorar o código mantendo 100% da suíte de testes verde.
4. **Ferramentas padrão de mercado por plataforma:**
   - **Android / Kotlin:** `JUnit 4/5` para testes unitários de motores de jogo e regras (`src/test/java/...`), e testes de semântica do Jetpack Compose (`androidx.compose.ui:ui-test-junit4`) para acessibilidade de telas.
   - **Python:** `pytest` para motores de jogo, adaptador de acessibilidade e validações de fluxo.
5. **Critério de conclusão:** nenhuma correção de erro grave ou nova funcionalidade pode ser dada como concluída sem testes automatizados passando (`gradlew testDebugUnitTest` no Android e `pytest` no Python).

---

## 4. Regra de Ouro: NÃO Inventar Nada Sem Consultar o Usuário

- **Nunca inventar** novas funcionalidades, jogos, telas, modos de jogo, textos criativos, regras de negócio, alterações de arquitetura ou remoções de recursos sem consultar e obter aprovação explícita do usuário antes.
- **Nunca instalar** bibliotecas externas, alterar versões de SDK, modificar keystores ou executar `git push` / uploads sem pedir confirmação prévia.
- Quando identificar melhorias recomendadas, falhas ou substituições de maior impacto, **apresente as opções de forma clara, explique o motivo e aguarde a decisão do usuário** antes de implementar.

---

## 5. Distribuição: GitHub e Google Drive

Todo o conteúdo criado e mantido neste projeto tem como destino final:

1. **GitHub do usuário:** `https://github.com/Edson-amorim/jogos_acessivel` (código-fonte, documentação, histórico versionado e releases).
2. **Google Drive:** distribuição de instaladores, executáveis (`.exe`), pacotes Android (`.apk`) e materiais prontos para usuários finais.

### Cuidados Obrigatórios para Publicação e Distribuição

- **Segurança antes do envio ao GitHub:** nunca commitar senhas, tokens, arquivos `.jks`/keystores privados ou credenciais em texto puro (verificar `.gitignore` e arquivos `build.gradle.kts` antes de publicar).
- **Organização e limpeza:** evitar duplicação desnecessária de arquivos e manter o `README.md` claro e acessível, com instruções de instalação e uso para leitores de tela.
- **Pacotes prontos para o Google Drive:** antes de gerar `.apk` ou `.exe` para distribuição, validar que não há erros de importação/compilação e que todos os fluxos críticos foram testados com foco em acessibilidade.
- **Idioma padrão:** toda documentação, código de interface, mensagens de voz e comunicação com o usuário devem estar em **português do Brasil (`pt-BR`)**.

---

## 6. Continuidade de Sessão e `handoff.md`

Para evitar perda de qualidade quando a janela de contexto ficar grande:

1. **Manter `C:\jogos_acessivels\handoff.md` sempre atualizado** ao final de blocos importantes de trabalho, registrando: o que já foi concluído, arquivos alterados, testes executados, decisões tomadas pelo usuário e próximos passos pendentes.
2. **Ao iniciar uma nova sessão** (ou quando o usuário solicitar a troca de sessão por causa da janela de contexto), o agente DEVE ler primeiro `agents.md` e `handoff.md` antes de qualquer edição.
3. **Antes de abrir uma nova sessão**, atualizar `handoff.md` com o estado exato atual para retomada imediata sem retrabalho.

