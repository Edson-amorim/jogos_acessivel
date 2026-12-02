import os
import random

try:
    import winsound
except ImportError:
    winsound = None

try:
    from acessibilidade_py import falar as _falar_leitor
except Exception:
    _falar_leitor = None

PASTA_SONS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "sons")


def falar(texto, interromper=True):
    """Exibe a mensagem no console e envia ao leitor de telas ativo."""
    print(texto)
    if _falar_leitor:
        _falar_leitor(texto, interromper=interromper)


def tocar_som(nome_arquivo):
    """Reproduz efeito sonoro .wav leve da pasta sons/ quando disponível."""
    if not winsound:
        return
    caminho = os.path.join(PASTA_SONS, nome_arquivo)
    if os.path.exists(caminho):
        try:
            winsound.PlaySound(caminho, winsound.SND_FILENAME | winsound.SND_ASYNC)
        except Exception:
            pass


def escolher_palavra():
    palavras = [
        "python", "programacao", "computador", "teclado",
        "acessibilidade", "leitor", "algoritmo", "variavel",
        "funcao", "biblioteca"
    ]
    return random.choice(palavras)


def mostrar_progresso(palavra, letras_certas):
    progresso = ""
    for letra in palavra:
        if letra in letras_certas:
            progresso += letra + " "
        else:
            progresso += "_ "
    return progresso.strip()


def progresso_falado(palavra, letras_certas):
    """Formata o progresso de forma clara para leitores de tela, evitando leitura repetitiva de underline."""
    partes = [letra if letra in letras_certas else "espaço" for letra in palavra]
    return ", ".join(partes)


def jogar():
    palavra = escolher_palavra()
    letras_certas = set()
    letras_erradas = set()
    tentativas_restantes = 6

    falar(
        f"Bem-vindo ao jogo da forca! A palavra tem {len(palavra)} letras. "
        f"Você tem {tentativas_restantes} tentativas erradas permitidas.",
        interromper=True,
    )
    print()

    while tentativas_restantes > 0:
        progresso_visual = mostrar_progresso(palavra, letras_certas)
        print(f"Palavra: {progresso_visual}")
        print(f"Tentativas restantes: {tentativas_restantes}")

        resumo_voz = (
            f"Palavra: {progresso_falado(palavra, letras_certas)}. "
            f"Tentativas restantes: {tentativas_restantes}."
        )
        if letras_erradas:
            erradas_txt = ", ".join(sorted(letras_erradas))
            print(f"Letras erradas já tentadas: {erradas_txt}")
            resumo_voz += f" Letras erradas: {erradas_txt}."

        if _falar_leitor:
            _falar_leitor(resumo_voz, interromper=False)

        chute = input("Digite uma letra: ").strip().lower()

        if len(chute) != 1 or not chute.isalpha():
            tocar_som("erro.wav")
            falar("Por favor, digite apenas uma letra válida.")
            print()
            continue

        if chute in letras_certas or chute in letras_erradas:
            tocar_som("erro.wav")
            falar("Você já tentou essa letra. Tente outra.")
            print()
            continue

        if chute in palavra:
            letras_certas.add(chute)
            tocar_som("vitoria.wav")
            falar(f"Boa! A letra '{chute}' está na palavra.")
        else:
            letras_erradas.add(chute)
            tentativas_restantes -= 1
            tocar_som("erro.wav")
            falar(f"A letra '{chute}' não está na palavra.")

        print()

        if all(letra in letras_certas for letra in palavra):
            tocar_som("campeao.wav")
            falar(f"Parabéns! Você acertou a palavra: {palavra}")
            return

    tocar_som("derrota.wav")
    falar(f"Suas tentativas acabaram. A palavra era: {palavra}")


def main():
    jogar()
    while True:
        continuar = input("Deseja jogar novamente? (s/n): ").strip().lower()
        if continuar == "s":
            print()
            jogar()
        else:
            falar("Obrigado por jogar!")
            break


if __name__ == "__main__":
    main()
