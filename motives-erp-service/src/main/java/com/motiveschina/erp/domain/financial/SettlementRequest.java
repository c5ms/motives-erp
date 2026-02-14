package com.motiveschina.erp.domain.financial;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Entity
@Table(name = "settlement_request")
@Getter
@Setter
@FieldNameConstants
public class SettlementRequest extends AbstractDomainRoot {

    public static final ErrorCode SETTLEMENT_ERROR = SimpleErrorCode.of("SETTLEMENT_ERROR", "结算需求生成失败");
    public static final ErrorCode SETTLEMENT_TYPE_ERROR = SimpleErrorCode.of("SETTLEMENT_TYPE_ERROR", "结算需求类型有误");
    public static final ErrorCode SETTLEMENT_NOT_EXIST = SimpleErrorCode.of("SETTLEMENT_NOT_EXIST", "结算需求不存在");
    public static final ErrorCode SETTLEMENT_ORDER_NOT_EXIST = SimpleErrorCode.of("SETTLEMENT_ORDER_NOT_EXIST", "结算单不存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "状态不正确");
    public static final ErrorCode OTHER_FEE_ALREADY_SETTLED = SimpleErrorCode.of("OTHER_FEE_ALREADY_SETTLED", "其他费用已结算，不允许操作");
    public static final ErrorCode SETTLEMENT_ORDER_UNSETTLED = SimpleErrorCode.of("SETTLEMENT_ORDER_UNSETTLED", "存在未结算的结算单，不允许完结");
    public static final ErrorCode SETTLEMENT_HAS_ORDER = SimpleErrorCode.of("SETTLEMENT_HAS_ORDER", "已生成结算单，不允许作废");


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 采购单ID
     */
    @Column(name = "purchase_id")
    private Long purchaseId;

    /**
     * 自定义合同号
     */
    @Column(name = "purchase_custom_contract_no")
    private String purchaseCustomContractNo;

    /**
     * 采购单合同号
     */
    @Column(name = "purchase_contract_no")
    private String purchaseContractNo;

    /**
     * 生产单ID
     */
    @Column(name = "production_id")
    private Long productionId;

    /**
     * 加工单合同号
     */
    @Column(name = "production_contract_no")
    private String productionContractNo;

    /**
     * 加工自定义合同号
     */
    @Column(name = "production_custom_contract_no")
    private String productionCustomContractNo;

    /**
     * 出运单ID
     */
    @Column(name = "delivery_id")
    private Long deliveryId;

    /**
     * 结算业务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private SettlementRequestBizType type;

    /**
     * 结算需求费用组成
     */
    @Embedded
    private SettlementRequestFee fee = SettlementRequestFee.empty();

    /**
     * 结算状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SettlementRequestStatus status = SettlementRequestStatus.PENDING;

    /**
     * 付款币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 结汇方式（如 电汇TT、信用证LC"）
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 是否存在其他费用
     */
    @Column(name = "has_other_fee")
    private Boolean hasOtherFee;

    /**
     * 其他费用是否已结算
     */
    @Column(name = "other_fee_settled")
    private Boolean otherFeeSettled;

    /**
     * 已结算物料列表
     */
    @OneToMany(mappedBy = "settlementRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementRequestItem> items = Lists.newArrayList();

    /**
     * 结算单列表
     */
    @OneToMany(mappedBy = "settlementRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementRequestOrder> orders = Lists.newArrayList();

    //todo 费用登记功能根据PO绑定，但是不走结算逻辑，单独结算 （漏费用候补可以走费用登记计算），考虑单独一个模块，因为可能有收和支，和结算两个领域
    //todo 考虑费用登记的数据如何存储


    public void complete() {
        AssertionUtils.must(this.status == SettlementRequestStatus.PENDING, INVALID_STATUS);
        this.status = SettlementRequestStatus.COMPLETED;
    }

    public void rollback() {
        AssertionUtils.must(this.status == SettlementRequestStatus.COMPLETED, INVALID_STATUS);
        this.status = SettlementRequestStatus.PENDING;
    }

    // todo  调查什么情况下结算需求会进入作废状态？
    public void invalidate() {
        AssertionUtils.must(CollectionUtils.isEmpty(this.orders), SETTLEMENT_HAS_ORDER);
        this.status = SettlementRequestStatus.CANCEL;
    }

    public void calculateFee() {
        var settlementAmount = BigDecimal.ZERO;
        var deductionAmount = BigDecimal.ZERO;
        var additionAmount = BigDecimal.ZERO;

        if (CollectionUtils.isNotEmpty(this.orders)) {
            for (var order : this.orders) {
                if (order != null && order.getFee() != null) {
                    var orderFee = order.getFee();
                    if (orderFee.getTotalAmount() != null) {
                        settlementAmount = settlementAmount.add(orderFee.getTotalAmount());
                    }
                    if (orderFee.getDeductionAmount() != null) {
                        deductionAmount = deductionAmount.add(orderFee.getDeductionAmount());
                    }
                    if (orderFee.getAdditionAmount() != null) {
                        additionAmount = additionAmount.add(orderFee.getAdditionAmount());
                    }
                }
            }
        }
        this.fee.setSettlementAmount(settlementAmount);
        this.fee.setDeductionAmount(deductionAmount);
        this.fee.setAdditionAmount(additionAmount);
    }

    public void updateSettledQuantity() {
        if (CollectionUtils.isEmpty(this.orders) || CollectionUtils.isEmpty(this.items) || this.type == null) {
            return;
        }
        if (this.type == SettlementRequestBizType.FABRIC_SETTLEMENT || this.type == SettlementRequestBizType.ACCESSORY_SETTLEMENT) {
            updateSettledQuantityAndAmountByItemId(
                SettlementRequestOrderItem::getPurchaseItemId,
                SettlementRequestItem::getPurchaseItemId
            );
        } else if (this.type == SettlementRequestBizType.PRODUCTION_SETTLEMENT) {
            updateSettledQuantityAndAmountByItemId(
                SettlementRequestOrderItem::getProductionItemId,
                SettlementRequestItem::getProductionItemId
            );
        } else if (this.type == SettlementRequestBizType.DELIVERY_SETTLEMENT) {
            updateSettledQuantityAndAmountByItemId(
                SettlementRequestOrderItem::getDeliveryItemId,
                SettlementRequestItem::getDeliveryItemId
            );
        }
    }

    private void updateSettledQuantityAndAmountByItemId(
        Function<SettlementRequestOrderItem, Long> orderItemIdExtractor,
        Function<SettlementRequestItem, Long> settlementItemIdExtractor
    ) {
        Map<Long, BigDecimal> quantityMap = this.orders.stream()
            .filter(order -> order != null && CollectionUtils.isNotEmpty(order.getItems()))
            .flatMap(order -> order.getItems().stream())
            .filter(item -> orderItemIdExtractor.apply(item) != null)
            .collect(Collectors.groupingBy(
                orderItemIdExtractor,
                Collectors.reducing(BigDecimal.ZERO, SettlementRequestOrderItem::getQuantity, BigDecimal::add)
            ));
        Map<Long, BigDecimal> amountMap = this.orders.stream()
            .filter(order -> order != null && CollectionUtils.isNotEmpty(order.getItems()))
            .flatMap(order -> order.getItems().stream())
            .filter(item -> orderItemIdExtractor.apply(item) != null)
            .collect(Collectors.groupingBy(
                orderItemIdExtractor,
                Collectors.reducing(BigDecimal.ZERO, SettlementRequestOrderItem::getTotalAmount, BigDecimal::add)
            ));

        for (var settlementItem : this.items) {
            //取对应的字段
            Long itemId = settlementItemIdExtractor.apply(settlementItem);
            if (itemId != null) {
                BigDecimal totalQuantity = quantityMap.getOrDefault(itemId, BigDecimal.ZERO);
                BigDecimal totalAmount = amountMap.getOrDefault(itemId, BigDecimal.ZERO);
                settlementItem.setSettledQuantity(totalQuantity);
                settlementItem.setSettledAmount(totalAmount);
            }
        }
    }

    public Optional<SettlementRequestOrder> findOrder(Long orderId) {
        return this.orders.stream().filter(order -> Objects.equals(order.getId(), orderId)).findFirst();
    }

    public void removeOrder(Long orderId) {
        if (orderId == null || CollectionUtils.isEmpty(this.orders)) {
            return;
        }
        //如果删除的结算单存在其他费用,需要重置结算需求的其他费用使用状态
        var orderToRemove = this.orders.stream().filter(order -> Objects.equals(order.getId(), orderId)).findFirst().orElse(null);
        if (orderToRemove != null && Boolean.TRUE.equals(orderToRemove.getHasOtherFee())) {
            this.otherFeeSettled = Boolean.FALSE;
        }
        this.orders.removeIf(order -> Objects.equals(order.getId(), orderId));
        this.updateSettledQuantity();
        this.calculateFee();
    }

    public SettlementRequestOrder createOrder() {
        var order = new SettlementRequestOrder();

        order.setSettlementRequest(this);
        order.setType(this.type);
        order.setCurrency(this.currency);
        order.setPaymentMethod(this.paymentMethod);
        order.setStatus(SettlementRequestOrderStatus.UNSETTLED);
        var fee = order.getFee();
        fee.setTotalAmount(BigDecimal.ZERO);
        fee.setAmount(BigDecimal.ZERO);
        fee.setOtherAmount(BigDecimal.ZERO);
        fee.setDeductionAmount(BigDecimal.ZERO);
        fee.setAdditionAmount(BigDecimal.ZERO);
        order.setFee(fee);
        order.setHasOtherFee(Boolean.FALSE);

        this.orders.add(order);
        return order;
    }

    public SettlementRequestOrder createOrder(List<SettlementRequestItem> items) {
        AssertionUtils.must(this.status != SettlementRequestStatus.COMPLETED, SettlementRequestOrder.SETTLEMENT_COMPLETED);

        var order = this.createOrder();
        order.setNo(ServiceUtils.nextNo(NoType.SETTLEMENT_ORDER));
        Optional.ofNullable(items)
            .ifPresent(s -> s.forEach((var item) -> {
                if (this.type == SettlementRequestBizType.FABRIC_SETTLEMENT || this.type == SettlementRequestBizType.ACCESSORY_SETTLEMENT) {
                    order.createItem(item.getBulkOrderId(), item.getPurchaseItemId());
                } else if (this.type == SettlementRequestBizType.PRODUCTION_SETTLEMENT) {
                    order.createItem(item.getBulkOrderId(), item.getProductionItemId());
                } else if (this.type == SettlementRequestBizType.DELIVERY_SETTLEMENT) {
                    order.createItem(item.getBulkOrderId(), item.getDeliveryItemId());
                }
            }));
        this.orders.add(order);
        return order;
    }

}
