# Task Memory: task_06.md

Keep only task-local execution context here. Do not duplicate facts that are obvious from the repository, task file, PRD documents, or git history.

## Objective Snapshot

- Implementar a API administrativa de categorias sob `/api/v1/admin/categories` para ADMIN e EDITOR_DE_CATALOGO, com criação, listagem paginada, detalhe, atualização, ativação e desativação sem delete físico.
- Entregar testes unitários e de integração alinhados à task_06; Docker local segue indisponível conforme memória compartilhada, então Testcontainers pode ser pulado localmente.

## Important Decisions

- O controller de categorias replica a proteção em duas camadas: regra global em `SecurityConfig` e `@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR_DE_CATALOGO')")` no controller.
- A validação de nome fica tanto no DTO (`NotBlank`/`Size`) quanto no service para proteger chamadas internas e testes unitários.
- Duplicidade de nome é tratada no service com checks case-insensitive antes de persistir, alinhada ao índice único `uq_categories_name_lower` da migration.

## Learnings

- Testes de integração de categoria foram criados com filtros reais de segurança e JWT emitido por `/api/v1/auth/login`; localmente eles ficam skipped quando Docker/Testcontainers não está disponível.

## Files / Surfaces

- Criados: `src/main/kotlin/com/grau/tecnico/category/CategoryEntity.kt`, `CategoryRepository.kt`, `CategoryDtos.kt`, `CategoryExceptions.kt`, `CategoryService.kt`, `CategoryController.kt`.
- Criados: `src/test/kotlin/com/grau/tecnico/category/CategoryServiceTests.kt`, `CategoryManagementIntegrationTests.kt`.
- Atualizados: `task_06.md`, `_tasks.md` e esta memória de task.

## Errors / Corrections

- Sinal pré-mudança: `./gradlew test --tests '*Category*'` falhava porque não existiam testes de categoria.
- Após implementação, imports não usados nos testes foram removidos e o helper de criação via API passou a validar status `201 Created`.

## Ready for Next Run

- Validação final executada: `./gradlew check` com `BUILD SUCCESSFUL`; a classe de integração de categoria registra 5 testes skipped localmente por `@Testcontainers(disabledWithoutDocker = true)`.
