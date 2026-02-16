package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.query.BulkOrderQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItemRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkOrderService {

    private final BulkBomRepository bulkBomRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkQuotationRepository bulkQuotationRepository;
    private final BulkOrderItemRepository bulkOrderItemRepository;

    private final ProductionManager productionManager;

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
        bulkOrder.setColor(dto.getColor());
        bulkOrder.setSeason(dto.getSeason());
        bulkOrder.setIncoterms(dto.getIncoterms());
        bulkOrder.setPaymentMethod(dto.getPaymentMethod());
        bulkOrder.setMainFabric(dto.getMainFabric());
        bulkOrder.setMainComposition(dto.getMainComposition());
        bulkOrder.setFactory(dto.getFactoryId() != null ? factoryRepository.findById(dto.getFactoryId()).orElse(null) : null);
        bulkOrder.setRemark(dto.getRemark());
        //新创建的订单初始化的属性
        if (bulkOrder.isNew()) {
            bulkOrder.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_ORDER));
            bulkOrder.setStatus(BulkOrderStatus.DRAFT);
            bulkOrder.setQuotationStatus(CompleteStatus.PENDING);
            bulkOrder.setBudgetStatus(CompleteStatus.PENDING);
            bulkOrder.setScheduleStatus(CompleteStatus.PENDING);
            //复制订单时item同步(样品不同步)
            if (dto.getItems() != null && !dto.getItems().isEmpty()) {
                for (BulkOrderDto.BulkOrderItemDto dt : dto.getItems()) {
                    if (Boolean.TRUE.equals(dt.getIsSample())) continue;
                    var item = bulkOrder.createNewItem();
                    item.setIsSample(false);
                    item.setSize(dt.getSize());
                    item.setOriginalQuantity(dt.getOriginalQuantity());
                    item.setCuttingQuantity(dt.getCuttingQuantity());
                    item.setRemark(dt.getRemark());
                    item.setIsCharge(Boolean.TRUE);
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

        bulkOrder.tidyState();
        return bulkOrderRepository.save(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);
        AssertionUtils.must(bulkOrder.getStatus() == BulkOrderStatus.DRAFT, "只有草稿状态可删除");
        bulkOrderRepository.delete(bulkOrder);
    }

    @Transactional(readOnly = true)
    public Page<BulkOrder> query(BulkOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.like(root.get("styleNo"), "%" + query.getStyleNo() + "%"))
            .and(StringUtils.isNotBlank(query.getCustomerOrderNo()), (root, q, b) -> b.like(root.get("customerOrderNo"), "%" + query.getCustomerOrderNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
        return bulkOrderRepository.findAll(spec, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkOrder submit(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);
        bulkOrder.submit();
        productionManager.planFor(bulkOrder);
        bulkOrderRepository.save(bulkOrder);
        return bulkOrder;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkOrderItem> saveItems(Long orderId, List<BulkOrderDto.BulkOrderItemDto> itemDtos) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        var saved = new ArrayList<BulkOrderItem>();

        for (BulkOrderDto.BulkOrderItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(bulkOrder::findItem)
                .orElseGet(bulkOrder::createNewItem);

            item.setIsSample(Boolean.TRUE.equals(dto.getIsSample()));
            item.setSize(dto.getSize());
            item.setOriginalQuantity(dto.getOriginalQuantity());
            item.setRemark(dto.getRemark());
            if (Boolean.TRUE.equals(dto.getIsSample())) {
                item.setName(dto.getName());
                item.setDeliveryTime(dto.getDeliveryTime());
                item.setIsCharge(dto.getIsCharge() == null ? Boolean.FALSE : dto.getIsCharge());
                item.setCuttingQuantity(0);
                item.setTotalQuantity(dto.getOriginalQuantity());
            } else {
                item.setCuttingQuantity(dto.getCuttingQuantity());
                item.setIsCharge(Boolean.TRUE);
                item.calculateQuantityAndRate();
            }

            saved.add(item);
            bulkOrderItemRepository.save(item);
        }

        adjustPlan(bulkOrder);
        bulkOrder.tidyState();
        bulkOrderRepository.save(bulkOrder);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        bulkOrder.removeItems(itemIds);
        bulkOrder.tidyState();
        bulkOrderRepository.save(bulkOrder);
        adjustPlan(bulkOrder);
    }


    private void adjustPlan(BulkOrder bulkOrder) {
        if (bulkOrder.isNew()) {
            return;
        }

        if (bulkOrder.getScheduleStatus() != CompleteStatus.PENDING) {
            log.info("订单已申请排产，订单明细变更后自动重新申请排产：{}", bulkOrder.getId());
            productionManager.planFor(bulkOrder);
        }

        Optional.ofNullable(bulkOrder.getBomId()).map(bulkBomRepository::require).ifPresent(bom -> {
            log.info("订单已有执行计划，订单明细变更后标记物料需求为待处理：{}", bulkOrder.getId());
            bom.tidy();
            bulkBomRepository.save(bom);
        });

    }

}

