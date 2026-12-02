"""
Módulo de Acessibilidade e Efeitos Sonoros para a versão Python da Academia Python da Luna.
Utiliza o adaptador unificado de acessibilidade (cytolk / accessible_output3 / fallback)
para envio direto ao leitor de telas nativo e efeitos sonoros em arquivos .wav.
A síntese por SAPI foi removida para não atropelar a tecnologia assistiva do sistema.
"""

import os
import sys

try:
    import winsound
except ImportError:
    winsound = None

PASTA_BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PASTA_RAIZ = os.path.dirname(PASTA_BASE)
if PASTA_RAIZ not in sys.path:
    sys.path.insert(0, PASTA_RAIZ)

try:
    from acessibilidade_py import falar as _falar_adaptador
except Exception:
    _falar_adaptador = None

PASTA_SONS = os.path.join(PASTA_RAIZ, "sons")


def falar(texto, interromper=True):
    """Envia o texto para o leitor de telas do sistema se disponível."""
    if _falar_adaptador:
        _falar_adaptador(texto, interromper=interromper)


def _tocar_som(nome_arquivo, freqs_fallback):
    if not winsound:
        return
    caminho = os.path.join(PASTA_SONS, nome_arquivo)
    if os.path.exists(caminho):
        try:
            winsound.PlaySound(caminho, winsound.SND_FILENAME | winsound.SND_ASYNC)
            return
        except Exception:
            pass
    for freq, dur in freqs_fallback:
        try:
            winsound.Beep(freq, dur)
        except Exception:
            pass


def som_navegar():
    _tocar_som("navegar.wav", [(800, 30)])


def som_confirmar():
    _tocar_som("batida.wav", [(1200, 60)])


def som_acerto():
    _tocar_som("vitoria.wav", [(1000, 100), (1400, 150)])


def som_erro():
    _tocar_som("erro.wav", [(400, 200)])


def som_conclusao():
    _tocar_som("campeao.wav", [(800, 100), (1000, 100), (1200, 100), (1600, 300)])


# Alias mantido para compatibilidade com academia_python_luna.py
som_campeao = som_conclusao
