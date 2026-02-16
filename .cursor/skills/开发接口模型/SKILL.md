---
name: 开发接口模型
description: 遵循项目中 Converter 与 DTO/VO 的设计模式。VO 输出基本信息，DTO 输出带关联的信息，关联一律用 VO。
---

# 开发接口模型

## 基本约定

- **VO**：输出基本信息（列表、下拉、作为其他对象的关联展示）。若有嵌套关联，嵌套也是 VO。
- **DTO**：输出带关联的完整信息（详情、编辑回显）。关联一律用 VO，不在 DTO 里嵌套 DTO。
- **Converter**：一实体一 Converter。常用 `toDto(Entity)`/`toDto(Long id)`、`toVo(Entity)`/`toVo(Long id)`。转 DTO 时关联通过其他 Converter 的 `toVo(...)` 得到 VO 再 set 进 DTO。`@Component`，只读可加 `@Transactional(readOnly = true)`。

## 场景与方案

| 场景 | 用类型 | 说明 |
|------|--------|------|
| 列表、下拉、关联展示 | VO | 仅核心业务字段 |
| 详情、编辑回显 | DTO | 主实体字段 + 关联用 id + XxxVo 成对 |
| 实体→输出 | Converter.toDto / toVo | 关联只调 toVo，不嵌套 DTO |

## 典型示例

- DTO 中：`customerId` + `CustomerVo customer`；`completedMaterialId` + `MaterialVo completedMaterial`。禁止 `XxxDto` 作为关联类型。
- Converter：注入其他 XxxConverter，转 DTO 时对关联调用 `xxxConverter.toVo(entity.getXxx())` 填入 DTO。
