# Substitutiva — Arquitetura de Objetos

Java 25 · Spring Boot 4.1.2 · PostgreSQL · React/Vite · Auth0.

## API de exemplo

`Item` possui `id`, `nome` obrigatório (até 200 caracteres) e `descricao` opcional (até 2000). Estrutura: model `Item`, `ItemRepository`, `ItemService` e `ItemController`.

| Método | Rota | Acesso | Resultado |
| --- | --- | --- | --- |
| GET | /itens | Autenticado | 200 |
| GET | /itens/{id} | Autenticado | 200 ou 404 |
| POST | /itens | ADMIN | 201 ou 400 |
| PUT | /itens/{id} | ADMIN | 200, 400 ou 404 |
| DELETE | /itens/{id} | ADMIN | 204 ou 404 |
| GET | /actuator/health | Público | 200 se API e banco estão saudáveis |

Sem token válido: 401. Sem ADMIN para alterações: 403. Esta API é um exemplo, não representa os requisitos definitivos do enunciado.

## Executar localmente

Abra o Docker Desktop. Na raiz, em PowerShell:

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-25.0.2"
$env:DB_PASSWORD = 'sub-local'
docker compose up -d --wait
.\mvnw.cmd -B verify
.\mvnw.cmd spring-boot:run
```

Backend: `http://localhost:8085`. Banco local exclusivo: `localhost:5435`, banco `substitutivadb`. A senha acima é somente para desenvolvimento local.

Em outro terminal:

```sh
cd frontend
npm ci
npm run dev
```

Frontend: `http://localhost:5173`. O proxy local em `frontend/vite.config.js` aponta por padrão para a API publicada; troque para `http://localhost:8085` para testar o backend local. O proxy publicado é definido separadamente em `frontend/vercel.json`.

## Testes

`mvnw.cmd -B verify` executa testes unitários do service e testes HTTP/JPA com PostgreSQL e JWTs assinados por chaves temporárias. Cobertura de referência: CRUD, persistência, validações, 404, 401/403, issuer, audience, expiração e assinatura. Ajuste os testes às regras do enunciado.

`npm --prefix frontend run build` verifica a compilação da tela.

## Configuração e deploy

As propriedades de banco e Auth0 estão em `src/main/resources/application.properties` e usam variáveis de ambiente. Permissões por rota: `security/WebSecurityConfig.java`. Rotas não cadastradas ficam bloqueadas.

O push em `main` compila, testa, publica a imagem `marcusmaia2909/substitutiva-arqobj` e atualiza somente o container da substitutiva na AWS. O banco próprio usa `postgres-substitutiva-arqobj`, rede `substitutiva-arqobj-rede` e volume `substitutiva-arqobj-postgres-data`.

A porta pública 8080 é reaproveitada, enquanto a aplicação usa 8085 internamente. A API anterior da PF fica parada para liberar essa porta, mantendo seu container e banco. Não execute simultaneamente os dois pipelines nessa porta.

Não versionar credenciais, arquivos PEM ou `.env.local`.

Frontend publicado: https://pf-projsoft-front.vercel.app. A Vercel acompanha a branch main deste repositório, com raiz em frontend.

