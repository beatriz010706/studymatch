#!/bin/sh
# Versão macOS/Linux do executar_jmeter.ps1.  Uso: sh executar_jmeter.sh <idContexto> [nome]
CONTEXTO_ID=${1:?Indique o id do contexto}
NOME=${2:-antes}
PASTA=resultados/$NOME
rm -rf "$PASTA" && mkdir -p "$PASTA"

jmeter -n -t StudyMatch_Geracao.jmx -Jthreads=1 -Jrampup=1 -Jloops=50 -JcontextoId=$CONTEXTO_ID \
  -l "$PASTA/baseline.jtl" -e -o "$PASTA/relatorio_baseline"

jmeter -n -t StudyMatch_Geracao.jmx -Jthreads=20 -Jrampup=10 -Jloops=25 -JcontextoId=$CONTEXTO_ID \
  -l "$PASTA/carga.jtl" -e -o "$PASTA/relatorio_carga"

python3 calcular_metricas.py "$PASTA/baseline.jtl" "$PASTA/carga.jtl" | tee "$PASTA/metricas.txt"
