# Checklist

- [x] DeliveryRequestService.java 第481行设置 shipmentProgress = ONGOING 的代码已删除
- [x] DeliveryBookingService.addDeliveryRequests 分配订舱时同步更新批次 shipmentProgress = ONGOING
- [x] DeliveryBookingService.revoke 撤销订舱时回退批次 shipmentProgress = PENDING
- [x] CustomsDeclarationService.revoke 撤销报关生效时回退批次 customsProgress = PENDING
- [x] NA批次不参与状态更新（代码中已过滤）
- [x] 后端测试通过 (`./mvnw test`)