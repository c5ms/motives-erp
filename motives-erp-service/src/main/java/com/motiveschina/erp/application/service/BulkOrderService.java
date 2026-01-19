package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderSampleDto;
import com.motiveschina.erp.application.model.query.BulkOrderQuery;
import com.motiveschina.erp.application.service.manager.ProductionPlanManager;
import com.motiveschina.erp.application.service.manager.StyleManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.bulk.order.*;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkOrderService {

    private final BulkPlanRepository bulkPlanRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkQuotationRepository bulkQuotationRepository;
    private final BulkOrderItemRepository bulkOrderItemRepository;

    private final StyleManager styleManager;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public BulkOrder save(BulkOrderDto dto) {
        var bulkOrder = Optional.ofNullable(dto.getId()).map(bulkOrderRepository::require).orElseGet(BulkOrder::new);

        bulkOrder.setCustomer(customerRepository.require(dto.getCustomerId()));
        bulkOrder.setOrderDate(dto.getOrderDate());
        bulkOrder.setStyleNo(dto.getStyleNo());
        bulkOrder.setStyleDescription(dto.getStyleDescription());
        bulkOrder.setCustomerOrderNo(dto.getCustomerOrderNo());
        bulkOrder.setCustomerOrderItemNo(dto.getCustomerOrderItemNo());
        bulkOrder.setUnitPrice(dto.getUnitPrice());
        bulkOrder.setDeliveryDate(dto.getDeliveryDate());
        bulkOrder.setDeliveryAddress(dto.getDeliveryAddress());
        bulkOrder.setImage(dto.getImage());
        bulkOrder.setProductName(dto.getProductName());
        bulkOrder.setCurrency(dto.getCurrency());
        bulkOrder.setUnit(dto.getUnit());
        bulkOrder.setSizes(dto.getSizes());
        bulkOrder.setColors(dto.getColors());
        bulkOrder.setSeason(dto.getSeason());
        bulkOrder.setIncoterms(dto.getIncoterms());
        bulkOrder.setPaymentMethod(dto.getPaymentMethod());
        bulkOrder.setMainFabric(dto.getMainFabric());
        bulkOrder.setRemark(dto.getRemark());
        //新创建的订单初始化的属性
        if (bulkOrder.isNew()) {
            bulkOrder.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER));
            bulkOrder.setStatus(BulkOrderStatus.DRAFT);
            bulkOrder.setQuotationStatus(BulkOrderQuotationStatus.PENDING);
            bulkOrder.setBudgetStatus(BulkOrderBudgetStatus.PENDING);
            bulkOrder.setScheduleStatus(BulkOrderScheduleStatus.PENDING);
            //复制订单时item同步(样品不同步)
            if (!dto.getItems().isEmpty()) {
                for (BulkOrderItemDto dt : dto.getItems()) {
                    var item = bulkOrder.createNewItem();
                    item.setType(BulkOrderItemType.PRODUCT);
                    item.setColor(dt.getColor());
                    item.setColorEn(dt.getColorEn());
                    item.setColorCode(dt.getColorCode());
                    item.setSize(dt.getSize());
                    item.setOriginalQuantity(dt.getOriginalQuantity());
                    item.setCuttingQuantity(dt.getCuttingQuantity());
                    item.setRemark(dt.getRemark());
                    item.setIsCharge(Boolean.TRUE);
                    //计算数量和裁剪率
                    item.calculateQuantityAndRate();
                }
            }
        }
        if (!bulkOrder.isNew()) {
            if (null != dto.getQuotationId()) {
                var quotation = bulkQuotationRepository.require(dto.getQuotationId());
                quotation.findItem(dto.getQuotationItemId()).ifPresent(bulkOrder::applyQuotation);
            }
        }

        Style style = styleManager.registerStyle(bulkOrder.getCustomer(), bulkOrder.getStyleNo());

        bulkOrder.setStyle(style);
        bulkOrder.tidyState();
        return bulkOrderRepository.save(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);
        AssertionUtils.must(bulkOrder.getStatus() == BulkOrderStatus.DRAFT, BulkOrder.INVALID_STATUS);
        bulkOrderRepository.delete(bulkOrder);
    }

    @Transactional(readOnly = true)
    public Page<BulkOrder> query(BulkOrderQuery query, Pageable pageable) {
        var filter = BulkOrderFilter.builder()
            .no(query.getNo())
            .styleNo(query.getStyleNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return bulkOrderRepository.findAll(filter.toSpec(), pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkOrder submit(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);
        bulkOrder.submit();
        productionPlanManager.planFor(bulkOrder);
        bulkOrderRepository.save(bulkOrder);
        return bulkOrder;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkOrderItem> saveItems(Long orderId, List<BulkOrderItemDto> itemDtos) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        var saved = new ArrayList<BulkOrderItem>();

        for (BulkOrderItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(bulkOrder::findItem)
                .orElseGet(bulkOrder::createNewItem);

            item.setType(BulkOrderItemType.PRODUCT);
            item.setColor(dto.getColor());
            item.setColorEn(dto.getColorEn());
            item.setColorCode(dto.getColorCode());
            item.setSize(dto.getSize());
            item.setOriginalQuantity(dto.getOriginalQuantity());
            item.setCuttingQuantity(dto.getCuttingQuantity());
            item.setRemark(dto.getRemark());
            item.setIsCharge(Boolean.TRUE);
            //计算数量和裁剪率
            item.calculateQuantityAndRate();

            saved.add(item);
            bulkOrderItemRepository.save(item);
        }

        // 对执行计划做出调整
        adjustPlan(bulkOrder);

        //更新色码用量汇总
        bulkOrder.tidyState();
        bulkOrderRepository.save(bulkOrder);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        var removed = bulkOrder.removeItems(itemIds);
        bulkOrder.tidyState();
        bulkOrderRepository.save(bulkOrder);

        // 对执行计划做出调整
        adjustPlan(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkOrderItem> saveSamples(Long orderId, List<BulkOrderSampleDto> sampleDtos) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        var saved = new ArrayList<BulkOrderItem>();

        for (BulkOrderSampleDto dto : sampleDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(bulkOrder::findItem)
                .orElseGet(bulkOrder::createNewItem);

            item.setType(BulkOrderItemType.SAMPLE);
            item.setName(dto.getName());
            item.setDeliveryTime(dto.getDeliveryTime());
            item.setRemark(dto.getRemark());
            item.setColor(dto.getColor());
            item.setSize(dto.getSize());
            item.setOriginalQuantity(dto.getOriginalQuantity());
            item.setIsCharge(dto.getIsCharge() == null ? Boolean.FALSE : dto.getIsCharge());
            //样品没有裁剪数量 总数 = 数量
            item.setTotalQuantity(dto.getOriginalQuantity());

            saved.add(item);
            bulkOrderItemRepository.save(item);
        }


        //更新色码用量汇总
        bulkOrder.tidyState();

        // 对执行计划做出调整
        adjustPlan(bulkOrder);

        bulkOrderRepository.save(bulkOrder);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSamples(Long orderId, List<Long> sampleIds) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        var removed = bulkOrder.removeItems(sampleIds);
        //更新色码用量汇总
        bulkOrder.tidyState();
        bulkOrderRepository.save(bulkOrder);

        // 对执行计划做出调整
        adjustPlan(bulkOrder);
    }

    /**
     * 调整执行计划，响应订单明细变更
     * <p>
     * 设计思路：
     * 1. 状态感知处理：
     * - 物料需求已提交（SUBMITTED）：立即重新计算，保证数据实时性
     * - 物料需求未提交：仅标记为待处理（pendingMaterialPlan），等待提交时统一计算
     * <p>
     * 2. 自动重算策略：
     * - 仅对已确认的物料（isReadyForMrp）重新计算
     * - 仅对有效的订单（isEffective）重新计算
     * - 通过 createFor 实现增量更新，自动处理新增/修改/删除的订单项
     * <p>
     * 3. 排产计划联动：
     * - 如果订单已申请排产，订单明细变更后也需要重新排产
     * - 保持订单、物料计划、排产计划的一致性
     *
     * @param bulkOrder 大货订单
     */
    private void adjustPlan(BulkOrder bulkOrder) {
        if (bulkOrder.isNew()) {
            return;
        }

        if (bulkOrder.getScheduleStatus() != BulkOrderScheduleStatus.PENDING) {
            log.info("订单已申请排产，订单明细变更后自动重新申请排产：{}", bulkOrder.getId());
            productionPlanManager.planFor(bulkOrder);
        }

        Optional.ofNullable(bulkOrder.getBulkPlanId()).map(bulkPlanRepository::require).ifPresent(plan -> {
            log.info("订单已有执行计划，订单明细变更后标记物料需求为待处理：{}", bulkOrder.getId());
            plan.pendingMaterialsSubmission();
            plan.tidy();
            bulkPlanRepository.save(plan);
        });

    }

}

