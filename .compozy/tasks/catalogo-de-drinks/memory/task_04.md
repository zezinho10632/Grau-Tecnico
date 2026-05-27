# Task Memory: task_04.md

Keep only task-local execution context here. Do not duplicate facts that are obvious from the repository, task file, PRD documents, or git history.

## Objective Snapshot

- Implementar o módulo `com.grau.tecnico.user` para gestão administrativa de usuários, roles, hash de senha, endpoints `/api/v1/admin/users` e ativação/desativação sem exclusão física.

## Important Decisions

- Usar `PasswordEncoder`/BCrypt como bean de infraestrutura para criação e troca de senha; os testes de controller desabilitam filtros de segurança porque a autorização JWT/admin-only será efetivada no task_05.
- Adicionar `@PreAuthorize("hasRole('ADMIN')")` no controller para deixar o contrato admin-only preparado; a aplicação ainda depende do task_05 para habilitar/autenticar roles via JWT.

## Learnings

- Baseline confirmado: antes desta tarefa só existia `RoleName`; não havia `UserService`, `UserController`, `PasswordEncoder` ou endpoint `admin/users` em `src`.
- `PasswordEncoder.encode` é visto como nullable pelo Kotlin nesta versão das APIs Spring Security; o serviço trata retorno nulo como erro interno para manter `passwordHash` não nulo.
- `./gradlew check` passou localmente, mas `UserManagementIntegrationTests` ficou com 3 testes skipped por `@Testcontainers(disabledWithoutDocker = true)` porque Docker não está instalado nesta máquina.

## Files / Surfaces

- Tocou `src/main/kotlin/com/grau/tecnico/user/*`, `src/main/kotlin/com/grau/tecnico/config/PasswordConfig.kt`, `src/test/kotlin/com/grau/tecnico/user/UserServiceTests.kt` e `src/test/kotlin/com/grau/tecnico/user/UserManagementIntegrationTests.kt`.

## Errors / Corrections

- Corrigidos erros de compilação causados por `PasswordEncoder.encode(...)` nullable no código principal e nos testes.

## Ready for Next Run

- Para concluir tracking como completed, rodar a suíte em ambiente com Docker e confirmar que os testes Testcontainers de user management executam sem skips/falhas.
