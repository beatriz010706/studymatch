# Corre a coleção Postman no terminal (PowerShell). Precisa de Node.js e do backend a correr.
# Uso (na raiz do repositório):  .\postman\executar_newman.ps1
New-Item -ItemType Directory -Force -Path "postman\resultados" | Out-Null
npx --yes newman run "postman\StudyMatch.postman_collection.json" `
  -e "postman\ambiente_local.postman_environment.json" `
  --reporters cli,junit `
  --reporter-junit-export "postman\resultados\newman.xml"
