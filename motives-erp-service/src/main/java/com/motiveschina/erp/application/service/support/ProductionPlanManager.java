package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 生产计划管理器
 * <p>
 * 负责在订单执行计划生效后自动生成对应的排产申请。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionPlanManager {

    private final ProductionPlanRepository productionPlanRepository;

    /**
     * 为订单执行计划生成排产申请
     * <p>
     * 为执行计划下的每个订单生成对应的生产计划。
     *
     * @param order 销售订单
     */
    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }



    }


}
