# Tasks

- [ ] Task 1: 重命名枚举类文件
  - [ ] SubTask 1.1: 将 `ShipmentGoodType.java` 重命名为 `GoodType.java`
  - [ ] SubTask 1.2: 更新枚举类名称为 `GoodType`

- [ ] Task 2: 更新所有 Java 文件中的引用
  - [ ] SubTask 2.1: 更新所有 import 语句（从 `ShipmentGoodType` 改为 `GoodType`）
  - [ ] SubTask 2.2: 更新所有类型声明和变量引用
  - [ ] SubTask 2.3: 更新所有静态常量引用（如 `ShipmentGoodType.BULK` → `GoodType.BULK`）

- [ ] Task 3: 验证重构结果
  - [ ] SubTask 3.1: 运行 `./mvnw test` 确保所有测试通过
  - [ ] SubTask 3.2: 确认无编译错误

# Task Dependencies
- Task 2 依赖 Task 1 完成
- Task 3 依赖 Task 2 完成