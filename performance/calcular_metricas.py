"""Calcula as 5 métricas obrigatórias (média, mediana, p95, throughput e taxa de erro)
a partir dos ficheiros .jtl (CSV) do JMeter, separadas por pedido e no total.
Serve para confirmar os valores do dashboard HTML e para os pôr numa tabela.

Uso:  python calcular_metricas.py resultados/baseline.jtl resultados/carga.jtl
"""
import csv
import math
import sys


def percentil(valores_ordenados, percentagem):
    # método "nearest rank" (o mesmo princípio do JMeter)
    posicao = math.ceil(percentagem / 100.0 * len(valores_ordenados))
    return valores_ordenados[max(0, posicao - 1)]


def mediana(valores_ordenados):
    n = len(valores_ordenados)
    meio = n // 2
    if n % 2 == 1:
        return valores_ordenados[meio]
    return (valores_ordenados[meio - 1] + valores_ordenados[meio]) / 2.0


def metricas(amostras):
    tempos = sorted(a["elapsed"] for a in amostras)
    inicio = min(a["inicio"] for a in amostras)
    fim = max(a["inicio"] + a["elapsed"] for a in amostras)
    segundos = max((fim - inicio) / 1000.0, 0.001)
    erros = sum(1 for a in amostras if not a["sucesso"])
    return {
        "amostras": len(tempos),
        "media": sum(tempos) / len(tempos),
        "mediana": mediana(tempos),
        "p95": percentil(tempos, 95),
        "throughput": len(tempos) / segundos,
        "erro": 100.0 * erros / len(tempos),
    }


def ler(caminho):
    por_pedido = {}
    with open(caminho, newline="", encoding="utf-8") as ficheiro:
        for linha in csv.DictReader(ficheiro):
            amostra = {
                "elapsed": int(linha["elapsed"]),
                "inicio": int(linha["timeStamp"]),
                "sucesso": linha["success"].strip().lower() == "true",
            }
            por_pedido.setdefault(linha["label"], []).append(amostra)
    if not por_pedido:
        raise SystemExit("Ficheiro sem amostras: " + caminho)
    return por_pedido


def imprimir(caminho):
    por_pedido = ler(caminho)
    todas = [a for lista in por_pedido.values() for a in lista]
    print("== " + caminho)
    print("  %-26s %8s %10s %12s %9s %16s %9s" % ("Pedido", "Amostras", "Média(ms)", "Mediana(ms)", "p95(ms)", "Throughput(/s)", "Erro(%)"))
    for nome in sorted(por_pedido) + ["TOTAL"]:
        r = metricas(todas if nome == "TOTAL" else por_pedido[nome])
        print("  %-26s %8d %10.1f %12.1f %9d %16.2f %9.2f" % (
            nome, r["amostras"], r["media"], r["mediana"], r["p95"], r["throughput"], r["erro"]))
    print()


if __name__ == "__main__":
    if len(sys.argv) < 2:
        raise SystemExit(__doc__)
    for argumento in sys.argv[1:]:
        imprimir(argumento)
