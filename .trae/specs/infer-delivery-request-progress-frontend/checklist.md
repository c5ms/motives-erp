# Checklist

- [x] DeliveryRequestDetail.vue 引入 ShipmentProgress 和 CustomsProgress 枚举
- [x] DeliveryRequestDetail.vue computed 属性判断是否需要出运
- [x] DeliveryRequestDetail.vue computed 属性判断是否需要报关
- [x] DeliveryRequestDetail.vue 出运信息区域 v-if 条件渲染
- [x] DeliveryRequestDetail.vue 报关信息区域 v-if 条件渲染
- [x] DeliveryRequestDetail.vue 需要出运时出运字段必填标记
- [x] DeliveryRequestDetail.vue 需要报关时报关方向必填校验
- [x] DeliveryRequestMgr.vue 报关模式列已删除
- [x] DeliveryRequestMgr.vue 物流状态列保留
- [x] DeliveryRequestMgr.vue 报关状态列保留
- [x] DeliveryRequestCreate.vue 报关方向字段已删除
- [x] DeliveryRequestHeroHeader.vue 引入 CustomsProgress 枚举
- [x] DeliveryRequestHeroHeader.vue computed 属性判断报关状态
- [x] DeliveryRequestHeroHeader.vue customsProgress !== NA 显示报关方向
- [x] DeliveryRequestHeroHeader.vue customsProgress === NA 显示"不需要报关"
- [x] 无硬编码字符串 'NA'，使用枚举 .name 属性
- [x] 前端类型检查通过 (`npm run typecheck`)