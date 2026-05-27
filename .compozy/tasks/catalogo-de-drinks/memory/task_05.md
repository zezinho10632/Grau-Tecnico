# Task Memory: task_05.md

Keep only task-local execution context here. Do not duplicate facts that are obvious from the repository, task file, PRD documents, or git history.

## Objective Snapshot

- Implementar login email/senha, emissão/parse de JWT HS256 configurável e autorização por papel para rotas admin/editor/publicas.
- Sinal pré-mudança: `./gradlew test --tests '*Auth*'` falha porque ainda não existem testes Auth.

## Important Decisions

- JWT implemented with Nimbus JOSE/JWT using existing `JwtProperties` values: `secret`, `issuer`, and `expirationSeconds`.
- Security route rules are centralized in `SecurityConfig`; `UserController` keeps its existing `@PreAuthorize("hasRole('ADMIN')")` as a second guard.
- Security 401/403 responses are written by custom Spring Security handlers because filter-chain failures do not pass through `GlobalExceptionHandler`.

## Learnings

- `AGENTS.md` e `CLAUDE.md` locais do projeto não existem; a orientação carregada veio de `/home/jose/CLAUDE.md` e dos documentos PRD/TechSpec/ADRs.
- `JwtProperties` e `PasswordConfig` já existem; a autenticação deve reutilizá-los.
- `@WebMvcTest` de erros carregava filtros por component scan; o JWT filter precisa ser condicional para não exigir `JwtTokenService` em slices sem auth.

## Files / Surfaces

- Planejado: `auth`, `config`, `user`, `common.error`, testes de auth/security e tracking da tarefa.
- Tocado: `auth/*`, `config/Security*`, `config/JwtAuthenticationFilter.kt`, `config/ClockConfig.kt`, `user/UserRepository.kt`, testes de auth/config/user e arquivos de tracking.

## Errors / Corrections

- Corrigido uso de `Mockito.any()` em teste Kotlin para evitar NPE/unfinished verification com parâmetros não nulos.
- `./gradlew check` falhou inicialmente por cobertura 0.72; adicionados testes unitários para handlers/filtro/caminhos negativos, elevando a cobertura acima do mínimo.

## Ready for Next Run

- `./gradlew check` passou localmente; testes Testcontainers permanecem pulados nesta máquina sem Docker por `disabledWithoutDocker = true`.
