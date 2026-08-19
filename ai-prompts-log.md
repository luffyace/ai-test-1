# AI Prompts Log — Book Catalog Service

## Overview

This document records all AI prompts, skills, and AI-related inputs used during the development of the Book Catalog Service. The entire project was built using AI-assisted development with Qoder (AI coding assistant).

## AI Tool

- **Tool**: Qoder (AI Coding Assistant)
- **Role**: Requirements analysis, technical design, task planning, code generation, test writing, and verification

## Development Process & Prompts

### Phase 1: Requirements (requirements.md)

**Skill used**: `/requirements`

**Prompt**:
> Build a "Book Catalog Service": a Spring Boot microservice that allows clients to manage a collection of books (CRUD). RESTful CRUD API (No UI needed). Apply at least 2 design patterns. Write unit tests and API tests with ≥ 80% code coverage. Tech stack: JDK 1.8, Spring Boot 2.x, H2 (embedded), Maven. Design patterns: Repository Pattern + DTO Pattern.

**AI actions**:
- Created requirements directory structure
- Drafted initial requirements based on the task description
- Asked clarification questions about book attributes, ISBN uniqueness, pagination, search, delete strategy, and authentication
- Incorporated user answers into final requirements.md

### Phase 2: Spec (spec.md)

**Skill used**: `/spec`

**Prompt**:
> 基于 docs/initiatives/v1-book-catalog-service/requirements.md 生成 spec.md。技术栈：JDK 1.8, Spring Boot 2.x, H2 (embedded), Maven。设计模式：Repository Pattern + DTO Pattern。

**AI actions**:
- Added user stories (US-1 to US-5)
- Defined HTTP status code conventions (201/200/400/404/409)
- Identified 8 boundary cases (empty values, negative numbers, concurrency, empty filters, etc.)

### Phase 3: Plan (plan.md)

**Skill used**: `/plan`

**Prompt**:
> 基于 docs/initiatives/v1-book-catalog-service/spec.md 生成技术方案 plan.md。技术栈：JDK 1.8, Spring Boot 2.x, H2 (embedded), Maven。设计模式：Repository Pattern + DTO Pattern。

**AI actions**:
- Designed layered architecture (Controller → Service → Repository)
- Defined 2 design patterns: Repository Pattern + DTO Pattern
- Created directory structure, data model, API definitions, flow diagrams
- Planned testing strategy (4 test classes)
- Defined 7 implementation stages

### Phase 4: Tasks (tasks.md)

**Skill used**: `/tasks`

**Prompt**:
> 基于 docs/initiatives/v1-book-catalog-service/spec.md 和 plan.md 拆分原子任务 tasks.md。

**AI actions**:
- Decomposed plan into 12 atomic tasks (T001-T012)
- Defined dependencies, acceptance criteria, and verification methods for each task

### Phase 5: Execute (T001-T012)

**Skill used**: `/execute`

**Prompt**:
> 按 docs/initiatives/v1-book-catalog-service/tasks.md 从 T001 开始顺序执行全部任务。

**AI actions per task**:

| Task | AI Action |
|------|-----------|
| T001 | Generated pom.xml (Spring Boot 2.7.18, JDK 1.8, H2, JPA, Validation, Lombok), BookCatalogApplication.java, application.yml |
| T002 | Generated Book.java (JPA Entity with @Where for soft delete), BookRepository.java (Spring Data JPA with custom query methods) |
| T003 | Generated CreateBookRequest.java, UpdateBookRequest.java (with javax.validation), BookResponse.java, BookConverter.java |
| T004 | Generated BookNotFoundException.java, IsbnAlreadyExistsException.java, GlobalExceptionHandler.java (@RestControllerAdvice) |
| T005 | Generated BookService.java (interface), BookServiceImpl.java (business logic with ISBN uniqueness check, soft delete, pagination) |
| T006 | Generated PageResponse.java, BookController.java (5 REST endpoints) |
| T007 | Generated BookConverterTest.java (5 test cases) |
| T008 | Generated BookServiceImplTest.java (16 test cases with Mockito) |
| T009 | Generated BookRepositoryTest.java (@DataJpaTest, 10 test cases) |
| T010 | Generated BookControllerTest.java (@WebMvcTest + MockMvc, 16 test cases) |
| T011 | Added JaCoCo plugin to pom.xml (80% line coverage threshold) |
| T012 | Generated this ai-prompts-log.md |

## Design Patterns Applied

### 1. Repository Pattern
- `BookRepository` interface extends `JpaRepository<Book, Long>`
- Service layer depends only on the repository interface, not on JPA internals
- Custom query methods derived from method naming conventions

### 2. DTO Pattern
- `CreateBookRequest` / `UpdateBookRequest` for input (with validation annotations)
- `BookResponse` for output
- `BookConverter` handles Entity ↔ DTO conversion
- Isolates API contract from domain model

## Summary

| Metric | Value |
|--------|-------|
| Total AI prompts | 5 (one per phase) |
| Skills used | requirements, spec, plan, tasks, execute |
| Source files generated | 14 (main) + 4 (test) |
| Test cases | 47 |
| Code coverage | ≥ 80% (verified by JaCoCo) |
| Build result | BUILD SUCCESS |
