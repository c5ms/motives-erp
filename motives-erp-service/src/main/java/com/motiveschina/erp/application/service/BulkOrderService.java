package com.motiveschina.erp.application.service;

import cn.hutool.core.util.BooleanUtil;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.model.command.BulkOrderChangeStyleCommand;
import com.motiveschina.erp.application.model.command.BulkOrderSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.query.BulkOrderQuery;
import com.motiveschina.erp.application.actions.BulkOrderAction;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.material.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.order.*;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.core.action.ActionManager;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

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
    private final StyleRepository styleRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkQuotationRepository bulkQuotationRepository;
    private final BulkOrderItemRepository bulkOrderItemRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;

    private final ProductionManager productionManager;
    private final BulkOrderConverter bulkOrderConverter;
    private final ActionManager actionManager;

    @Transactional(rollbackFor = Exception.class)
    public BulkOrderDto save(BulkOrderSaveCommand command) {
        var currentUser= ServiceUtils.getCurrentUser();
        var bulkOrder = Optional.ofNullable(command.getId()).map(bulkOrderRepository::require).orElseGet(BulkOrder::new);

        bulkOrder.setCustomer(customerRepository.require(command.getCustomerId()));
        bulkOrder.setStyle(styleRepository.require(command.getStyleId()));
        bulkOrder.setOrderDate(command.getOrderDate());
        bulkOrder.setStyleDescription(bulkOrder.getStyle().getStyleDescription());
        bulkOrder.setPo(command.getPo());
        bulkOrder.setPoItem(command.getPoItem());
        bulkOrder.setUnitPrice(command.getUnitPrice());
        bulkOrder.setDeliveryDate(command.getDeliveryDate());
        bulkOrder.setDeliveryAddress(command.getDeliveryAddress());
        bulkOrder.setImage(command.getImage());
        bulkOrder.setCurrency(command.getCurrency());
        bulkOrder.setSizes(command.getSizes());
        bulkOrder.setColor(command.getColor());
        bulkOrder.setIncoterms(command.getIncoterms());
        bulkOrder.setPaymentMethod(command.getPaymentMethod());
        bulkOrder.setMainFabric(command.getMainFabric());
        bulkOrder.setMainComposition(command.getMainComposition());
        bulkOrder.setTakingFactory(command.getTakingFactoryId() != null ? factoryRepository.findById(command.getTakingFactoryId()).orElse(null) : null);
        bulkOrder.setRemark(command.getRemark());
        bulkOrder.setDeptId(currentUser.getDeptId());

        if (bulkOrder.isNew()) {
            bulkOrder.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_ORDER));
            bulkOrder.setStatus(BulkOrderStatus.DRAFT);
            bulkOrder.setQuotationStatus(CompleteStatus.PENDING);
        }

        if (command.getQuotationId() != null) {
            bulkOrder.setQuotation(bulkQuotationRepository.require(command.getQuotationId()));
            bulkOrder.setQuotationStatus(CompleteStatus.COMPLETED);
        }

        var permission = actionManager.getPermission(bulkOrder, BulkOrderAction.class);
        permission.getEdit().mustAllow();

        bulkOrder.tidy();
        bulkOrderRepository.save(bulkOrder);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);
        AssertionUtils.must(bulkOrder.getStatus() == BulkOrderStatus.DRAFT, "只有草稿状态可删除");
        bulkOrderRepository.delete(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkOrderDto changeStyle(BulkOrderChangeStyleCommand command) {
        var bulkOrder = bulkOrderRepository.require(command.getBulkOrderId());
        var permission = actionManager.getPermission(bulkOrder, BulkOrderAction.class);
        permission.getEdit().mustAllow();

        var style = styleRepository.require(command.getStyleId());
        AssertionUtils.must(!style.hasTheSameId(bulkOrder.getStyle()), "新款式不能与当前款式相同");
        bulkOrder.setStyle(style);
        bulkOrder.setStyleDescription(style.getStyleDescription());
        bulkOrder.setQuotation(null);
        bulkOrder.setQuotationStatus(CompleteStatus.PENDING);
        bulkOrder.setBom(null);
        bulkOrder.tidy();
        bulkOrderRepository.save(bulkOrder);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkOrderDto submit(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);

        AssertionUtils.must(bulkOrder.getQuotation() != null, "订单需要绑定报价才能提交");
        bulkOrder.setStatus(BulkOrderStatus.EFFECTIVE);

        productionManager.request(bulkOrder);
        bulkOrderRepository.save(bulkOrder);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkOrderDto revoke(Long id) {
        var bulkOrder = bulkOrderRepository.require(id);
        
        AssertionUtils.must(bulkOrder.getStatus() == BulkOrderStatus.EFFECTIVE, "只有已生效状态可撤销");
        AssertionUtils.must(!productionScheduleRepository.existsByBulkOrderId(bulkOrder.getId()), "订单已排产，不可撤销");
        AssertionUtils.must(!materialPurchaseScheduleRepository.existsByBulkOrderId(bulkOrder.getId()), "订单已采购，不可撤销");
        
        var permission = actionManager.getPermission(bulkOrder, BulkOrderAction.class);
        permission.getRevoke().mustAllow();
        
        bulkOrder.revoke();
        bulkOrderRepository.save(bulkOrder);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkOrderDto.BulkOrderItemDto> saveItems(Long orderId, List<BulkOrderDto.BulkOrderItemDto> itemDtos) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        var saved = new ArrayList<BulkOrderItem>();

        for (BulkOrderDto.BulkOrderItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(bulkOrder::findItem)
                .orElseGet(bulkOrder::createNewItem);

            item.setSize(dto.getSize());
            item.setColor(bulkOrder.getColor());
            item.setOriginalQuantity(dto.getOriginalQuantity());
            item.setRemark(dto.getRemark());
            item.setDeliveryDate(dto.getDeliveryDate());
            item.setAdditionalQuantity(dto.getAdditionalQuantity());
            item.setIsCharge(Boolean.TRUE);
            item.setIsSample(BooleanUtil.isTrue(dto.getIsSample()));

            if (item.getIsSample()) {
                item.setSampleType(dto.getSampleType());
                item.setAdditionalQuantity(0);
                item.setTotalQuantity(dto.getOriginalQuantity());
                item.setColor(bulkOrder.getColor());
                item.setIsCharge(BooleanUtil.isTrue(dto.getIsCharge()));
            }

            item.tidy();
            saved.add(item);
            bulkOrderItemRepository.save(item);
        }

        adjustPlan(bulkOrder);
        bulkOrder.tidy();
        bulkOrderRepository.save(bulkOrder);
        return saved.stream().map(bulkOrderConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var bulkOrder = bulkOrderRepository.require(orderId);
        bulkOrder.removeItems(itemIds);
        bulkOrder.tidy();
        bulkOrderRepository.save(bulkOrder);
        adjustPlan(bulkOrder);
    }

    @Transactional(readOnly = true)
    public Page<BulkOrderDto> query(BulkOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(BulkOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getPo()), (root, q, b) -> b.like(root.get(BulkOrder.Fields.po), "%" + query.getPo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(BulkOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(BulkOrder.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(BulkOrder.Fields.takingFactory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(BulkOrder.Fields.status), query.getStatus()))
            .getSpec();
        return bulkOrderRepository.findAll(spec, pageable).map(bulkOrderConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Optional<BulkOrderDto> getById(Long id) {
        return bulkOrderRepository.findById(id).map(bulkOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<BulkOrderDto> getByNo(OrderNo no) {
        return bulkOrderRepository.findByNo(no).map(bulkOrderConverter::toDto);
    }


    private void adjustPlan(BulkOrder bulkOrder) {
        if (bulkOrder.isNew()) {
            return;
        }

            log.info("订单已申请排产，订单明细变更后自动重新申请排产：{}", bulkOrder.getId());
            productionManager.request(bulkOrder);

        if (null != bulkOrder.getBom()) {
            bulkOrder.getBom().tidy();
            bulkBomRepository.save(bulkOrder.getBom());
        }
    }

}
