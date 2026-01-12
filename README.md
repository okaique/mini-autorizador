# Mini Autorizador

Projeto de mini autorizador em Spring Boot, com foco em regras de negócio, contratos REST e persistência de cartões.

## Visão geral
- Criar cartão com saldo inicial fixo.
- Consultar saldo do cartão.
- Autorizar transações e debitar saldo quando aprovado.
- Autenticação Basic obrigatória em todos os endpoints.

## Regras de autorização
Uma transação só é aprovada quando:
1) O cartão existe.  
2) A senha está correta.  
3) O saldo é suficiente.

Quando alguma regra falha, a resposta é `422` com `SALDO_INSUFICIENTE`, `SENHA_INVALIDA` ou `CARTAO_INEXISTENTE`.

## Arquitetura e camadas
Projeto organizado em camadas no estilo Clean/Hexagonal:
- `domain`: entidades e regras puras, sem Spring ou JPA.
- `application`: casos de uso e ports (entradas e saídas).
- `infrastructure`: detalhes de persistência, segurança e lock.
- `interfaces`: controllers REST, DTOs, mappers e handlers.

Ports são definidos em `application` e implementados em `infrastructure`, mantendo a dependência sempre para dentro.

## Estrutura de pastas (resumo)
- `src/main/java/com/vr/mini_autorizador/domain`: Card, VOs e regras.
- `src/main/java/com/vr/mini_autorizador/application`: use cases, ports e DTOs.
- `src/main/java/com/vr/mini_autorizador/interfaces`: controllers, DTOs REST e mappers.
- `src/main/java/com/vr/mini_autorizador/infrastructure`: JPA, security, lock e password.
- `src/main/resources/db/migration`: scripts Flyway.
- `src/test/java/com/vr/mini_autorizador`: testes unitários e de integração.

## Modelagem de domínio
- `Card`: entidade com número, senha (hash) e saldo.
- `CardNumber`: VO com validação de 16 dígitos.
- `Money`: VO com `BigDecimal` e escala 2.
- `PasswordHash`: VO que encapsula o hash.
- `AuthorizationPolicy`: executa regras em cadeia e retorna a primeira negativa.


## Design patterns e boas práticas
- **Strategy / Chain of Responsibility**: `AuthorizationPolicy` executa regras em sequência, facilitando a adição de novas regras.
- **Value Objects**: `Money`, `CardNumber` e `PasswordHash` garantem valores válidos e imutabilidade.
- **Repository**: ports em `application` isolam a persistência e permitem trocar a infraestrutura.
- **Dependency Injection**: IoC do Spring desacopla as implementações.

## Persistência e migrações
- MySQL com JPA e Flyway.
- Tabela `cards` em `src/main/resources/db/migration/V1__create_cards_table.sql`.
- Otimismo com `@Version` para concorrência.

## Concorrência
- `TransactionLockPort` usa `DbTransactionLockAdapter`.
- Transações em `REQUIRES_NEW` e retry configurável por `app.lock.retry` (default 3).
- Em falha de lock após as tentativas, retorna erro técnico (`400` com mensagem do handler).

## Segurança
- Spring Security Basic para todas as rotas.
- Usuário em memória definido em `src/main/resources/application.yaml`.
  - Usuário: `username`
  - Senha: `password` (hash em BCrypt no arquivo).

## Observabilidade
- Actuator com `health` e `info`.
- Log com MDC para `cardNumber` em autorizações.

## Endpoints

### POST /cartoes
**Request**
```json
{
  "numeroCartao": "6549873025634501",
  "senha": "1234"
}
```

**Responses**
- `201` com o mesmo body enviado.
- `422` quando o cartão já existe (mesmo body).
- `401` se o Basic Auth falhar.

### GET /cartoes/{numeroCartao}

**Responses**
- `200` com body em texto, exemplo: `495.15`
- `404` quando o cartão não existe.
- `401` se o Basic Auth falhar.

### POST /transacoes
**Request**
```json
{
  "numeroCartao": "6549873025634501",
  "senhaCartao": "1234",
  "valor": 10.00
}
```

**Responses**
- `201` com body `OK`.
- `422` com `SALDO_INSUFICIENTE | SENHA_INVALIDA | CARTAO_INEXISTENTE`.
- `401` se o Basic Auth falhar.

## Validação e erros
- Bean Validation nos DTOs (`numeroCartao`, `senha`, `valor`).
- Erros de validação retornam `400` com JSON simples via handler.

### Exemplo de erro de validação (400)
Quando o payload viola as regras de validação, a API retorna 400 com o seguinte formato:
```json
{
  "message": "Número do cartão inválido"
}
```

## Suposições

Para pontos não explicitamente definidos no enunciado, foram adotadas as seguintes suposições:

- Foi utilizado apenas o banco de dados relacional disponibilizado no `docker-compose.yml`, mantendo o banco não relacional comentado, conforme permitido pelo desafio.
- Não há persistência de transações, apenas atualização do saldo do cartão, conforme instrução explícita.
- A validação de formato do número do cartão e da senha é realizada na camada de API, enquanto o domínio assume apenas valores válidos.
- Em cenários de concorrência envolvendo múltiplas transações simultâneas para o mesmo cartão, o sistema garante que apenas uma transação seja efetivada quando o saldo não comportar ambas.

## Como executar
1) Subir o banco:
   - `docker compose -f docker/docker-compose.yml up --build`
2) Rodar a aplicação:
   - `mvn spring-boot:run`
3) Importar a coleção do Insomnia:
   - `insomnia/mini-autorizador.json`

## Testes
- Unitários e de integração:
  - `mvn test`
- Integração requer MySQL ativo e migrations aplicadas.