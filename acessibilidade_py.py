"""
Adaptador Unificado de Acessibilidade para Python (Windows / Leitor de Telas).

Componentes modernos aceitos pela comunidade (conforme agents.md):
1. cytolk (quando disponível na plataforma/versão do Python)
2. accessible_output3 (sucessor mantido para NVDA, JAWS e leitores de tela no Windows)

O pacote legado accessible_output2 foi removido e a síntese SAPI paralela
não é forçada para evitar sobreposição com o leitor de telas do sistema.
"""

import atexit


class _AdaptadorCytolk:
    nome = "cytolk"

    def __init__(self, modulo_tolk):
        self._tolk = modulo_tolk
        self._tolk.load()
        try:
            # Evita ativar SAPI paralelo para não atropelar o leitor de tela do sistema
            self._tolk.try_sapi(False)
        except Exception:
            pass
        atexit.register(self._descarregar)

    def _descarregar(self):
        try:
            self._tolk.unload()
        except Exception:
            pass

    def speak(self, texto, interrupt=True):
        if not texto:
            return
        try:
            self._tolk.output(str(texto), interrupt=bool(interrupt))
        except Exception:
            try:
                self._tolk.speak(str(texto), interrupt=bool(interrupt))
            except Exception:
                pass


class _AdaptadorAccessibleOutput3:
    nome = "accessible_output3"

    def __init__(self, instancia_auto):
        self._auto = instancia_auto

    def speak(self, texto, interrupt=True):
        if not texto:
            return
        try:
            self._auto.speak(str(texto), interrupt=bool(interrupt))
        except Exception:
            pass


def _inicializar_falador():
    # 1. cytolk (wrapper moderno sobre Tolk, se instalado no ambiente)
    try:
        from cytolk import tolk
        return _AdaptadorCytolk(tolk)
    except Exception:
        pass

    # 2. accessible_output3 (componente moderno instalado para Python 3.13)
    try:
        from accessible_output3.outputs.auto import Auto
        return _AdaptadorAccessibleOutput3(Auto())
    except Exception:
        pass

    return None


_falador = _inicializar_falador()


def obter_falador():
    """Retorna o adaptador de leitor de tela ativo (ou None se indisponível)."""
    return _falador


def motor_voz_ativo():
    """Retorna o nome do componente de acessibilidade em uso no momento."""
    return _falador.nome if _falador else "console"


def falar(texto, interromper=True):
    """Envia o texto ao leitor de telas ativo sem sobrepor com SAPI."""
    if not texto or not _falador:
        return
    try:
        _falador.speak(str(texto), interrupt=bool(interromper))
    except Exception:
        pass
