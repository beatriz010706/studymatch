#!/bin/sh
# Corre a coleção Postman no terminal (macOS/Linux). Precisa de Node.js e do backend a correr.
# Uso (na raiz do repositório):  sh postman/executar_newman.sh
mkdir -p postman/resultados
npx --yes newman run postman/StudyMatch.postman_collection.json \
  -e postman/ambiente_local.postman_environment.json \
  --reporters cli,junit \
  --reporter-junit-export postman/resultados/newman.xml
