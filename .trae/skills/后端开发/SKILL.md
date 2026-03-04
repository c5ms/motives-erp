---
name: 后端开发
description: 领域模型、应用层（Service/Manager）、接口层（Controller）、接口模型（DTO/VO/Converter）、事务与校验。全栈后端开发时用。
---

# 后端开发

执行后端实体/Service/Controller/DTO 相关任务时，先阅读本 SKILL 的「代码结构」「模式总结」「依赖关系」「场景方案」，再编码；完整可抄示例见「典型示例」。

---

## 1. 代码结构

后端工程 `motives-erp-service`，根包 `com.motiveschina.erp`，结构如下。

- **domain.\***（领域）：按限界上下文分子包，如 `domain.bulk`、`domain.material`、`domain.develop`、`domain.sys`、`domain.inventory`。每块内放实体（Entity）、枚举、**Repository 接口**（继承 `DomainRepository`）。实体与 Repository 同包或就近，如 `BulkOrder` 与 `BulkOrderRepository` 在 `domain.bulk.order`。
- **application.controller**（接口层）：REST 入口，按资源分文件，如 `BulkOrderController`、`SampleUsageController`。路径为 资源名.动作（如 `bulkOrder.save`、`sampleUsage.getById`）。
- **application.service**（应用层）：用例入口，按聚合或资源分文件，如 `BulkOrderService`、`SampleUsageService`。**application.service.manager** 下放跨聚合逻辑，如 `DevelopManager`、`InventoryManager`，仅被 Service 调用。
- **application.converter**：实体 ↔ DTO/VO 转换，如 `BulkOrderConverter`、`MaterialPurchaseContractConverter`。依赖模型类、Hutool BeanUtil、ModelMapper；完成 id→Vo 时**可注入所需 Repository**，不依赖 Service。
- **application.model**：**dto**（入参/出参）、**query**（查询条件）、**vo**（在其他Dto中出现的信息展示）、**command**（部分写操作入参）。与后端接口一一对应。**一个聚合根一个 DTO 类**，聚合根下的子实体（Item、Fee 等）通常作为该 DTO 的**内部类**（`XxxDto.Item`、`XxxDto.Fee`）；**一个聚合根一个 Converter**。
- **application.service.support / application.service.infrastructure**：支撑类、外部调用封装等，被 Service 或 Manager 使用。
- **framework.\***：通用能力（如 `DomainRepository`、`Specifications`、`AssertionUtils`、安全、日志等），被各层引用。

单业务一条线：Controller → Service；Service 负责编排 Repository/Manager、并完成实体 ↔ DTO 转换；领域实体与 Repository 在 domain 下，不依赖 application。

---

## 2. 模式总结

| 模式 | 参考 | 设计要点 |
|------|------|----------|
| **简单模式** | Customer、Factory | 单表聚合根；Service 内 save/delete/submit；状态变更 setStatus；唯一性 findByIdNotEqualAndXxx → AssertionUtils.must。 |
| **高级模式** | MaterialPurchaseContract、BulkOrder | 主从聚合，tidy + addItems/removeItem；save/addItemsFromSchedules/removeItem → tidy → save；submit/review 后调 Manager 再 save。开发阶段 getById 优先普通 findById，不使用 @EntityGraph，联查留给后续查询优化。下游业务先提供 queryAvailableSchedules 供选上游；addItemsFromSchedules 拉明细、removeItem 释放关联、saveClause、delete 释放关联；Manager 签合同/生成文件等。 |

领域：只做 tidy、find、remove、createXxx；不写 submit/canXxx。Repository 继承 DomainRepository；Manager 入参领域对象，Manager 间不互调。

---

## 3. 依赖关系（从入口到最底层）

**方向**：单向、向稳定方向。稳定顺序：领域 ← 应用 ← 接口。同层禁止互依赖（依赖倒置除外）。

| 调用方 | 仅允许调用 | 禁止 |
|--------|------------|------|
| **Controller** | Service | Converter、Repository、Manager、infra；其它 Controller |
| **Service** | Repository、Manager、infra、Converter | Controller；其它 Service |
| **Manager** | Repository、领域实体、infra | Service、Controller、Converter；其它 Manager |
| **Converter** | 模型类（DTO/VO/实体）、BeanUtil、ModelMapper、Repository（仅用于 id→Vo 查库） | Service、Manager |

**核心约定**：Controller 只依赖 Service，入参/出参均为 DTO；实体 ↔ DTO 转换在 Service 内由 Converter 完成。

包：领域 domain.\*；应用 application.service / manager；接口 application.controller；模型 application.model.dto / query / vo。

---

## 3.1 方法顺序约定

Service 内方法按「**写方法优先，读方法其次**」排列：save / delete / submit / saveXxx / removeXxx 等写操作放前，getById / query / search / listXxx 等读操作放后。便于阅读与维护。

---

## 4. 场景方案

### 4.1 通用业务

