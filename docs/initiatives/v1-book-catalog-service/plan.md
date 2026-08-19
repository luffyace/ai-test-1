# Book Catalog Service 技术方案

## 1. 需求摘要

构建图书目录管理微服务，提供图书 CRUD 的 RESTful API。支持分页查询、条件筛选、ISBN 唯一性约束、逻辑删除。

## 2. 技术选型

| 项 | 选择 | 说明 |
|----|------|------|
| JDK | 1.8 | 项目约束 |
| Spring Boot | 2.7.x | 最新 2.x 稳定版 |
| 数据库 | H2 (embedded) | 内嵌模式，免安装 |
| ORM | Spring Data JPA | 配合 Repository Pattern |
| 构建 | Maven | 项目约束 |
| 参数校验 | javax.validation (Hibernate Validator) | Spring Boot 内置 |
| 测试 | JUnit 5 + Mockito + MockMvc | 单元测试 + API 测试 |
| 覆盖率 | JaCoCo | Maven 插件，目标 ≥ 80% |

## 3. 系统架构

```
┌─────────────────────────────────────────────────────┐
│                   Client (HTTP)                      │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│              Controller Layer (REST)                  │
│         BookController — 接收请求、参数校验           │
└──────────────────────┬──────────────────────────────┘
                       │ DTO ↔ Domain
┌──────────────────────▼──────────────────────────────┐
│              Service Layer (Business)                 │
│         BookService — 业务编排、事务管理              │
└──────────────────────┬──────────────────────────────┘
                       │ Domain Model
┌──────────────────────▼──────────────────────────────┐
│            Repository Layer (Data Access)             │
│    BookRepository — Spring Data JPA 接口             │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│                  H2 Database                          │
└─────────────────────────────────────────────────────┘
```

## 4. 设计模式

### 4.1 Repository Pattern

- **意图**：将数据访问逻辑封装到独立接口，隔离领域层与持久化细节
- **实现**：
  - `BookRepository` 接口继承 `JpaRepository<Book, Long>`
  - 自定义查询方法通过方法命名规则派生（Spring Data JPA 自动生成实现）
  - Service 层只依赖 Repository 接口，不直接接触 JPA 底层 API
- **收益**：数据访问可替换、可测试（Mock Repository）

### 4.2 DTO Pattern

- **意图**：隔离 API 契约与领域模型，避免内部变更泄漏到接口层
- **实现**：
  - `CreateBookRequest` / `UpdateBookRequest`：客户端输入 DTO，含校验注解
  - `BookResponse`：返回给客户端的 DTO，由 Converter 从领域模型转换
  - `Book`（Entity）：领域模型，仅在 Service/Repository 层流转
  - `BookConverter`：负责 Entity ↔ DTO 的双向转换
- **收益**：接口契约稳定、入参校验集中、模型解耦

## 5. 目录结构

```
book-catalog-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/bookcatalog/
│   │   │   ├── BookCatalogApplication.java
│   │   │   ├── controller/
│   │   │   │   └── BookController.java
│   │   │   ├── service/
│   │   │   │   ├── BookService.java
│   │   │   │   └── BookServiceImpl.java
│   │   │   ├── repository/
│   │   │   │   └── BookRepository.java
│   │   │   ├── model/
│   │   │   │   └── Book.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateBookRequest.java
│   │   │   │   ├── UpdateBookRequest.java
│   │   │   │   └── BookResponse.java
│   │   │   ├── converter/
│   │   │   │   └── BookConverter.java
│   │   │   ├── exception/
│   │   │   │   ├── BookNotFoundException.java
│   │   │   │   ├── IsbnAlreadyExistsException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── common/
│   │   │       └── PageResponse.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── data.sql
│   └── test/
│       └── java/com/example/bookcatalog/
│           ├── controller/
│           │   └── BookControllerTest.java
│           ├── service/
│           │   └── BookServiceImplTest.java
│           ├── repository/
│           │   └── BookRepositoryTest.java
│           └── converter/
│               └── BookConverterTest.java
├── docs/
│   └── initiatives/v1-book-catalog-service/
│       ├── requirements.md
│       ├── spec.md
│       └── plan.md
└── ai-prompts-log.md
```

## 6. 核心数据模型

### book 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| isbn | VARCHAR(32) | NOT NULL, UNIQUE | 国际标准书号 |
| title | VARCHAR(256) | NOT NULL | 书名 |
| author | VARCHAR(128) | NOT NULL | 作者 |
| publisher | VARCHAR(128) | | 出版社 |
| publish_year | INT | | 出版年份 |
| price | DECIMAL(10,2) | | 价格 |
| category | VARCHAR(64) | | 分类 |
| description | TEXT | | 简介 |
| created_time | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT(1) | NOT NULL, DEFAULT 0 | 逻辑删除标识 |

## 7. 接口定义

| 方法 | 路径 | 说明 | 成功码 | 错误码 |
|------|------|------|--------|--------|
| POST | /api/books | 创建图书 | 201 | 400, 409 |
| GET | /api/books/{id} | 查询单本 | 200 | 404 |
| GET | /api/books | 查询列表（分页+筛选） | 200 | — |
| PUT | /api/books/{id} | 更新图书 | 200 | 400, 404, 409 |
| DELETE | /api/books/{id} | 删除图书 | 204 | 404 |

### 请求/响应格式

**POST /api/books — 创建**

Request Body:
```json
{
  "isbn": "978-0-13-468599-1",
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "publisher": "Addison-Wesley",
  "publishYear": 2018,
  "price": 45.99,
  "category": "Programming",
  "description": "Best practices for Java platform"
}
```

