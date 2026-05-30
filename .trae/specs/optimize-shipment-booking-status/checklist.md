# Checklist

- [x] 状态枚举已更新：DRAFT、PENDING、WAREHOUSE_ARRANGING、WAREHOUSED、COMPLETED
- [x] 业务申请订舱后状态为 PENDING
- [x] 船务安排进仓后状态为 WAREHOUSE_ARRANGING，物料装箱明细进仓编号已生成
- [x] 船务确认进仓后状态为 WAREHOUSED
- [x] 船务标记完成后状态为 COMPLETED
- [x] COMPLETED 状态可撤销回退到 WAREHOUSED
- [x] WAREHOUSED 状态可撤销回退到 WAREHOUSE_ARRANGING
- [x] WAREHOUSE_ARRANGING 状态可撤销回退到 PENDING
- [x] 船务可在 PENDING/WAREHOUSE_ARRANGING/WAREHOUSED 状态编辑主信息
- [x] 前端状态枚举已同步更新
- [x] 前端按钮显示逻辑已调整
- [x] 后端编译通过
- [x] 前端类型检查通过（本次修改相关文件无错误）