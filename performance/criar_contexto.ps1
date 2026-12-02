# Cria o contexto usado nos testes de desempenho e mostra o seu id.
# Pré-condição: backend a correr com o perfil demo (23 estudantes).
# Uso (dentro da pasta performance):  .\criar_contexto.ps1
param(
    [int]$Quantos = 23,
    [string]$Base = "http://localhost:8080"
)

# No Windows PowerShell 5.1, o Invoke-RestMethod devolve a lista JSON como um único objeto;
# guardar primeiro numa variável e depois enumerar garante a contagem correta.
$resposta = Invoke-RestMethod -Uri "$Base/api/estudantes"
$estudantes = @($resposta | ForEach-Object { $_ })
if ($estudantes.Count -lt $Quantos) {
    throw "Só existem $($estudantes.Count) estudantes. Arranque o backend com o perfil demo."
}

$ids = @($estudantes | Select-Object -First $Quantos | ForEach-Object { $_.id })
$corpo = @{ nome = "JMeter - $Quantos estudantes"; estudanteIds = $ids } | ConvertTo-Json
$contexto = Invoke-RestMethod -Method Post -Uri "$Base/api/contextos-grupos" `
    -ContentType "application/json; charset=utf-8" -Body $corpo

Write-Host "Contexto criado: id = $($contexto.id), com $($ids.Count) estudantes."
Write-Host "Agora corra:  .\executar_jmeter.ps1 -ContextoId $($contexto.id)"
