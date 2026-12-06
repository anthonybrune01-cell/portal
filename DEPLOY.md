# Deploy na Azure

O deploy é automático: **todo push na branch `master` publica em produção**.

## Como funciona

1. GitHub Actions roda `.github/workflows/deploy-azure.yml`.
2. Faz login no Azure por **OIDC** (sem senha e sem secret no repositório).
3. Builda a imagem Docker e envia para o ACR `portalpescariaacr` com duas tags:
   - `latest`
   - os 12 primeiros caracteres do commit (ex.: `a1b2c3d4e5f6`)
4. Atualiza o Container App `portal-pescaria` para a imagem do commit.
5. Espera a aplicação responder HTTP 200; se não responder, o job falha e mostra os logs.

Acompanhe em **Actions → Deploy Azure** no GitHub.

## Onde está cada coisa

| Recurso | Nome |
|---|---|
| Resource group | `rg-portal-pescaria` (brazilsouth) |
| Registry | `portalpescariaacr.azurecr.io` |
| Imagem | `portal-pescaria` |
| Container App | `portal-pescaria` |
| URL | https://portal-pescaria.livelymushroom-1cac3eb3.brazilsouth.azurecontainerapps.io |

## Deploy manual ( emergência )

```bash
az acr login --name portalpescariaacr

docker build -t portalpescariaacr.azurecr.io/portal-pescaria:manual .
docker push portalpescariaacr.azurecr.io/portal-pescaria:manual

az containerapp update \
  -n portal-pescaria \
  -g rg-portal-pescaria \
  --image portalpescariaacr.azurecr.io/portal-pescaria:manual
```

## Rollback

Cada deploy fica marcado com o SHA do commit. Para voltar:

```bash
az containerapp update \
  -n portal-pescaria \
  -g rg-portal-pescaria \
  --image portalpescariaacr.azurecr.io/portal-pescaria:<sha-antigo>
```

## Variáveis de ambiente do app

Configuradas no Container App (não ficam no código):

- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD` (secret `pgpass`)
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver`
- `SPRING_JPA_HIBERNATE_DDL_AUTO=update`
- `SPRING_SQL_INIT_MODE=always`
- `SPRING_H2_CONSOLE_ENABLED=false`
- `PORT=8080`

## Identidade do GitHub (OIDC)

O app `portal-pescaria-github` no Entra ID confia apenas no branch `master`
deste repositório. Os IDs no workflow são públicos; sem essa confiança de
federação ninguém consegue usá-los.
