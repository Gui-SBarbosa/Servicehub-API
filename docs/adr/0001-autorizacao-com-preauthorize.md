# ADR-0001: Autorização declarativa com `@PreAuthorize` em vez de checagem manual nos Services

## Status
Aceita

## Contexto
As regras de quem pode executar cada ação (ex.: só `PROVIDER` publica serviço, só `ADMIN`
gerencia usuários) precisavam valer de forma consistente em vários endpoints. A primeira
versão fazia essa checagem manualmente dentro de cada Service, lançando `ForbiddenException`
quando o papel do usuário autenticado não permitia a operação.

## Decisão
Mover a checagem de papel para a camada de Controller, usando `@PreAuthorize` do Spring
Security com `@EnableMethodSecurity`, e remover as checagens manuais equivalentes dos Services.

## Alternativas consideradas
- **Checagem manual no Service** (abordagem original): `if (role != X) throw new ForbiddenException(...)`.
- **`@PreAuthorize` no Controller** (escolhida): a regra fica declarada junto da rota.

## Critério
Consistência e legibilidade: a regra de acesso fica visível na assinatura do método, perto da
rota que ela protege, em vez de espalhada dentro da lógica de negócio do Service.

## Custo / trade-off
A exceção de autorização (`AccessDeniedException`) passa a ser lançada durante o despacho do
Spring MVC (dentro do proxy AOP em volta do Controller), e não mais dentro do filtro de
segurança. Esse comportamento é menos óbvio: inicialmente a exceção estava sendo capturada pelo
tratador genérico de erro (`@ExceptionHandler(Exception.class)`) do `GlobalExceptionHandler`,
produzindo **500** em vez do **403** esperado. O problema só foi detectado pela bancada de
testes oficial (passo "Cliente não publica serviço"), porque os testes automatizados do projeto
não cobriam uma requisição HTTP real com papel incorreto contra um endpoint protegido por
`@PreAuthorize`.

## Evidência
- Commit `fdae2f3`: regras de negócio e remoção das checagens manuais de papel nos Services.
- Commit `1aa9848`: adição de `@ExceptionHandler(AccessDeniedException.class)` no
  `GlobalExceptionHandler`, retornando 403 em `ProblemDetail`.
- Bancada de testes: passo 14 ("Cliente não publica serviço") passou a responder 403 após a
  correção.

## Consequências
- Regras de acesso ficam centralizadas e fáceis de auditar nos Controllers.
- Qualquer exceção de autorização lançada dentro do Controller precisa de um
  `@ExceptionHandler` explícito no `GlobalExceptionHandler` — do contrário, cai no tratador
  genérico e vira 500.
