# Book Catalog Service 任务拆分

## 任务列表

### T001 项目骨架搭建

- 范围：创建 pom.xml（Spring Boot 2.7.x parent、依赖：spring-boot-starter-web、spring-boot-starter-data-jpa、h2、spring-boot-starter-validation、spring-boot-starter-test、lombok）、BookCatalogApplication.java、application.yml（H2 配置、JPA 配置、server.port）
- 依赖：无
- 验收标准：
  - pom.xml 包含所有必要依赖，JDK 1.8 编译
  - Application 类可启动
  - application.yml 配置 H2 内嵌数据库、JPA ddl-auto=update、显示 SQL
- 验证方式：`mvn compile` 成功
- 风险/待确认：无

### T002 数据层 — Book Entity + BookRepository

- 范围：创建 Book.java（JPA Entity，含所有字段映射、@Where(clause="deleted=0")）、BookRepository.java（继承 JpaRepository，自定义 findByIsbn、按 title/author/isbn 分页查询方法）
- 依赖：T001
- 验收标准：
  - Book Entity 字段与 plan.md 数据模型一致
  - BookRepository 提供 findByIsbn、按条件分页查询方法
  - @Where 注解过滤逻辑删除记录
- 验证方式：`mvn compile` 成功
- 风险/待确认：无

### T003 DTO + Converter

- 范围：创建 CreateBookRequest.java、UpdateBookRequest.java（含 javax.validation 校验注解）、BookResponse.java、BookConverter.java（Entity ↔ DTO 双向转换）
- 依赖：T001
- 验收标准：
  - CreateBookRequest 必填校验：isbn 非空、title 非空、author 非空；price 非负
  - BookResponse 包含所有对外暴露字段
  - BookConverter 正确完成 Entity ↔ DTO 转换
- 验证方式：`mvn compile` 成功
- 风险/待确认：无

### T004 异常类 + 全局异常处理

- 范围：创建 BookNotFoundException、IsbnAlreadyExistsException、GlobalExceptionHandler（@RestControllerAdvice，处理自定义异常 + MethodArgumentNotValidException + HttpMessageNotReadableException）
- 依赖：T001
- 验收标准：
  - BookNotFoundException → 404
  - IsbnAlreadyExistsException → 409
  - 参数校验异常 → 400
  - 错误响应格式统一（timestamp、status、error、message）
- 验证方式：`mvn compile` 成功
- 风险/待确认：无

### T005 Service 层

- 范围：创建 BookService.java（接口）、BookServiceImpl.java（实现），包含 createBook、getBookById、listBooks、updateBook、deleteBook 方法；ISBN 唯一性检查；逻辑删除
- 依赖：T002、T003、T004
- 验收标准：
  - 创建时检查 ISBN 唯一性，重复抛 IsbnAlreadyExistsException
  - 查询不存在时抛 BookNotFoundException
  - 列表查询支持分页 + 条件筛选 + 按创建时间倒序
  - 更新时 ISBN 变更需检查唯一性
  - 删除为逻辑删除
  - 写操作 @Transactional，读操作 @Transactional(readOnly=true)
- 验证方式：`mvn compile` 成功
- 风险/待确认：无

### T006 Controller 层 + PageResponse

- 范围：创建 BookController.java（REST 端点）、PageResponse.java（通用分页响应包装）
- 依赖：T005
- 验收标准：
  - POST /api/books → 201
  - GET /api/books/{id} → 200 / 404
  - GET /api/books → 200（分页 + 筛选）
  - PUT /api/books/{id} → 200 / 404 / 409
  - DELETE /api/books/{id} → 204 / 404
  - RequestBody 配合 @Valid
- 验证方式：`mvn compile` 成功
- 风险/待确认：无

### T007 单元测试 — BookConverterTest

- 范围：测试 BookConverter 的 toEntity、toResponse 方法
- 依赖：T003
- 验收标准：
  - 覆盖所有字段正确映射
  - 覆盖 null 可选字段场景
- 验证方式：`mvn test -Dtest=BookConverterTest` 通过
- 风险/待确认：无

### T008 单元测试 — BookServiceImplTest

- 范围：Mock BookRepository，测试 BookServiceImpl 全部方法
- 依赖：T005
- 验收标准：
  - 创建成功 / ISBN 重复异常
  - 查询存在 / 不存在异常
  - 列表分页 + 筛选
  - 更新成功 / 不存在异常 / ISBN 冲突
  - 删除成功 / 不存在异常
- 验证方式：`mvn test -Dtest=BookServiceImplTest` 通过
- 风险/待确认：无

### T009 集成测试 — BookRepositoryTest

- 范围：@DataJpaTest + H2，测试 Repository 查询方法
- 依赖：T002
- 验收标准：
  - findByIsbn 正确返回
  - 分页查询 + 条件筛选正确
  - 逻辑删除记录被过滤
- 验证方式：`mvn test -Dtest=BookRepositoryTest` 通过
- 风险/待确认：无

### T010 API 测试 — BookControllerTest

- 范围：@WebMvcTest + MockMvc，测试全部 API 端点
- 依赖：T006
- 验收标准：
  - 覆盖所有 5 个端点的成功和失败路径
  - 验证状态码、响应格式、参数校验
  - 覆盖边界情况：空 ISBN、负价格、空请求体
- 验证方式：`mvn test -Dtest=BookControllerTest` 通过
- 风险/待确认：无

### T011 JaCoCo 覆盖率配置 + 全量验证

- 范围：pom.xml 添加 JaCoCo 插件（排除 DTO/Config/Application 类），运行全量测试 + 覆盖率检查
- 依赖：T007 ~ T010
- 验收标准：
  - `mvn verify` 全部通过
  - 核心业务代码（Service、Controller、Repository、Converter）line coverage ≥ 80%
- 验证方式：`mvn verify` 成功 + 覆盖率报告
- 风险/待确认：无

### T012 AI Prompts 日志

- 范围：创建 ai-prompts-log.md，记录整个开发过程中使用的 AI prompts、skills 和 AI 交互内容
- 依赖：T011
- 验收标准：
  - 记录每个阶段使用的 skill 名称和 prompt 内容
  - 包含 AI 工具在开发中的角色说明
- 验证方式：文档内容完整
- 风险/待确认：无
