# Online Library

Семестровий фундамент: базовий CRUD-додаток (предметна область — **онлайн-бібліотека**)
на стандартному стеку Spring Boot з подвійною моделлю автентифікації:
**OIDC** (Keycloak) для UI та **JWT** для прямих API-запитів.

## Стек

| Шар | Технологія |
|-----|-----------|
| Web / REST | Spring MVC (`@RestController`, `@Controller` + Thymeleaf) |
| Бізнес-логіка | `@Service` |
| Доступ до даних | Spring Data JPA + Hibernate |
| Мапінг Entity ↔ DTO | **MapStruct** |
| Міграції БД | **Liquibase** (`spring-boot-liquibase`) |
| Безпека | Spring Security 7 — 2× `SecurityFilterChain` + `@PreAuthorize` |
| IdP | Keycloak 26 (Docker) |
| БД | PostgreSQL 16 |

## Доменна модель

`Author 1—* Book *—1 Category` — сутності `Author`, `Category`, `Book`.

## Ролі та користувачі (Keycloak realm `online-library`)

| Користувач | Пароль | Ролі | Права |
|-----------|--------|------|-------|
| `admin` | `admin` | ADMIN, USER | повний CRUD |
| `user`  | `user`  | USER | лише читання (GET) |

Клієнт: `online-library-app`, секрет `online-library-secret`.

## Як запустити

> Порядок важливий: Keycloak має бути піднятий **до** застосунку
> (resource server і OIDC-клієнт виконують discovery на старті).

1. **PostgreSQL** — вже працює на `localhost:5432` (`postgres` / `hatkom`, БД `postgres`).

2. **Keycloak** (realm імпортується автоматично):
   ```bash
   docker compose up -d
   ```
   Консоль: http://localhost:8081 (`admin` / `admin`).

3. **Застосунок**:
   ```bash
   ./mvnw spring-boot:run
   ```
   UI: http://localhost:8080

При старті Liquibase створює схему на чистій БД (таблиці + seed-дані).

## Дві моделі автентифікації

### OIDC (UI)
Неавтентифікований перехід на захищену сторінку → редирект на
`/oauth2/authorization/keycloak` → сторінка логіну Keycloak → сесія.

### JWT (API)
`/api/**` — stateless, приймає `Authorization: Bearer <token>`.
Отримати токен (password grant):
```bash
curl -X POST http://localhost:8081/realms/online-library/protocol/openid-connect/token \
  -d grant_type=password -d client_id=online-library-app \
  -d client_secret=online-library-secret -d username=admin -d password=admin
```

## Два способи обмеження доступу

| Механізм | Де | Приклад |
|----------|-----|---------|
| `SecurityFilterChain` | `SecurityConfig.apiFilterChain` | `DELETE /api/**` вимагає ADMIN → 403 |
| `@PreAuthorize` | `*Service.create/update` | `POST /api/**` від USER → 403 (`AccessDeniedException`) |

Ролі Keycloak (`realm_access.roles`) мапляться у `ROLE_*` для обох ланцюгів
(`KeycloakRoles`, `KeycloakJwtRoleConverter`, OIDC authorities mapper).

## REST endpoints

`/api/books`, `/api/authors`, `/api/categories` — стандартний CRUD
(`GET` list, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`).

## Колекція запитів для захисту

- `requests/online-library.http` — IntelliJ / VS Code REST Client
- `requests/OnlineLibrary.postman_collection.json` — Postman

Обидві покривають: отримання токенів admin/user, CRUD, а також негативні
сценарії 401 / 403 (filter chain та `@PreAuthorize`).

## Відповідність Acceptance Criteria

1. **CRUD + MapStruct** — `controller.api` / `service` / `repository` / `entity` / `dto` + `mapper`.
2. **Liquibase** — `src/main/resources/db/changelog/**`, `ddl-auto: none`.
3. **UI** — Thymeleaf: `/books`, `/authors`, `/categories` (список + форми).
4. **OIDC** — редирект на Keycloak, сесія.
5. **JWT** — `oauth2ResourceServer().jwt()`, bearer-токени без сесії.
6. **Filter chain** — `DELETE /api/**` та `/admin/**` вимагають ADMIN.
7. **@PreAuthorize** — на методах сервісів (create/update).
8. **Колекція запитів** — `requests/`.
