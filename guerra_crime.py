"""
Guerra Estratégica: O Rei do Crime
----------------------------------
Jogo tático e de estratégia acessível para deficientes visuais e amantes de estratégia.
Início: 10 soldados, 1 helicóptero, 1 tanque, armamentos e R$ 4.000.
Objetivo: Conquistar as cidades e se consagrar como o Supremo Rei do Crime.
"""

import os
import sys
import random
import time

try:
    import winsound
except ImportError:
    winsound = None

try:
    from acessibilidade_py import obter_falador
    _falador = obter_falador()
except Exception:
    _falador = None

PASTA_SONS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "sons")


def falar(texto, interromper=True):
    print(f"\n>> {texto}")
    if _falador:
        try:
            _falador.speak(texto, interrupt=interromper)
            return
        except Exception:
            pass


def tocar_som(nome):
    if not winsound:
        return
    caminho = os.path.join(PASTA_SONS, nome)
    if os.path.exists(caminho):
        try:
            winsound.PlaySound(caminho, winsound.SND_FILENAME | winsound.SND_ASYNC)
        except Exception:
            pass


def limpar():
    os.system("cls" if os.name == "nt" else "clear")


class EstadoJogo:
    def __init__(self):
        self.turno = 1
        self.dinheiro = 4000
        self.soldados = 10
        self.helicopteros = 1
        self.tanques = 1
        self.pistolas = 10
        self.fuzis = 4
        self.rpgs = 1
        self.coletes = 5
        self.drones = 1
        self.estrelas_policia = 0
        self.turnos_paz = 0

        self.cidades = [
            {
                "id": 1,
                "nome": "Santos & Baixada",
                "apelido": "Docas do Porto",
                "renda": 1800,
                "soldados": 8,
                "fuzis": 4,
                "rpgs": 0,
                "tanques": 0,
                "helicopteros": 0,
                "dominada": False,
                "espionada": False,
            },
            {
                "id": 2,
                "nome": "Campinas & Polo Logístico",
                "apelido": "Rodovias e Indústrias",
                "renda": 3200,
                "soldados": 16,
                "fuzis": 8,
                "rpgs": 2,
                "tanques": 1,
                "helicopteros": 0,
                "dominada": False,
                "espionada": False,
            },
            {
                "id": 3,
                "nome": "Rio de Janeiro",
                "apelido": "Costa Dourada e Morros",
                "renda": 5500,
                "soldados": 22,
                "fuzis": 14,
                "rpgs": 3,
                "tanques": 1,
                "helicopteros": 1,
                "dominada": False,
                "espionada": False,
            },
            {
                "id": 4,
                "nome": "São Paulo Capital",
                "apelido": "O Trono do Rei do Crime",
                "renda": 12000,
                "soldados": 35,
                "fuzis": 25,
                "rpgs": 6,
                "tanques": 2,
                "helicopteros": 2,
                "dominada": False,
                "espionada": False,
            },
        ]


def menu_trabalhos(estado):
    while True:
        limpar()
        print("=" * 60)
        print("         CENTRAL DE OPERAÇÕES & TRABALHOS NO SUBMUNDO")
        print("=" * 60)
        print(f"Saldo Atual: R$ {estado.dinheiro} | Soldados: {estado.soldados} | Polícia: {'⭐' * estado.estrelas_policia}")
        print("1 - Vigia & Frete Discreto (Lucro: R$ 500 a R$ 800 | Risco: 0%)")
        print("2 - Contrabando no Porto (Lucro: R$ 1.500 a R$ 2.500 | Risco Polícia: 20%)")
        print("3 - Cobrança de Segurança & Proteção (Lucro: R$ 3.000 a R$ 4.500 | Risco: 35%)")
        print("4 - Assalto a Carro-Forte Central (Lucro: R$ 7.000 a R$ 11.000 | Risco: 50%)")
        print("0 - Voltar ao Quartel-General")
        print("=" * 60)

        op = input("\nEscolha a operação: ").strip()
        if op == "0":
            break

        configs = {
            "1": ("Vigia & Frete", 500, 800, 0, 1),
            "2": ("Contrabando no Porto", 1500, 2500, 20, 2),
            "3": ("Cobrança de Segurança", 3000, 4500, 35, 4),
            "4": ("Assalto a Carro-Forte", 7000, 11000, 50, 6),
        }

        if op in configs:
            nome, g_min, g_max, risco, soldados_req = configs[op]
            if estado.soldados < soldados_req:
                tocar_som("erro.wav")
                falar(f"Tropas insuficientes! Essa operação exige pelo menos {soldados_req} soldados.")
                input("Pressione Enter para continuar...")
                continue

            lucro = random.randint(g_min, g_max)
            estado.dinheiro += lucro
            tocar_som("moeda.wav")
            msg = f"Operação {nome} concluída! Você arrecadou R$ {lucro}."

            if random.randint(0, 100) < risco:
                estado.estrelas_policia = min(5, estado.estrelas_policia + 1)
                tocar_som("tiro.wav")
                msg += f" ATENÇÃO! A polícia interceptou pistas. Nível de procurado subiu para {estado.estrelas_policia} estrelas!"
                if (op in ["3", "4"]) and estado.soldados > 1 and random.choice([True, False]):
                    estado.soldados -= 1
                    msg += " 1 soldado seu foi baleado ou preso no confronto!"

            falar(msg)
            input("\nPressione Enter para continuar...")


