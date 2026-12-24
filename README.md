# Consórcio Platform

Plataforma que permite a administradoras gerenciar grupos de consórcio com
apuração de assembleia transparente e auditável.
O consorciado acompanha parcelas, lances e contemplação da sua cota.

## Status

MVP da **Fase 1** concluído e publicado (cadastro de grupos e cotas; apuração
por sorteio com auditoria imutável e verificação de reprodutibilidade +
interface web Angular 19), construído com Spec-Driven Development (SDD) e TDD.

- **Demo online (Netlify):** https://consorcio-platform-lab.netlify.app
- **API REST (Render):** https://consorcio-platform.onrender.com/api/grupos

## Documentação

- [PRD](docs/prd.md)
- [Glossário](docs/glossario.md)
- [Decisões](docs/decisoes.md)
- [Aprovações](docs/aprovacoes.md)
- [Specs](docs/specs/)
- [Checagem de consistência](docs/checagem-consistencia.md)
- [Rastreabilidade (Regra → Exemplo → Teste)](docs/rastreabilidade.md)
- [Relatório de execução](docs/RELATORIO.md)

## Metodologia

PRD → Spec → Testes (TDD) → Implementação, com rastreabilidade completa entre
regras de negócio, exemplos especificados, testes automatizados e código.

## Como rodar

### Pré-requisitos

- **Java 21** (ou superior compatível)
- **Node.js 20+** (para o front-end Angular 19)
- Não é necessário ter o Maven instalado (o projeto inclui o Maven Wrapper `./mvnw` / `mvnw.cmd`).

### Executar testes e verificação completa do backend (com relatório JaCoCo)

Linux / macOS:
```bash
./mvnw -B verify
```

Windows (PowerShell):
```powershell
.\mvnw.cmd -B verify
```

O relatório de cobertura JaCoCo é gerado em `target/site/jacoco/index.html`.

### Subir o backend (API REST)

```bash
./mvnw spring-boot:run
```

Ou a partir do JAR empacotado:

```bash
java -jar target/consorcio-platform-0.1.0-SNAPSHOT.jar
```

A API sobe em `http://localhost:8080/api` com banco H2 em memória e migrações Flyway aplicadas automaticamente.

### Subir o front-end (Angular 19)

Em um segundo terminal (com o backend rodando em `http://localhost:8080`):

```bash
cd frontend
npm install
npm start
```

O front-end abre em `http://localhost:4200` com proxy configurado (`proxy.conf.json`) para `/api` → `http://localhost:8080`.

Para rodar build e testes do front-end:

```bash
cd frontend
npm run build
npm run test:ci
```

### Exemplos de uso (`curl`)

> Em Windows PowerShell, use `curl.exe` passando o JSON via stdin (`--data-binary "@-"`) para evitar quebra de aspas pelo shell.

#### 1. Criar grupo

```bash
curl -s -X POST http://localhost:8080/api/grupos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Grupo Ficticio 001",
    "tamanho": 500,
    "valorCredito": 5000.00,
    "fundoDisponivel": 10000.00,
    "modalidadesPermitidas": ["SORTEIO"],
    "estrategiaAproximacao": "ALTERNADA_CIMA_PRIMEIRO"
  }'
```

#### 2. Cadastrar cota no grupo

Substitua `<GRUPO_ID>` pelo `id` retornado no passo 1:

```bash
curl -s -X POST http://localhost:8080/api/grupos/<GRUPO_ID>/cotas \
  -H "Content-Type: application/json" \
  -d '{
    "numero": 300,
    "consorciado": {
      "nome": "Maria Silva",
      "email": "maria@exemplo.com"
    }
  }'
```

#### 3. Apurar assembleia por sorteio

```bash
curl -s -X POST http://localhost:8080/api/grupos/<GRUPO_ID>/assembleias \
  -H "Content-Type: application/json" \
  -d '{
    "numero": 1,
    "dataAssembleia": "2027-01-10",
    "premiosLoteriaFederal": ["54213", "87610", "02950", "11112", "99999"]
  }'
```

## Limitações conhecidas

- **Decisões D1 a D4:** modeladas conforme [docs/decisoes.md](docs/decisoes.md) (o módulo em D3 só distribui uniformemente quando `10^d` é múltiplo do `tamanho` do grupo, como 500 ou 1000 cotas).
- **Banco em memória (H2):** os dados são reiniciados ao parar a aplicação.
- **Entrada manual da Loteria Federal (D5):** garante apuração determinística e reproduzível sem dependência externa.
- **Escopo da Fase 1:** sem autenticação (D10); lances (F3, F4, F7), parcelas/slip/extrato (F5, F6) e assistente de IA (F8) ficam para as próximas fases.