Response (201):
```json
{
  "id": 1,
  "isbn": "978-0-13-468599-1",
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "publisher": "Addison-Wesley",
  "publishYear": 2018,
  "price": 45.99,
  "category": "Programming",
  "description": "Best practices for Java platform",
  "createdTime": "2026-08-19T10:00:00",
  "updatedTime": "2026-08-19T10:00:00"
}
```

**GET /api/books — 列表查询**

Query Params: `page`(默认0), `size`(默认10), `title`(模糊), `author`(模糊), `isbn`(精确)

Response (200):
```json
{
  "content": [ ... ],
  "totalElements": 25,
  "totalPages": 3,
  "page": 0,
  "size": 10
}
```

**错误响应格式**

```json
{
  "timestamp": "2026-08-19T10:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "ISBN already exists: 978-0-13-468599-1"
}
```

## 8. 核心流程

<details>
<summary>创建图书流程：</summary>

```mermaid
flowchart TD
    A["客户端 POST /api/books"] --> B["Controller 接收请求"]
    B --> C{"javax.validation 校验"}
    C -- 失败 --> D["返回 400"]
    C -- 通过 --> E["DTO 转 Entity"]
    E --> F["Service 检查 ISBN 唯一性"]
    F --> G{"ISBN 是否已存在"}
    G -- 是 --> H["返回 409"]
    G -- 否 --> I["Repository 保存"]
    I --> J["Entity 转 DTO"]
    J --> K["返回 201 + BookResponse"]
```

</details>

<details>
<summary>更新图书流程：</summary>

```mermaid
flowchart TD
    A["客户端 PUT /api/books/id"] --> B["Controller 接收请求"]
    B --> C["Service 按 ID 查询"]
    C --> D{"图书是否存在"}
    D -- 否 --> E["返回 404"]
    D -- 是 --> F["DTO 转 Entity 字段更新"]
    F --> G{"ISBN 是否变更"}
    G -- 是 --> H{"新 ISBN 是否被占用"}
    H -- 是 --> I["返回 409"]
    H -- 否 --> J["Repository 保存"]
    G -- 否 --> J
    J --> K["Entity 转 DTO"]
    K --> L["返回 200 + BookResponse"]
```

</details>

<details>
<summary>删除图书流程：</summary>

```mermaid
flowchart TD
    A["客户端 DELETE /api/books/id"] --> B["Service 按 ID 查询"]
    B --> C{"图书是否存在"}
    C -- 否 --> D["返回 404"]
    C -- 是 --> E["标记 deleted 为 true"]
    E --> F["返回 204"]
```

</details>

## 9. 异常处理

| 异常类 | HTTP 状态码 | 触发场景 |
|--------|-------------|----------|
| `BookNotFoundException` | 404 | 按 ID 查不到图书 |
| `IsbnAlreadyExistsException` | 409 | ISBN 唯一性冲突 |
| `MethodArgumentNotValidException` | 400 | 请求参数校验失败（Spring 全局捕获） |
| `HttpMessageNotReadableException` | 400 | 请求体格式错误 |

通过 `@RestControllerAdvice` 的 `GlobalExceptionHandler` 统一处理。

## 10. 事务与幂等

- **事务**：写操作（创建/更新/删除）使用 `@Transactional`；读操作使用 `@Transactional(readOnly = true)`
- **ISBN 唯一**：数据库层 UNIQUE 约束兜底 + Service 层预检查双重保障
- **并发冲突**：依赖数据库唯一约束抛出异常，由 GlobalExceptionHandler 捕获转为 409
- **逻辑删除**：所有查询自动过滤 `deleted = false`（通过 JPA `@Where` 或自定义查询实现）

## 11. 测试策略

| 层次 | 测试类 | 工具 | 覆盖目标 |
|------|--------|------|----------|
| Controller (API 测试) | `BookControllerTest` | MockMvc + @WebMvcTest | 请求路由、参数校验、状态码、响应格式 |
| Service (单元测试) | `BookServiceImplTest` | JUnit 5 + Mockito | 业务逻辑、异常路径、ISBN 唯一性检查 |
| Repository (集成测试) | `BookRepositoryTest` | @DataJpaTest + H2 | 查询方法、分页、筛选、逻辑删除过滤 |
| Converter (单元测试) | `BookConverterTest` | JUnit 5 | DTO ↔ Entity 转换正确性 |

**覆盖率目标**：JaCoCo 配置 line coverage ≥ 80%，通过 Maven 插件在 `verify` 阶段检查。

## 12. 实施阶段

| 阶段 | 内容 | 依赖 |
|------|------|------|
| 1 | 项目骨架：pom.xml、Application、application.yml | 无 |
| 2 | 数据层：Book Entity、BookRepository、data.sql | 阶段 1 |
| 3 | DTO + Converter：Request/Response DTO、BookConverter | 阶段 1 |
| 4 | Service 层：BookService/Impl、异常类、GlobalExceptionHandler | 阶段 2 + 3 |
| 5 | Controller 层：BookController、PageResponse | 阶段 4 |
| 6 | 测试：全部测试类 + JaCoCo 配置 | 阶段 5 |
| 7 | 验证：编译 + 测试 + 覆盖率检查 | 阶段 6 |

## 13. 风险点

| # | 风险 | 应对 |
|---|------|------|
| R-1 | H2 并发写入时唯一约束行为与生产数据库差异 | 依赖标准 SQL UNIQUE 约束，行为一致 |
| R-2 | Spring Boot 2.x + JDK 8 下部分新 API 不可用 | 不使用 var、record、switch 表达式等高版本特性 |
| R-3 | JaCoCo 覆盖率统计可能包含 DTO/Config 等低价值类 | 配置排除规则，仅统计核心业务代码 |
