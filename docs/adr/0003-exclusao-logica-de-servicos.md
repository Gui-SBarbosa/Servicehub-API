# ADR-0003: Exclusão lógica de serviços em vez de exclusão física

## Status
Aceita

## Contexto
Um serviço (`ServiceOffering`) pode já ter solicitações (`service_requests`) e avaliações
(`reviews`) associadas a ele quando o prestador decide removê-lo do catálogo. Excluir a linha
fisicamente do banco quebraria essas referências e destruiria o histórico de contratações já
concluídas.

## Decisão
`DELETE /api/v1/services/{id}` não remove a linha do banco: marca o serviço como inativo
(campo `active = false`) e passa a responder `204 No Content`. Um serviço inativo some das
buscas públicas (`GET /api/v1/services`), mas continua visível para o próprio prestador e para
`ADMIN`, e seu histórico de solicitações e avaliações permanece intacto. A desativação só é
permitida quando o serviço não tem solicitações ativas (`PENDING`, `ACCEPTED` ou
`IN_PROGRESS`) — caso contrário, a API responde `409 Conflict`.

## Alternativas consideradas
- **Exclusão física** (`DELETE FROM services WHERE id = ?`): rejeitada por quebrar a integridade
  referencial com `service_requests` e `reviews` já existentes.
- **Exclusão lógica com flag `active`** (escolhida): preserva o histórico e o schema.

## Critério
Integridade do histórico: uma avaliação ou solicitação concluída não pode apontar para um
serviço que "nunca existiu".

## Custo / trade-off
Toda consulta pública de serviços precisa filtrar explicitamente por `active = true`
(`ServiceOfferingService.findPublic`), e a visibilidade de um serviço inativo para o próprio
dono exige uma regra extra (`getVisible`) em vez de um simples `findById`.

## Consequências
- O schema não precisa de uma tabela de auditoria separada para saber se um serviço já existiu.
- Qualquer novo endpoint de listagem de serviços precisa lembrar de aplicar o filtro de
  `active`, ou vai expor serviços que o prestador já retirou do catálogo.
