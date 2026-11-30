# Corre os dois testes de desempenho (baseline e carga) sem interface gráfica,
# gera os relatórios HTML do JMeter e calcula as 5 métricas obrigatórias.
#
# Uso (dentro da pasta performance):
#   .\executar_jmeter.ps1 -ContextoId 1
#   .\executar_jmeter.ps1 -ContextoId 1 -Nome "depois_R2"     (para repetir depois de uma melhoria)
#   .\executar_jmeter.ps1 -ContextoId 1 -JMeter "C:\apache-jmeter-5.6.3\bin\jmeter.bat"
param(
    [Parameter(Mandatory = $true)][int]$ContextoId,
    [string]$JMeter = "jmeter",
    [string]$Nome = "antes"
)

$pasta = "resultados\$Nome"
Remove-Item -Recurse -Force $pasta -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $pasta | Out-Null

# BASELINE: 1 utilizador virtual, 50 iterações (carga muito baixa)
& $JMeter -n -t StudyMatch_Geracao.jmx "-Jthreads=1" "-Jrampup=1" "-Jloops=50" "-JcontextoId=$ContextoId" `
    -l "$pasta\baseline.jtl" -e -o "$pasta\relatorio_baseline"

# CARGA: 20 utilizadores virtuais em simultâneo, ramp-up de 10 s, 25 iterações cada
& $JMeter -n -t StudyMatch_Geracao.jmx "-Jthreads=20" "-Jrampup=10" "-Jloops=25" "-JcontextoId=$ContextoId" `
    -l "$pasta\carga.jtl" -e -o "$pasta\relatorio_carga"

# Python e consola em UTF-8, e o metricas.txt gravado em UTF-8 (o Tee-Object do PowerShell 5.1 grava em UTF-16)
$env:PYTHONIOENCODING = "utf-8"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$metricas = python calcular_metricas.py "$pasta\baseline.jtl" "$pasta\carga.jtl"
$metricas | Out-File -Encoding utf8 "$pasta\metricas.txt"
$metricas
