# Unit-тестування (Лабораторна №2)

## Що покрито

Бізнес-логіка живе в сервісах, тому саме вони — під тестами. Залежності
(репозиторії, маппери) імітуються Mockito; Spring-контекст **не** піднімається.

| Клас | Тест | Покриття (line) |
|------|------|-----------------|
| `AuthorService` | `AuthorServiceTest` (8) | 100% |
| `CategoryService` | `CategoryServiceTest` (8) | 100% |
| `BookService` | `BookServiceTest` (11) | 100% |
| `KeycloakRoles` | `KeycloakRolesTest` (5) | 100% |
| `KeycloakJwtRoleConverter` | `KeycloakJwtRoleConverterTest` (2) | 100% |

**Разом: 34 тести, 100% покриття бізнес-логіки** (вимога — 60%).

## Як запустити

```bash
./mvnw test           # прогнати тести
./mvnw verify         # тести + звіт JaCoCo + перевірка порогу 60%
```

Звіт покриття: `target/site/jacoco/index.html`.

## Відповідність Acceptance Criteria

- **AC1 (happy path + реальний assertion)** — `*_returns*`/`*_savesAndReturnsDto` перевіряють фактичний результат через `assertThat`.
- **AC2 (невалідні дані / відмова)** — `*_whenMissing_throwsNotFound`, `create_whenAuthorMissing_*`, `create_whenCategoryIdIsNull_*` (граничний випадок).
- **AC3 (моки без Spring)** — `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`; жодного `@SpringBootTest`.
- **AC4 (mutation test)** — навмисно ламали умову в `AuthorService.delete` (`!existsById` → `existsById`): впало 2 тести (`delete_whenAuthorExists_deletesById`, `delete_whenAuthorMissing_*`); після повернення коду — знову зелено. *(Скріншот падіння — у звіті.)*
- **AC5 (детермінізм)** — немає БД/мережі/ФС, `Thread.sleep`, залежності від порядку; усі дані — у пам'яті.
- **AC6 (якість)** — імена у форматі `method_scenario_expectedResult`; тіло за Arrange-Act-Assert (коментарі `// Arrange/Act/Assert`).
- **AC7 (побічні ефекти)** — `verify(repository).save(...)`, `verify(...).deleteById(...)`, `verify(..., never())...`; у `BookServiceTest` — `ArgumentCaptor<Book>` перевіряє, що в збережений об'єкт підставлено правильні `author`/`category`.
- **AC8 (кожен публічний метод)** — для `findAll`, `findById`, `create`, `update`, `delete` кожного сервісу є і happy-, і failure-тест.

## Відтворити mutation-демо (для скріншота)

1. У [AuthorService.delete](src/main/java/ipz/onlinelibrary/service/AuthorService.java) заміни `if (!repository.existsById(id))` на `if (repository.existsById(id))`.
2. `./mvnw -Dtest=AuthorServiceTest test` → **2 падіння** (це і є доказ).
3. Поверни `!` назад → `./mvnw -Dtest=AuthorServiceTest test` → **зелено**.

## Примітки

- JaCoCo-агент інструментує лише пакет `ipz.onlinelibrary.*` — бо Mockito/ByteBuddy
  генерують допоміжні класи під рівень запущеної JVM (Java 26 = major 70), який
  агент ще не читає. На покриття нашого коду це не впливає.
- Попередження «Mockito is currently self-attaching…» — нешкідливе (стосується
  майбутніх версій JDK), на результат тестів не впливає.
