package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.service.DevTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "开发测试接口", description = "开发测试用的临时接口")
@RequiredArgsConstructor
public class DevTestController {

    private final DevTestService devTestService;

    @Operation(summary = "随机满足物料", description = "开发测试用，随机对物料计划中的需求进行满足")
    @PostMapping("devTest.randomFulfill")
    public String randomFulfill(@Parameter(description = "物料计划ID") @RequestParam Long planId) {
        return devTestService.randomFulfill(planId);
    }

    @Operation(summary = "随机排产", description = "开发测试用，随机对生产计划中的需求进行排产")
    @GetMapping("devTest.randomSchedule")
    public String randomSchedule(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        return devTestService.randomSchedule(planId);
    }

    @Operation(summary = "随机报工", description = "开发测试用，随机对生产计划中的需求进行报工")
    @GetMapping("devTest.randomReport")
    public String randomReport(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        return devTestService.randomReport(planId);
    }

    @Operation(summary = "随机出货", description = "开发测试用，随机对出货计划中的需求进行出货")
    @GetMapping("devTest.randomDeliverySchedule")
    public String randomDeliverySchedule(@Parameter(description = "出货计划ID") @RequestParam Long planId) {
        return devTestService.randomDeliverySchedule(planId);
    }

    @Operation(summary = "随机创建大货订单", description = "开发测试用，随机创建大货订单和报价单，用于初始化开发其他订单执行以及计划层的基本数据")
    @GetMapping("devTest.randomCreateSalesOrders")
    public String randomCreateSalesOrders(@Parameter(description = "创建数量") @RequestParam(defaultValue = "5") Integer count) {
        return devTestService.randomCreateSalesOrders(count);
    }

}

