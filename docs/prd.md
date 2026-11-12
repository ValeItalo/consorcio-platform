# PRD: Consórcio Platform

## 1. Visão

Plataforma que permite a administradoras gerenciar grupos de
consórcio com apuração de assembleia transparente e auditável.
O consorciado acompanha parcelas, lances e contemplação da sua cota.

## 2. Público

- Administradora de consórcio
- Consorciado

## 3. Problema

Apuração manual de assembleia gera erro, disputa e falta de
auditoria.

## 4. Features (histórias de usuário)

### Fase 1 (PoC)

- F1. Como administradora, quero cadastrar grupos (tamanho,
  crédito, regras) e suas cotas com consorciados.
- F2. Como administradora, quero apurar a contemplação por sorteio
  com base no resultado da Loteria Federal, respeitando o fundo
  disponível do grupo.

### Fase 2

- F3. Como consorciado, quero ofertar um lance livre na assembleia.
- F4. Como administradora, quero apurar a contemplação por lance.

### Fase 3

- F5. Como consorciado, quero ver minhas parcelas e emitir o slip.
- F6. Como consorciado, quero consultar o extrato da minha cota.
- F7. Lance fixo.

## 5. Regras de negócio (princípios)

- Regras variam por grupo e são parametrizáveis (modalidades
  permitidas, ordem de processamento, desempate, aproximação do
  sorteio).
- Cota contemplada ou inadimplente não participa.
- Total contemplado limitado ao fundo disponível.
- Contemplação não equivale a crédito liberado.

## 6. Métricas de sucesso

- Apuração correta e reproduzível
- Nenhuma cota contemplada duas vezes

## 7. Fora do escopo

Seguros, financiamento, taxas e fundo de reserva reais. Dados
reais: a PoC usa grupo e consorciados fictícios.
