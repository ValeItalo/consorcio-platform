# Spec F1: Cadastro de grupos e cotas

> Origem: [PRD](../prd.md), feature F1
> Decisões relacionadas: D8, D9, D10, D11 em [decisoes.md](../decisoes.md)

## 1. Objetivo e escopo

Permitir que a administradora cadastre grupos de consórcio e suas cotas com
consorciados fictícios, e mantenha a situação de pagamento das cotas e o fundo
do grupo. Fora do escopo: edição de grupo/cota, exclusão, autenticação.

## 2. Modelo

**Grupo**

| Campo | Tipo | Regra |
|---|---|---|
| id | UUID | gerado pelo sistema |
| nome | texto | obrigatório, 1 a 100 caracteres |
| tamanho | inteiro | obrigatório, 2 a 9999. Imutável. |
| valorCredito | decimal (2 casas) | obrigatório, > 0. Imutável. |
| fundoDisponivel | decimal (2 casas) | obrigatório na criação, ≥ 0 |
| modalidadesPermitidas | conjunto de enum | obrigatório, não vazio. Valores: `SORTEIO`, `LANCE_LIVRE`, `LANCE_FIXO` |
| estrategiaAproximacao | enum | opcional. Valores: `ALTERNADA_CIMA_PRIMEIRO` (padrão), `SUPERIOR_DEPOIS_INFERIOR` |
| criadoEm | instante | gerado pelo sistema |

**Cota**

| Campo | Tipo | Regra |
|---|---|---|
| numero | inteiro | 1 a `tamanho` do grupo; único dentro do grupo |
| consorciado.nome | texto | obrigatório, 1 a 120 caracteres |
| consorciado.email | texto | opcional, formato de e-mail válido |
| situacao | enum | `ADIMPLENTE` (padrão na criação) ou `INADIMPLENTE` |
| contemplada | booleano | `false` na criação; só a apuração altera |
| contempladaNaAssembleia | inteiro ou nulo | preenchido pela apuração |
| creditoLiberado | booleano | **sempre `false` na Fase 1** (contemplação não equivale a crédito liberado) |

## 3. Regras

- **R1.1** `tamanho` e `valorCredito` não mudam depois da criação.
- **R1.2** O número da cota deve estar entre 1 e o `tamanho` do grupo.
- **R1.3** Não pode haver duas cotas com o mesmo número no mesmo grupo.
- **R1.4** A cota nasce `ADIMPLENTE`, não contemplada e com `creditoLiberado = false`.
- **R1.5** A administradora pode alternar a situação da cota entre `ADIMPLENTE`
  e `INADIMPLENTE`. Cota contemplada pode mudar de situação, mas isso não
  desfaz a contemplação.
- **R1.6** A administradora pode ajustar o `fundoDisponivel` do grupo para um
  valor ≥ 0 (D9).
- **R1.7** Valores monetários com mais de 2 casas decimais são rejeitados.
- **R1.8** Dados do consorciado são fictícios (D11); a API não valida CPF.

## 4. Contrato da API

Base: `/api`. Corpo e resposta em JSON. Erros em `ProblemDetail` com a
propriedade extra `code`.

| Método e caminho | Descrição | Sucesso |
|---|---|---|
| `POST /grupos` | Cria grupo | 201 + `Location` + grupo |
| `GET /grupos/{id}` | Detalha grupo | 200 |
| `GET /grupos` | Lista grupos | 200 |
| `PATCH /grupos/{id}/fundo` | Corpo `{"fundoDisponivel": 10000.00}` | 200 + grupo |
| `POST /grupos/{id}/cotas` | Cria cota | 201 + cota |
| `GET /grupos/{id}/cotas` | Lista cotas do grupo, ordenadas por número | 200 |
| `PATCH /grupos/{id}/cotas/{numero}/situacao` | Corpo `{"situacao": "INADIMPLENTE"}` | 200 + cota |

Exemplo de criação de grupo:

```json
{
  "nome": "Grupo Fictício 001",
  "tamanho": 500,
  "valorCredito": 5000.00,
  "fundoDisponivel": 10000.00,
  "modalidadesPermitidas": ["SORTEIO"],
  "estrategiaAproximacao": "ALTERNADA_CIMA_PRIMEIRO"
}
```

Exemplo de criação de cota:

```json
{ "numero": 300, "consorciado": { "nome": "Maria Fictícia", "email": "maria@exemplo.test" } }
```

Códigos de erro (`code`):

| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDACAO` | Campo ausente, formato inválido, valor fora dos limites de formato |
| 404 | `GRUPO_NAO_ENCONTRADO` | Grupo inexistente |
| 404 | `COTA_NAO_ENCONTRADA` | Cota inexistente no grupo |
| 409 | `COTA_DUPLICADA` | Número de cota já existe no grupo |
| 422 | `NUMERO_COTA_FORA_DA_FAIXA` | Número > `tamanho` do grupo |

## 5. Exemplos (viram testes de integração, nomeados pelo ID)

| ID | Dado / Quando | Então |
|---|---|---|
| F1-E1 | POST grupo válido (500 cotas, crédito 5000.00, fundo 10000.00, SORTEIO) | 201; `estrategiaAproximacao` = `ALTERNADA_CIMA_PRIMEIRO` (padrão); `Location` aponta para o grupo |
| F1-E2 | POST grupo com `tamanho` = 1 | 400 `VALIDACAO` |
| F1-E3 | POST grupo com `valorCredito` = 0 | 400 `VALIDACAO` |
| F1-E4 | POST grupo com `modalidadesPermitidas` vazio | 400 `VALIDACAO` |
| F1-E5 | POST grupo com `valorCredito` = 5000.123 | 400 `VALIDACAO` |
| F1-E6 | Grupo de 500; POST cota 300 com consorciado | 201; `situacao` = `ADIMPLENTE`, `contemplada` = false, `creditoLiberado` = false |
| F1-E7 | Grupo de 500; POST cota 501 | 422 `NUMERO_COTA_FORA_DA_FAIXA` |
| F1-E8 | Grupo de 500; POST cota 0 | 400 `VALIDACAO` |
| F1-E9 | Cota 300 já existe; POST cota 300 de novo | 409 `COTA_DUPLICADA` |
| F1-E10 | PATCH situação da cota 300 para `INADIMPLENTE` | 200; situação atualizada; `contemplada` inalterada |
| F1-E11 | PATCH fundo para 7500.50 | 200; `fundoDisponivel` = 7500.50 |
| F1-E12 | POST cota em grupo inexistente | 404 `GRUPO_NAO_ENCONTRADO` |

## 6. Casos de borda

- PATCH fundo com valor negativo: 400 `VALIDACAO`.
- PATCH situação em cota inexistente: 404 `COTA_NAO_ENCONTRADA`.
- Grupo com `tamanho` = 9999 e cota 9999: aceita.
- `email` com formato inválido: 400 `VALIDACAO`.
