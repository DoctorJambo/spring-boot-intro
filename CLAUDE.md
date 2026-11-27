# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Spring Boot 4.1 / Java 21 REST API for a book catalog with user registration and role-based access. Maven build (use the `mvnw` / `mvnw.cmd` wrapper).

## Commands

```bash
./mvnw clean verify                 # full build: compile + checkstyle + tests (what CI runs)
./mvnw checkstyle:check             # lint only
./mvnw test                         # all tests
./mvnw test -Dtest=SpringBootIntroApplicationTests#contextLoads   # single test
./mvnw spring-boot:run              # run app (needs local MySQL, see below)
./mvnw liquibase:update             # apply migrations manually via src/main/resources/liquibase.properties
```

- **Checkstyle runs in the `compile` phase and fails the build on errors** (`checkstyle.xml`, Google-style based, 100-char line limit, no tabs, newline at EOF). Any `compile`/`test`/`package` invocation will fail on style violations in `src/main`.
- The app requires MySQL at `localhost:3306/productdb` (credentials in `application.properties`). Tests use H2 in-memory via `src/test/resources/application.properties`.
- CI (`.github/workflows`) runs `mvn verify` against a MySQL 8.4 service container.

## Architecture

Layered: `controller` → `service` (interface + `*Impl`) → `repository/mainrepository` (Spring Data JPA) → `model`. DTOs in `dto/book` and `dto/user`; entity↔DTO conversion via MapStruct mappers in `mapper`.

- **Context path is `/api`** (`server.servlet.context-path`), so endpoints are `/api/books`, `/api/auth/registration`, Swagger at `/api/swagger-ui/index.html`.
- **Schema is owned by Liquibase**, not Hibernate (`ddl-auto=validate`). Any entity change needs a new changeset in `src/main/resources/db/changelog/changes/` registered in `db.changelog-master.yaml`. The changelog also seeds an admin user and the `ADMIN`/`USER` roles.
- **Soft delete**: `Book` and `User` use `@SQLDelete` + `@SQLRestriction("is_deleted = false")`; `deleteById` marks rows deleted rather than removing them, and deleted rows are invisible to all queries.
- **Security** (`config/SecurityConfig`): stateless-ish HTTP Basic, CSRF disabled. `/auth/**`, `/error`, Swagger paths are public; everything else requires authentication. Authorization is method-level via `@PreAuthorize` on controllers (`@EnableMethodSecurity`). `User` implements `UserDetails` (username = email) and `Role` implements `GrantedAuthority`, returning `ROLE_<name>` so `hasRole('ADMIN')` works. New registrations get the `USER` role (`UserServiceImpl`).
- **MapStruct**: all mappers use `@Mapper(config = MapperConfig.class)` (Spring component model, constructor injection, null checks, impls generated into `mapper.impl`). Annotation processor order in `pom.xml` matters: Lombok → lombok-mapstruct-binding → MapStruct.
- **Book search**: `GET /books/search` builds a JPA `Specification` via `BookSpecificationBuilder`, which combines per-field `SpecificationProvider` beans (`repository/specificationprovider/impl`). To add a search criterion: add a field to `BookSearchParametersDto`, a new `SpecificationProvider<Book>` component, and wire it into the builder.
- **Validation**: custom constraint annotations in `annotations/` (`@FieldMatch` for password/repeat-password, `@StartWithUpper`) with validators in `service/validator`. `GlobalExceptionHandler` maps validation errors → 400, `EntityNotFoundException` → 404, `RegistrationException` → 409.
- Jackson is configured with `fail-on-unknown-properties=true`, so request bodies with extra fields are rejected.
