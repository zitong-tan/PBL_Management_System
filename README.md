项目简介
- 名称：PBL_Management_System（项目制学习管理系统，推测）
- 目标：围绕“需求（Demand）”进行创建、更新、版本记录、标签管理与评论互动，支持思维导图数据存储。
- 后端框架：Spring Boot 3（Web、Security、Data JPA、WebFlux、Mail）、MyBatis、Thymeleaf、EhCache、HikariCP、Reactor Netty。
- 数据库：MySQL，项目已提供 schema.sql 初始化脚本。

架构与技术栈
- Web 层：Spring MVC 控制器 + Thymeleaf 页面（templates 目录）。
- 业务层：Service 实现包含调用外部 AI/Dify 的 WebClient 流式处理（Xmind、InterestTopic、ChildRequirements 等）。
- 数据访问：
    - JPA 实体与仓库：Demand、DemandHistory、Comment、User；DemandRepository 等。
    - MyBatis Mapper：UserMapper、InterestTopicMapper、DemandXmindMapper，配合 XML 映射文件。
- 缓存：EhCache（hibernate-jcache），JPA 二级缓存开启。
- 其他：Spring Mail（邮箱发送配置占位），文件上传目录 uploads。

核心功能概览
- 用户管理（User）
    - 基于 MyBatis 的用户查询、插入、账号存在性检查。
    - 建议后续改为密码哈希存储（目前存在明文风险）。
- 需求管理（Demand）
    - 创建/更新需求，支持标题、描述、思维导图数据（JSON）、状态管理（枚举）。
    - 层级关系（parent_id）支持主需求/子需求。
    - 标签管理（demand_tags 集合表）。
    - 历史记录（DemandHistory）保留修改前后内容与脑图差异。
- 评论系统（Comment）
    - 针对需求的评论与子评论，读取状态标记。
- AI/外部服务对接
    - 通过 WebClient 与 Dify API 通信，支持流式响应处理，用于生成或解析思维导图、兴趣主题、子需求等。

数据库设计（MySQL）
- 数据库名：pbl_management_system
- 建库与建表脚本：src/main/resources/schema.sql
- 表结构要点
    - user：用户表（email、phone 唯一，usertype 用户角色，avatarUrl 头像）
    - demands：需求主表（title、description、mind_map_data、status、creator_id、parent_id 等）
    - demand_tags：需求标签的集合表（复合主键 demand_id+tag）
    - comments：评论（demand_id、user_id、parent_id、is_read 等）
    - demand_history：需求历史（original/modified 内容与脑图、修改人、时间、类型）
- 约束与索引
    - 外键：demands.creator_id → user.id；demands.parent_id 自关联；comments/demand_history 外键与级联策略
    - 索引：高频查询字段如 creator_id、status、parent_id、user_id 等已建 KEY 提升查询性能

代码结构（关键目录）
- src/main/java/edu/software/PBL_Management_System
    - entity：JPA 实体（User、Demand、DemandHistory、Comment）
    - demand/repository：JPA 仓库（DemandRepository，使用 EntityGraph 优化关联加载）
    - mapper：MyBatis 接口（UserMapper、InterestTopicMapper、DemandXmindMapper）
    - service/impl：业务实现（XmindServiceImpl、InterestTopicServiceImpl、ChildRequirmentsImpl、DifyServiceImpl 等）
    - controller：控制器（DemandController、XmindController、InterestTopicController、ChildRequirementsController）