def menu_mercado(estado):
    itens = [
        ("1", "Recrutar 1 Soldado", 800, "soldados"),
        ("2", "Colete Balístico Kevlar", 600, "coletes"),
        ("3", "Pistola 9mm", 400, "pistolas"),
        ("4", "Fuzil de Assalto AR/AK", 1500, "fuzis"),
        ("5", "Lança-Roguetes RPG", 3500, "rpgs"),
        ("6", "Drone de Reconhecimento", 2000, "drones"),
        ("7", "Helicóptero de Ataque", 15000, "helicopteros"),
        ("8", "Tanque Blindado de Guerra", 25000, "tanques"),
    ]

    while True:
        limpar()
        print("=" * 60)
        print("         MERCADO NEGRO DE ARMAS & REFORÇOS")
        print("=" * 60)
        print(f"Saldo: R$ {estado.dinheiro} | Soldados: {estado.soldados} | Helicópteros: {estado.helicopteros} | Tanques: {estado.tanques}")
        print(f"Arsenal: {estado.pistolas} Pistolas, {estado.fuzis} Fuzis, {estado.rpgs} RPGs, {estado.coletes} Coletes, {estado.drones} Drones")
        print("-" * 60)
        for num, nome, preco, chave in itens:
            print(f"{num} - {nome} (R$ {preco})")
        print("0 - Voltar ao Quartel-General")
        print("=" * 60)

        op = input("\nEscolha o item para comprar: ").strip()
        if op == "0":
            break

        item_escolhido = next((it for it in itens if it[0] == op), None)
        if item_escolhido:
            _, nome, preco, chave = item_escolhido
            if estado.dinheiro < preco:
                tocar_som("erro.wav")
                falar(f"Saldo insuficiente! Você tem R$ {estado.dinheiro}, mas {nome} custa R$ {preco}.")
            else:
                estado.dinheiro -= preco
                setattr(estado, chave, getattr(estado, chave) + 1)
                if chave == "soldados":
                    estado.pistolas += 1
                if chave == "helicopteros":
                    tocar_som("helicoptero.wav")
                elif chave == "tanques":
                    tocar_som("explosao.wav")
                elif chave in ["fuzis", "rpgs"]:
                    tocar_som("tiro.wav")
                else:
                    tocar_som("moeda.wav")
                falar(f"Compra realizada com sucesso: {nome}! Seu novo saldo é R$ {estado.dinheiro}.")
            input("\nPressione Enter para continuar...")


def menu_diplomacia(estado):
    while True:
        limpar()
        print("=" * 60)
        print("         SALA DE DIPLOMACIA, SUBORNOS & ACORDOS")
        print("=" * 60)
        print(f"Saldo: R$ {estado.dinheiro} | Nível de Procurado: {'⭐' * estado.estrelas_policia} ({estado.estrelas_policia} estrelas)")
        print(f"Turnos de Paz Restantes: {estado.turnos_paz}")
        print("-" * 60)
        print("1 - Subornar Delegado da Polícia (Custa R$ 1.200 - Reduz 1 estrela)")
        print("2 - Acordo de Paz com Facções Neutras (Custa R$ 2.500 - 3 turnos sem invasões)")
        print("0 - Voltar ao Quartel-General")
        print("=" * 60)

        op = input("\nEscolha a ação diplomática: ").strip()
        if op == "0":
            break
        elif op == "1":
            if estado.estrelas_policia <= 0:
                falar("Sua ficha já está limpa! Não há estrelas de procurado ativas.")
            elif estado.dinheiro < 1200:
                tocar_som("erro.wav")
                falar("Dinheiro insuficiente para o suborno (R$ 1.200).")
            else:
                estado.dinheiro -= 1200
                estado.estrelas_policia -= 1
                tocar_som("moeda.wav")
                falar(f"Suborno aceito! Nível de procurado reduzido para {estado.estrelas_policia} estrelas.")
            input("\nPressione Enter para continuar...")
        elif op == "2":
            if estado.dinheiro < 2500:
                tocar_som("erro.wav")
                falar("Dinheiro insuficiente para o pacto de paz (R$ 2.500).")
            else:
                estado.dinheiro -= 2500
                estado.turnos_paz += 3
                tocar_som("moeda.wav")
                falar("Pacto de não-agressão firmado! Suas cidades estão seguras por 3 turnos.")
            input("\nPressione Enter para continuar...")


