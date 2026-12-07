# Diagnóstico de desenvolvimento — ServiceHub API

Registro dos problemas reais encontrados durante o desenvolvimento, como foram diagnosticados e
como foram corrigidos. Decisões de arquitetura mais amplas estão em `docs/adr/`.

## 1. `Specification.where(null)` ambíguo (Spring Data JPA)

**Sintoma**: `ServiceRequestService.list()` não compilava; `Specification.where(null)` gerava
erro de referência de método ambígua, pois a interface `Specification` do Spring Data mais
recente tem duas sobrecargas de `where` que colidem com um literal `null`.

**Causa**: ambiguidade de overload do compilador Java com um argumento `null` sem tipo
explícito.

**Correção**: substituir `Specification.where(null)` por uma especificação neutra explícita,
`(root, query, cb) -> cb.conjunction()`, que não ambiguiza a sobrecarga.

## 2. `ObjectMapper` errado na conversão de erros de segurança (Jackson 2 vs. Jackson 3)

**Sintoma**: a aplicação falhava ao subir o contexto do Spring (`NoSuchBeanDefinitionException`
no teste de contexto), apontando para `ProblemDetailSecurityHandlers`.

**Causa**: o Spring Boot 4 usa Jackson 3 (pacote `tools.jackson.databind`) como implementação
padrão, não o tradicional `com.fasterxml.jackson.databind` (presente no classpath apenas de
forma transitiva, via `jjwt-jackson`, para uso interno da própria biblioteca JWT).
`ProblemDetailSecurityHandlers` importava o `ObjectMapper` do pacote errado, e o Spring não
encontrava um bean compatível para injetar.

**Correção**: trocar o import para `tools.jackson.databind.ObjectMapper`.

## 3. `POST /api/v1/services` com papel errado retornava 500 em vez de 403

**Sintoma**: a bancada de testes oficial (passo 14, "Cliente não publica serviço") reportava
`500 Internal Server Error` com `type: urn:servicehub:problem:internal-error`, quando o esperado
era `403 Forbidden`. Um usuário `CLIENT` autenticado, tentando publicar um serviço
(`POST /api/v1/services`, endpoint restrito a `PROVIDER`), disparava esse erro.

**Causa**: `@PreAuthorize("hasRole('PROVIDER')")` no Controller lança
`org.springframework.security.access.AccessDeniedException` quando nega o acesso. Essa exceção é
lançada *dentro* do despacho do Spring MVC (via proxy AOP em volta do método do Controller), e
não dentro do filtro de segurança propriamente dito. Como o `@RestControllerAdvice`
(`GlobalExceptionHandler`) só tinha um `@ExceptionHandler(Exception.class)` genérico (sem um
handler específico para `AccessDeniedException`), essa exceção caía no tratador genérico,
que responde sempre com `500`.

Esse é também o motivo pelo qual os testes automatizados do projeto (`AuthServiceTest`,
`ServicehubApiApplicationTests`) não pegaram o problema antes: nenhum deles fazia uma
requisição HTTP real, através de toda a cadeia de filtros e do dispatch do MVC, com um usuário
autenticado mas sem o papel exigido. A bancada de testes, por rodar contra a API real via HTTP,
foi o primeiro teste a exercitar esse caminho.

**Correção**: adicionar `@ExceptionHandler(AccessDeniedException.class)` em
`GlobalExceptionHandler`, retornando `403 Forbidden` com `ProblemTypes.FORBIDDEN`, no mesmo
formato `ProblemDetail` usado pelos demais erros da API. Ver detalhes da decisão em
[`docs/adr/0001-autorizacao-com-preauthorize.md`](adr/0001-autorizacao-com-preauthorize.md).

**Como foi confirmado**: `mvnw verify` verde, seguido de `docker compose up -d --build` e nova
execução da bancada de testes — o passo 14 passou a responder `403` corretamente, sem afetar os
demais 14 passos.

## 4. Autoria incorreta em 4 commits

**Sintoma**: os commits de `feat: standardize API routes...` até
`feat: implement business rules...` estavam assinados com uma conta/e-mail do GitHub diferente
da conta real do autor (`Gui-SBarbosa`), por conta de uma configuração local de Git trocada
entre sessões de trabalho.

**Correção**: `git rebase <commit-base> --exec 'git commit --amend --no-edit --author="..."'`
reaplicando os 4 commits com o autor correto, seguido de `git push --force-with-lease` para
atualizar o histórico remoto (os commits já estavam publicados no `origin/main`).