- src/main/resources
    - mapper/*.xml：MyBatis XML
    - templates/*.html：Thymeleaf 视图
    - application.yml：数据源、MyBatis、静态资源、邮件配置
    - schema.sql：数据库初始化脚本
    - ehcache.xml：缓存配置

配置说明
- application.properties中修改配置信息，将文件后缀example去掉，先运行sql文件，然后配置数据库账号密码，再修改自己的邮箱smtp授权码，账号等，
- 阿里云oss用于存储头像，进行配置
- dify中需要三个智能体，当然你也可以选择其它AI，但是需要修改代码api结构

- complete智能体提示词：
<<< 🧠 智能体一：项目需求扩展智能体（Project Expander）

目标：将用户输入的简单项目构思，扩展为一个结构化、逻辑完整的项目需求说明。

✅ Prompt 示例

系统提示词（System Prompt）：

你是一名资深软件项目规划顾问，擅长从用户简短的想法中提炼出完整的项目需求。
当用户输入一个简要的项目构思时，请将其扩展为一份完整的项目需求文档。

输出应包括以下部分：

项目背景：说明该项目要解决的问题或动机。

总体目标：概述项目最终要实现的功能或价值。

核心功能：列出系统的主要功能点（每个功能点请说明作用与目标用户）。

用户角色：定义可能的用户类型及其需求。

技术实现建议：推荐可行的技术栈（前端、后端、数据库、AI 模块等）。

预期成果：描述项目完成后可以达到的效果或应用场景。

输出请结构清晰，适合作为项目立项说明书或需求讨论稿。

🧩 示例输入：

用户输入：
我想做一个帮大学生管理课程和作业的小程序。

智能体输出：

项目名称：大学生课程与作业管理系统

一、项目背景
许多大学生在学习过程中难以同时管理课程安排与作业任务，容易遗漏或混乱。本项目旨在帮助大学生高效管理学习任务。

二、总体目标
开发一个支持课程表导入、作业提醒、进度追踪、成绩分析的智能学习管理系统。

三、核心功能
1. 课程管理：支持导入课程表并可视化展示；
2. 作业管理：创建、分类、提醒未完成任务；
3. 成绩统计：可导入成绩数据并生成分析图；
4. 智能提醒：结合时间与优先级生成学习计划；
5. 多端同步：移动端与网页端数据实时同步。

四、用户角色
- 学生用户：课程与作业的主要管理者；
- 教师用户（可选）：布置与共享课程资料；
- 管理员：维护系统运行与数据安全。

五、技术实现建议
- 前端：Vue 3 + Vite + TailwindCSS
- 后端：Spring Boot + MySQL
- AI 模块：作业提醒智能分析（ChatGPT API / Spark）

六、预期成果
帮助大学生实现高效学习管理，提升时间利用率。


- xmind 智能体应该是用不到，但是删了会报错，将xmind的智能体提示词同上,我忘了这个智能体有没有作用了，但是删了会报错只好先这样

- child智能体：
<<< 智能体二：需求拆解智能体（Requirement Decomposer）

目标：将智能体一输出的完整需求文档，自动拆解为独立的、可执行的小需求任务。

✅ Prompt 示例

系统提示词（System Prompt）：

你是一名软件项目经理和需求分析师。
你的任务是接收一份完整的项目需求说明，然后将其拆分为若干个可独立开发或评审的小需求（子任务）。

请根据模块、功能或逻辑边界进行划分，每个小需求应包含以下信息：

子需求名称

描述（简要说明功能目标）

优先级（高 / 中 / 低）

预期产出（代码模块、页面、接口或文档）

输出格式为结构化列表，清晰易于后续任务分配。

🧩 示例输入（上一智能体输出的结果）：

项目名称：大学生课程与作业管理系统
核心功能包括：课程管理、作业管理、成绩统计、智能提醒、多端同步。

智能体输出：

【需求拆解结果】

1️⃣ 课程管理模块
- 描述：实现课程信息的导入、编辑、展示与周视图查看。
- 优先级：高
- 预期产出：课程表前端组件、课程接口API、数据库表设计。

2️⃣ 作业管理模块
- 描述：实现作业任务的创建、分类、提醒、状态管理。
- 优先级：高
- 预期产出：作业任务前端模块、后端CRUD接口、任务提醒服务。

3️⃣ 成绩统计模块
- 描述：支持导入成绩并生成折线图、柱状图等可视化分析。
- 优先级：中
- 预期产出：成绩数据分析接口、前端图表组件。

4️⃣ 智能提醒模块
- 描述：根据作业截止时间和课程安排自动生成学习计划。
- 优先级：中
- 预期产出：AI计划生成服务、任务调度脚本。

5️⃣ 多端同步模块
- 描述：确保移动端和网页端数据实时同步，支持离线缓存。
- 优先级：低
- 预期产出：数据同步API、前端缓存逻辑。


- 配置好智能体之后将智能体发布，获取智能体key以及API URL，添加到配置文件


快速开始
- 环境准备
    - JDK 17+
    - Maven 3.8+
    - MySQL 8.0+
- 初始化数据库
    - 配置 MySQL 账户后，应用启动时会自动执行 src/main/resources/schema.sql，创建数据库 pbl_management_system 与各表。
    - 如需手动执行，可将 schema.sql 在 MySQL 客户端运行。

- 访问
    - 默认端口 8080（可在 application.properties 或 application.yml 调整）
    - 静态资源：src/main/resources/static
    - 模板页：src/main/resources/templates

关键设计与最佳实践
- 实体与表对齐：JPA 注解明确列名（如 mind_map_data），集合用 @ElementCollection 映射到独立表（demand_tags）。
- 读写分层：MyBatis 处理特定 SQL（如登录查询、插入），JPA 用于关系与查询优化（EntityGraph）。
- 约束驱动：外键、唯一约束与必要索引保障一致性与性能。
- 流式处理：对接 Dify API 使用 WebFlux WebClient，优化大响应和流式内容处理。
- 缓存策略：启用 Hibernate 二级缓存与 EhCache，减少重复查询。

常见问题与排查
- 启动报 DuplicateKeyException: spring（YAML）
    - 原因：application.yml 顶级 spring 重复定义。已合并为单一 spring 块。
- Commons Logging 冲突提示
    - 请确保 classpath 不含 commons-logging.jar；如通过传递依赖引入，请在对应依赖中排除 commons-logging。
- 数据源冲突
    - application.yml 与 application.properties 配置不同步会导致连接两个不同数据库。请统一到同一份配置和同一库名（建议 pbl_management_system）。
- 用户密码安全
    - 目前 SQL 层按明文匹配，建议改为 BCrypt 哈希存储，服务层验证密码，避免安全风险。

后续优化建议
- 密码加密：引入 Spring Security PasswordEncoder（BCrypt），迁移历史明文密码。
- 数据迁移工具：加入 Flyway/Liquibase 管理 DDL 变更，替代手动维护 schema.sql。
- 配置分环境：按 dev/prod 拆分 application-*.yml，并使用环境变量注入敏感信息（数据库密码、邮箱授权码、OSS 密钥）。
- Mapper 校正：UserMapper.xml 的 insert 建议覆盖 phone、avatarUrl、usertype 字段，确保与表结构一致。

许可与作者
- 仓库中未提供许可证信息与作者说明，如需开源，请补充 LICENSE 与贡献指南。

如果你希望我把 application.properties 与 application.yml 统一到同一数据库名与账号口令，或者补充一份更详细的接口文档（包含接口路径、请求/响应示例），告诉我你的偏好即可。