def realizar_ataque_militar(estado, cidade):
    limpar()
    print("=" * 60)
    print(f"        PLANEJAR INVASÃO MILITAR: {cidade['nome'].upper()}")
    print("=" * 60)
    print(f"Forças Disponíveis: {estado.soldados} Soldados | {estado.helicopteros} Helicópteros | {estado.tanques} Tanques")
    if cidade["espionada"]:
        print(f"Defesas Detectadas: {cidade['soldados']} Soldados, {cidade['fuzis']} Fuzis, {cidade['rpgs']} RPGs, {cidade['tanques']} Tanques, {cidade['helicopteros']} Helicópteros")
    else:
        print("Defesas inimigas ocultas! (Dica: use um Drone antes de atacar)")
    print("-" * 60)

    try:
        s_envio = int(input(f"Quantos soldados enviar (0 a {estado.soldados}): ").strip() or "0")
        h_envio = int(input(f"Quantos helicópteros enviar (0 a {estado.helicopteros}): ").strip() or "0")
        t_envio = int(input(f"Quantos tanques enviar (0 a {estado.tanques}): ").strip() or "0")
    except ValueError:
        falar("Entrada inválida.")
        return

    s_envio = max(0, min(estado.soldados, s_envio))
    h_envio = max(0, min(estado.helicopteros, h_envio))
    t_envio = max(0, min(estado.tanques, t_envio))

    if s_envio <= 0 and h_envio <= 0 and t_envio <= 0:
        falar("Você precisa enviar pelo menos uma unidade militar!")
        input("\nPressione Enter para continuar...")
        return

    print("\nEscolha a Tática de Combate:")
    print("1 - Assalto Terrestre Pesado (Foco em tanques e infantaria)")
    print("2 - Bombardeio Aéreo com Helicópteros")
    print("3 - Cerco Tático & Emboscada Furtiva (Minimiza baixas)")
    tat = input("Opção (1-3): ").strip()

    tocar_som("helicoptero.wav")
    time.sleep(0.5)
    tocar_som("tiro.wav")
    time.sleep(0.4)
    tocar_som("explosao.wav")

    # Cálculo tático
    fuzis_usados = min(s_envio, estado.fuzis)
    coletes_usados = min(s_envio, estado.coletes)
    poder_ataque = (s_envio * 10) + (fuzis_usados * 15) + (h_envio * 60) + (t_envio * 90)

    if tat == "1":
        poder_ataque += t_envio * 30
    elif tat == "2":
        poder_ataque += h_envio * 35
    elif tat == "3":
        poder_ataque += fuzis_usados * 10

    if cidade["espionada"]:
        poder_ataque = int(poder_ataque * 1.2)

    poder_defesa = (cidade["soldados"] * 10) + (cidade["fuzis"] * 15) + (cidade["tanques"] * 90) + (cidade["helicopteros"] * 60)
    if tat == "1" and cidade["rpgs"] > 0:
        poder_defesa += cidade["rpgs"] * 25

    ataque_final = int(poder_ataque * (random.randint(85, 120) / 100))
    defesa_final = int(poder_defesa * (random.randint(85, 115) / 100))

    baixas_soldados = max(0, (defesa_final // 25) - (coletes_usados // 3))
    if tat == "3":
        baixas_soldados = int(baixas_soldados * 0.6)
    baixas_soldados = min(s_envio, baixas_soldados)

    baixas_h = 1 if (h_envio > 0 and cidade["rpgs"] > 0 and random.randint(0, 100) < 30) else 0
    baixas_t = 1 if (t_envio > 0 and (cidade["rpgs"] > 0 or cidade["tanques"] > 0) and random.randint(0, 100) < 25) else 0

    estado.soldados -= baixas_soldados
    estado.helicopteros -= baixas_h
    estado.tanques -= baixas_t

    baixas_inimigo = min(cidade["soldados"], ataque_final // 18)
    cidade["soldados"] -= baixas_inimigo

    if cidade["tanques"] > 0 and (t_envio > 0 or estado.rpgs > 0) and random.choice([True, False]):
        cidade["tanques"] -= 1
    if cidade["helicopteros"] > 0 and (h_envio > 0 or estado.rpgs > 0) and random.choice([True, False]):
        cidade["helicopteros"] -= 1

    conquistou = ataque_final > defesa_final and cidade["soldados"] <= 2
    if conquistou:
        cidade["dominada"] = True
        cidade["soldados"] = 0
        cidade["tanques"] = 0
        cidade["helicopteros"] = 0
        saque = random.randint(3000, 7000)
        estado.dinheiro += saque
        tocar_som("vitoria.wav")
        falar(f"VITÓRIA HISTÓRICA! {cidade['nome']} foi CONQUISTADA! Você saqueou os cofres da cidade e faturou R$ {saque}! Baixas sofridas: {baixas_soldados} soldados.")
    else:
        tocar_som("derrota.wav")
        falar(f"O inimigo resistiu bravamente em {cidade['nome']}! Inimigo perdeu {baixas_inimigo} soldados. Você sofreu {baixas_soldados} baixas. Reorganize suas tropas!")

    input("\nPressione Enter para continuar...")


def menu_mapa(estado):
    while True:
        limpar()
        print("=" * 60)
        print("         MAPA TÁTICO DAS CIDADES")
        print("=" * 60)
        for c in estado.cidades:
            status = "DOMINADA (Sua Facção)" if c["dominada"] else "Sob Controle do Cartel Rival"
            print(f"[{c['id']}] {c['nome']} ({c['apelido']})")
            print(f"    Status: {status} | Renda: R$ {c['renda']}/turno")
            if c["espionada"]:
                print(f"    Defesas: {c['soldados']} Soldados, {c['fuzis']} Fuzis, {c['rpgs']} RPGs, {c['tanques']} Tanques, {c['helicopteros']} Helicópteros")
            print("-" * 60)
        print("E - Espionar Cidade com Drone")
        print("A - Atacar e Invadir Cidade")
        print("0 - Voltar ao Quartel-General")
        print("=" * 60)

        op = input("\nEscolha: ").strip().upper()
        if op == "0":
            break
        elif op == "E":
            id_cid = input("Número da cidade para espionar (1-4): ").strip()
            cid = next((c for c in estado.cidades if str(c["id"]) == id_cid), None)
            if not cid:
                falar("Cidade inválida.")
            elif estado.drones <= 0:
                tocar_som("erro.wav")
                falar("Você não tem Drones de Reconhecimento! Compre um no Mercado Negro.")
            else:
                estado.drones -= 1
                cid["espionada"] = True
                tocar_som("confirmar.wav")
                falar(f"Espionagem concluída em {cid['nome']}! Defesas reveladas: {cid['soldados']} Soldados, {cid['fuzis']} Fuzis, {cid['rpgs']} RPGs, {cid['tanques']} Tanques e {cid['helicopteros']} Helicópteros.")
            input("\nPressione Enter para continuar...")
        elif op == "A":
            id_cid = input("Número da cidade para invadir (1-4): ").strip()
            cid = next((c for c in estado.cidades if str(c["id"]) == id_cid), None)
            if not cid:
                falar("Cidade inválida.")
                input("\nPressione Enter para continuar...")
            elif cid["dominada"]:
                falar("Essa cidade já pertence à sua facção!")
                input("\nPressione Enter para continuar...")
            else:
                realizar_ataque_militar(estado, cid)


def avancar_turno(estado):
    estado.turno += 1
    renda_total = sum(c["renda"] for c in estado.cidades if c["dominada"])
    estado.dinheiro += renda_total
    if estado.turnos_paz > 0:
        estado.turnos_paz -= 1

    msg = f"Turno {estado.turno} iniciado! Renda arrecadada das suas cidades dominadas: R$ {renda_total}."
    tocar_som("moeda.wav")

    # Batida policial se tiver muitas estrelas
    if estado.estrelas_policia >= 3 and estado.turnos_paz <= 0:
        if random.randint(0, 100) < (estado.estrelas_policia * 15):
            perda = min(estado.dinheiro, random.randint(1000, 3000))
            estado.dinheiro -= perda
            estado.estrelas_policia = max(1, estado.estrelas_policia - 2)
            tocar_som("tiro.wav")
            msg += f"\n🚨 OPERAÇÃO DA POLÍCIA FEDERAL! Seus depósitos foram revistados e você perdeu R$ {perda} em apreensões!"

    # Tentativa de contra-ataque rival
    cidades_dominadas = [c for c in estado.cidades if c["dominada"]]
    if estado.turnos_paz <= 0 and cidades_dominadas and random.randint(0, 100) < 25:
        cidade_alvo = random.choice(cidades_dominadas)
        if estado.soldados > 2:
            estado.soldados -= 1
            msg += f"\n⚠️ O Cartel Rival tentou retomar {cidade_alvo['nome']}, mas seus soldados repeliram a investida com 1 baixa!"
        else:
            cidade_alvo["dominada"] = False
            cidade_alvo["soldados"] = 10
            cidade_alvo["fuzis"] = 5
            msg += f"\n❌ O Cartel Rival recuperou o controle de {cidade_alvo['nome']} por falta de guarnição de tropas!"

    falar(msg)
    input("\nPressione Enter para continuar...")


def main():
    estado = EstadoJogo()
    tocar_som("campeao.wav")
    falar("Bem-vindo a Guerra Estratégica: O Rei do Crime! Você começa no comando de 10 soldados, 1 helicóptero, 1 tanque, armas e R$ 4.000. Conquiste todas as cidades para se tornar o Rei do Crime!")

    while True:
        # Checar vitória
        if all(c["dominada"] for c in estado.cidades):
            limpar()
            tocar_som("campeao.wav")
            falar(f"PARABÉNS! Você conquistou todas as 4 cidades e destruiu o Cartel Rival! Você é oficialmente o SUPREMO REI DO CRIME! Vitória conquistada em {estado.turno} turnos com fortuna de R$ {estado.dinheiro}!")
            break

        # Checar derrota
        if estado.soldados <= 0 and estado.dinheiro < 800 and not any(c["dominada"] for c in estado.cidades):
            limpar()
            tocar_som("derrota.wav")
            falar("DERROTA! Suas tropas foram exterminadas e seus fundos acabaram. As facções rivais dominaram todo o território.")
            break

        limpar()
        print("=" * 60)
        print("         GUERRA ESTRATÉGICA: O REI DO CRIME")
        print("=" * 60)
        print(f"Turno: {estado.turno} | Saldo: R$ {estado.dinheiro} | Soldados: {estado.soldados}")
        print(f"Veículos: {estado.helicopteros} Helicópteros | {estado.tanques} Tanques")
        print(f"Armas: {estado.pistolas} Pistolas, {estado.fuzis} Fuzis, {estado.rpgs} RPGs, {estado.coletes} Coletes, {estado.drones} Drones")
        procurado = "⭐" * estado.estrelas_policia if estado.estrelas_policia > 0 else "Nenhuma"
        print(f"Procurado da Polícia: {procurado}")
        cidades_dom = sum(1 for c in estado.cidades if c["dominada"])
        print(f"Cidades Conquistadas: {cidades_dom} de {len(estado.cidades)}")
        print("-" * 60)
        print("1 - Trabalhar & Operações (Vigia, Contrabando, Extorsão, Assalto)")
        print("2 - Mercado Negro & Armamento (Soldados, Fuzis, RPGs, Helicópteros, Tanques)")
        print("3 - Mapa Tático das Cidades (Espionar defesas e Invadir)")
        print("4 - Sala de Diplomacia (Subornar polícia e Pacto de paz)")
        print("5 - Finalizar Turno & Arrecadar Renda")
        print("0 - Sair do Jogo")
        print("=" * 60)

        op = input("\nEscolha sua ação estratégica (1-5 ou 0): ").strip()
        if op == "0":
            falar("Saindo do jogo Guerra Estratégica.")
            break
        elif op == "1":
            menu_trabalhos(estado)
        elif op == "2":
            menu_mercado(estado)
        elif op == "3":
            menu_mapa(estado)
        elif op == "4":
            menu_diplomacia(estado)
        elif op == "5":
            avancar_turno(estado)


if __name__ == "__main__":
    main()
