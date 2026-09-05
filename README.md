# Wareflow - 仓库管理系统

## 项目介绍

独立开发的完整仓库管理系统（WMS），覆盖基础数据、商品管理、入库、出库、库存、盘点、用户权限等完整业务流程。系统采用前后端分离架构，后端基于 Spring Boot + MyBatis Plus，前端基于 Vue 3 + Element Plus，数据库使用 MySQL。

## 技术栈

### 后端
- **语言**：Java 21
- **框架**：Spring Boot 3.2.6
- **ORM**：MyBatis Plus 3.5.7（含代码生成器）
- **数据库**：MySQL
- **其他**：Lombok、SpringDoc OpenAPI 2.5.0、Freemarker

### 前端
- **框架**：Vue 3.5
- **构建工具**：Vite 7
- **UI 组件库**：Element Plus 2.12
- **路由**：Vue Router 4.6
- **状态管理**：Vuex 4.1
- **HTTP 客户端**：Axios 1.13
- **图表**：ECharts 6.0
- **时间处理**：Day.js

## 功能模块

| 模块 | 说明 |
|------|------|
| 基础数据 | 仓库管理、货位管理、货主管理 |
| 商品管理 | 商品列表、商品分类 |
| 入库管理 | 入库单创建、入库审核、入库统计 |
| 出库管理 | 出库单创建、出库审核、出库统计 |
| 库存管理 | 库存查询、库存预警、库存流水（完整变动历史可追溯） |
| 盘点管理 | 创建盘点单→自动生成明细→录入实际库存→自动计算盘盈盘亏→审核→自动调库存 |
| 系统管理 | 用户管理、角色管理、基于拦截器的权限控制 |
| 数据看板 | ECharts 可视化看板（库存概览、出入库趋势、仓库使用率等） |

## 核心亮点

### 1. 盘点全流程
完整的盘点业务流程，状态流转：待盘点 → 盘点中 → 已完成
- 创建盘点单时自动生成盘点明细
- 录入实际库存后自动计算盘盈/盘亏数量
- 审核通过后自动调整库存，保证账实一致

### 2. 事务管理
使用 `@Transactional` 保证多表操作的数据一致性，如盘点审核时同时更新库存记录和库存流水。

### 3. 权限控制
基于拦截器（`RoleAuthorizationInterceptor`）实现角色权限控制，支持仓库管理员、库管员、业务人员三种角色，不同角色可见不同仓库数据与操作权限。

### 4. 数据库设计
- 19 张数据库表，满足第三范式（3NF）
- 包含完整的 ER 图、模块图、MVC 架构图
- 库存流水表记录每一次库存变动，可追溯

### 5. 代码生成器
使用 MyBatis Plus 代码生成器提升开发效率，自动生成 Entity、Mapper、Service、Controller 基础代码。

## 项目结构

```
wareflow/
├── backend/                    # 后端（Spring Boot）
│   ├── src/main/java/com/wareflow/
│   │   ├── controller/         # 控制器层（17个）
│   │   ├── service/            # 服务层（接口 + 实现）
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 实体类（19个）
│   │   ├── config/             # 配置类（CORS、拦截器、MyBatis Plus）
│   │   ├── common/             # 公共类
│   │   └── exception/          # 异常处理
│   ├── src/main/resources/
│   │   ├── mapper/             # MyBatis XML映射文件
│   │   └── application.yml     # 应用配置
│   └── pom.xml
├── vue-web/                    # 前端（Vue 3）
│   ├── src/
│   │   ├── api/                # API接口封装
│   │   ├── views/              # 页面组件（17个）
│   │   ├── router/             # 路由配置
│   │   ├── store/              # Vuex状态管理
│   │   └── utils/              # 工具函数
│   └── package.json
└── README.md
```

## 快速开始

### 环境要求
- JDK 21+
- Node.js 16+
- MySQL 5.7+ / 8.0+
- Maven 3.6+

### 后端启动
1. 创建数据库，执行 `backend/src/sql/table.txt` 初始化表结构
2. 修改 `backend/src/main/resources/application.yml` 中的数据库连接配置
3. 进入 backend 目录，执行：
   ```bash
   mvn spring-boot:run
   ```
4. 后端服务启动在 `http://localhost:8080`

### 前端启动
1. 进入 vue-web 目录，安装依赖：
   ```bash
   npm install
   ```
2. 启动开发服务器：
   ```bash
   npm run dev
   ```
3. 浏览器访问 `http://localhost:5173`

## 技术统计

- 后端：17 个 Controller、14 个 Service 接口及实现、15 个 Mapper、19 个 Entity
- 前端：17 个管理页面
- 数据库：19 张表，满足第三范式

## 开发者

覃文宇 - 独立开发
