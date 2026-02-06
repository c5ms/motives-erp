---
name: write-converter-dto
description: 总结并遵循项目中 Converter 与 DTO/VO 的设计模式。VO 用于输出基本信息，DTO 用于输出带有关联关系的信息，关联对象一律以 VO 形式输出。
---

# Converter 与 DTO/VO 设计模式

## 何时使用此技能

- 用户要求编写或新增 **Converter**、**DTO**、**VO** 时
- 用户询问应用层模型转换、关联对象用 DTO 还是 VO、或 DTO/VO 设计规范时
- 新增接口需要定义输出模型（详情/列表/下拉）或做实体与 DTO/VO 转换时

---

## 核心约定

| 类型 | 用途 | 关联对象形式 |
|------|------|--------------|
| **VO** | 输出**基本信息**（列表、下拉、作为其他对象的关联展示） | 若有嵌套关联，嵌套对象也是 **VO** |
| **DTO** | 输出**带持有对象关联关系的信息**（详情、编辑回显等） | 持有对象一律用 **VO**，不在 DTO 里嵌套 DTO |

**规则**：DTO 中关联对象只用 VO，不用 DTO。VO 中若有关联，也用 VO。

---

## VO（View Object）

- **职责**：承载单实体的「简要/基本信息」，供展示或作为关联引用。
- **字段**：以该实体核心业务字段为主，一般不包含 `version`、`createAt`、`updateAt` 等审计字段（按需可少量包含）。
- **关联**：若需要展示关联方，字段类型为 `XxxVo`（如 `CustomerVo customer`、`SupplierVo supplier`）。

**示例**：`MaterialDevApplyVo` 仅含 id、no、category、customer、description、styleNo、requiredDeliveryDate、status、remark，用于「需求展示」等场景。

---

## DTO（Data Transfer Object）

- **职责**：承载「主实体 + 关联对象」的完整输出，用于详情、编辑回显等。
- **字段**：
  - 主实体完整字段：含 `id`、`version`、时间戳等。
  - 关联采用 **ID + Vo** 成对：如 `customerId` + `CustomerVo customer`，`completedMaterialId` + `MaterialVo completedMaterial`。
- **禁止**：在 DTO 中嵌套 `XxxDto` 作为关联对象；关联对象只能是 `XxxVo`。

**示例**：`MaterialDevRequestDto` 含 `applyId` + `MaterialDevApplyVo applyVo`，`customerId` + `CustomerVo customer`，`completedMaterialId` + `MaterialVo completedMaterial`。

---

## Converter

- **对应关系**：一个 Converter 对应一个主实体（或聚合根），负责该实体到 DTO/VO 的转换。
- **常用方法**：
  - `toDto(Entity entity)` / `toDto(Long id)`（返回 `Optional<XxxDto>` 时按项目惯例）。
  - `toVo(Entity entity)` / `toVo(Long id)`（返回 `Optional<XxxVo>` 时按项目惯例）。
- **关联转换**：
  - 转 DTO 时，关联对象通过注入或获取其他 `XxxConverter`，调用其 `toVo(...)` 得到 `XxxVo`，再 set 进 DTO。
  - 转 VO 时，若 VO 内有关联字段，同样用其他 Converter 的 `toVo(...)` 得到 `XxxVo` 填入。
- **实现要点**：`@Component`，只读操作用 `@Transactional(readOnly = true)`；依赖其他 Converter 用 `@RequiredArgsConstructor` 注入或按项目方式（如 `SpringUtil.getBean`）获取。

---

## 设计检查清单

编写或评审 Converter/DTO/VO 时：

- [ ] VO 只包含基本信息，无冗长审计字段（或仅必要字段）。
- [ ] DTO 用于「主实体 + 关联」的完整输出；关联一律为 `XxxVo`，无 `XxxDto` 嵌套。
- [ ] 关联在 DTO 中成对出现：`xxxId` + `XxxVo xxx`（如 `customerId` + `customer`）。
- [ ] Converter 中关联对象只调用其他 Converter 的 `toVo(...)` 得到 VO，再写入 DTO 或 VO。
- [ ] 同一实体既有 DTO 又有 VO 时，Converter 同时提供 `toDto` 与 `toVo`，且 `toDto` 内嵌的关联均为 Vo。
