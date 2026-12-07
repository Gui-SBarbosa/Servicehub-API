# ADR-0002: Erros no formato RFC 9457 (ProblemDetail) com tipos próprios

## Status
Aceita

## Contexto
A API precisa de um formato de erro único e previsível para toda falha (validação, recurso não
encontrado, conflito de regra de negócio, autenticação e autorização), de forma que qualquer
cliente consiga tratar erros sem conhecer casos especiais por endpoint.

## Decisão
Toda resposta de erro usa `ProblemDetail` (RFC 9457), com `Content-Type:
application/problem+json`, contendo `type`, `title`, `status`, `detail`, `instance` e
`timestamp`. Cada categoria de erro tem um `type` próprio no formato
`urn:servicehub:problem:<categoria>` (ex.: `validation-error`, `not-found`, `business-rule`,
`forbidden`, `internal-error`), centralizados em `ProblemTypes` e montados por `ProblemSupport`.
Um `@RestControllerAdvice` (`GlobalExceptionHandler`) converte cada tipo de exceção de domínio
no `ProblemDetail` correspondente.

## Alternativas consideradas
- **Mensagem de erro ad-hoc por endpoint** (`{"error": "..."}`, variando o formato): rejeitada
  por obrigar o cliente a tratar cada endpoint de forma diferente.
- **RFC 9457 com `type` genérico** (um único tipo para qualquer erro 4xx/5xx): rejeitada por não
  permitir que o cliente diferencie programaticamente as causas sem depender só do `status`.
- **RFC 9457 com `type` próprio por categoria** (escolhida): o cliente pode decidir o que fazer
  olhando `type`, sem acoplar a nenhuma mensagem textual.

## Critério
Previsibilidade para quem consome a API: um único formato de erro, documentável no Swagger, com
`type` estável entre versões.

## Custo / trade-off
Toda nova categoria de erro de negócio exige declarar um novo `type` em `ProblemTypes` e um
`@ExceptionHandler` correspondente — um passo extra comparado a simplesmente lançar uma
exceção genérica, mas que paga pela consistência do contrato.

## Consequências
- Todo erro da API é auto-descritivo e documentado, com `X-Request-Id` para correlação com os
  logs.
- Erros que escapam da checagem (não mapeados em `GlobalExceptionHandler`) caem no tratador
  genérico e viram `internal-error` (500) — por isso novas exceções lançadas por bibliotecas de
  terceiros (como `AccessDeniedException` do Spring Security) precisam ser mapeadas
  explicitamente (ver ADR-0001).