- **如果要** 按 ID 加载实体 **，就** 用 `repository.require(id)`，禁止 getById 后手动判空。
- **如果要** 判断业务实体 id 是否相同 **，就** 用 `AbstractDomainRoot#hasTheSameId(AbstractDomainRoot)` 或 `hasTheSameId(Long)`，禁止手写 `Objects.equals(id, entity.getId())`。
- **如果要** 做唯一性校验 **，就** `findByIdNotEqualAndXxx(id, value).isEmpty() → AssertionUtils.must`。
- **如果要** 业务校验 **，就** 用 `AssertionUtils.must(condition, "消息")` 或 `BusinessException.of("消息")`。
- **如果要** 写操作 **，就** 加 `@Transactional(rollbackFor = Exception.class)`；只读 **，就** `@Transactional(readOnly = true)`。
- **如果要** 单表保存 **，就** `Optional.ofNullable(dto.getId()).map(repo::require).orElseGet(Entity::new)` → 唯一性 → 设值 → isNew 时设置单号、初始化状态等 → save。
- **如果要** 主从保存 **，就** 主实体同上；子项用 `findItem(id).orElseGet(createItem)` 维护 → tidy → save。
- **如果要** 状态变更（提交/启用/禁用） **，就** require(id) → AssertionUtils.must(status==DRAFT 等) → setStatus(...) → save；不在实体里写 submit 方法。
- **如果要** 跨聚合逻辑 **，就** 抽 Manager，Service 调 Manager 后 save；Manager 入参领域对象。
- **如果要** 分页查询 **，就** `Specifications.query(Entity.class).and(...).getSpec()` → `findAll(spec, pageable)`。
- **如果要** 避免魔法值 **，就** 单号用 `DomainConstants.BIZ_XXX`，状态用枚举比较，精度用 DomainConstants.DECIMAL_*。
- **如果要** 暴露 REST **，就** 路径 资源名。动作；读 GetMapping、写 PostMapping；Service 返回 `Page<Dto>` 或 `List<Dto>`，Controller 用 `PageResult.of(result.getContent(), result.getTotalElements())` 透传（Service 已转 DTO）。
- **如果要** 定义 DTO **，就** 一个聚合根一个 DTO 类；子实体（Item、Fee 等）作为内部类；一个聚合根一个 Converter。
- **如果要** 设计 listAvailable 场景的 Repository 方法（下游业务选择有效的上游单据） **，就** 遵循以下要求：
  - 方法命名：`findAvailableXxxForYxx` 格式，如 `findAvailableOrdersForBudget`、`findAvailableForReceipt`。
  - 状态列表：用 `List` 传入，`IN` 查询，如 `s.status IN :statuses`。
  - Service 无需过滤：Repository 方法一次性查全，过滤逻辑下沉到数据库层。

### 4.2 列表查询

- **目标**：分页/搜索接口仅返回主表字段及关联 id，**不**加载子集合（items/entries 等），减少查询量和序列化。
- **Converter**：提供 `toQueryResult(entity)`，用 `BeanUtil.copyProperties(entity, dto, Fields.items, Fields.entries, ...)` 排除子集合，再用 `fillupId` 填充「实体→id」。
- **Service**：`findAll(spec, pageable).map(converter::toQueryResult)` 或 `.map(converter::toQueryResult)`。
- **注意**：原数据是 **entity**（如 `contract.getSupplier()`），DTO 需要 **id**（如 `supplierId`）→ 在 `enrichIds` 中：`Optional.ofNullable(entity.getSupplier()).map(DomainRoot::getId).orElse(null)`。

### 4.3 详情查看

- **目标**：按 id 查询单条时返回完整 DTO（含子项、关联 Vo）。
- **Converter**：提供 `toDto(entity)`，先调 `toQueryResult`，再调 `enrichDetail` 填充子项及「id→Vo」。
- **Service**：`repository.findById(id).map(converter::toDto)`。
- **注意**：原数据是 **id**（如 `item.getPurchaseId()`），DTO 需要 **Vo**（如 `purchase`）→ 在 `enrichDetail` 中：`Optional.ofNullable(item.getPurchaseId()).flatMap(xxxRepository::findById).map(p -> modelMapper.map(p, XxxVo.class)).orElse(null)`；若需强校验存在则用 `require`。

### 4.4 VO 转换（Converter 实现）

- **工具**：使用 Hutool `BeanUtil.copyProperties(source, targetClass)` 或 `BeanUtil.copyProperties(source, target, ignoreProperties)`；**List 批量转换**用 `BeanUtil.copyToList(sourceList, targetClass)`，**无需** 手写 `.stream().map(converter::toDto).toList()`。
- **listXxx 列表**（供选择/下拉）：Service 内 `entities.stream().map(converter::toDto).toList()`；若 DTO 有 entity→id 需 enrich，则用后者并在 converter.toDto 中完成。
- **实体→id**（原数据是关联 entity，DTO 要 id）：在 `enrichIds` 中 `dto.setXxxId(Optional.ofNullable(entity.getXxx()).map(DomainRoot::getId).orElse(null))`。
- **id→Vo**（原数据是 id 字段，DTO 要展示 Vo）：在 `enrichDetail` 中通过 Repository 查实体，再 `modelMapper.map(entity, XxxVo.class)`；Converter 可注入所需 Repository。
- **子项列表**：无额外 id→Vo 时，直接用 `modelMapper.map(items, ItemDto.class)`；有 id→Vo 时，对每个子项先 `modelMapper.map(item, ItemDto.class)` 再 `setXxx(repository.findById(id).map(e -> modelMapper.map(e, XxxVo.class)).orElse(null))`。

---

## 5. 典型示例

| 模式 | 示例文件 |
|------|----------|
| 简单模式（实体、Repository、Service、Controller、DTO） | 同目录 **`examples/简单模式-基础模块.md`** |
| 高级模式（主从、addItemsFromSchedules、submit+Manager、合同扩展，以 MaterialPurchaseContract 为例） | 同目录 **`examples/高级模式-大货模块.md`** |

需要抄写或对照时再打开对应示例文件。
