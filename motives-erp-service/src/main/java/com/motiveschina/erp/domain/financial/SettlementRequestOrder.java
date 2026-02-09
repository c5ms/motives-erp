package com.motiveschina.erp.domain.financial;


import com.google.common.collect.Lists;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderItemsCommand;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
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
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
@Table(name = "settlement_request_order")
@Getter
@Setter
@FieldNameConstants
public class SettlementRequestOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "当前状态不可操作");
    public static final ErrorCode INVALID_DATA = SimpleErrorCode.of("INVALID_DATA", "当前数据错误,不可操作");
    public static final ErrorCode SETTLEMENT_COMPLETED = SimpleErrorCode.of("SETTLEMENT_COMPLETED", "结算已完结，不允许操作");

    /**
     * 结算单编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 待结算需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id")
    private SettlementRequest settlementRequest;

    /**
     * 支付单ID
     */
    @Column(name = "payment_order_id")
    private Long paymentOrderId;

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
    private SettlementRequestOrderFee fee = SettlementRequestOrderFee.empty();

    /**
     * 结算币种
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
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SettlementRequestOrderStatus status = SettlementRequestOrderStatus.UNSETTLED;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 主要结算费用明细
     */
    @OneToMany(mappedBy = "settlementRequestOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementRequestOrderItem> items = Lists.newArrayList();


    public void submit() {
        AssertionUtils.must(this.status == SettlementRequestOrderStatus.UNSETTLED, INVALID_STATUS);
        AssertionUtils.must(this.settlementRequest != null && this.settlementRequest.getStatus() != SettlementRequestStatus.COMPLETED, SETTLEMENT_COMPLETED);
        this.status = SettlementRequestOrderStatus.SETTLED;
    }

    public void calculateFee() {
        var amount = BigDecimal.ZERO;
        //物料费用
        if (CollectionUtils.isNotEmpty(this.items)) {
            amount = this.items.stream()
                .map(SettlementRequestOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        //其他费用
        var otherAmount = BigDecimal.ZERO;
        if (Boolean.TRUE.equals(this.hasOtherFee)) {
            otherAmount = this.settlementRequest.getFee().getOtherAmount();
        }
        //扣款费用
        var deductionAmount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(this.items)) {
            deductionAmount = this.items.stream()
                .flatMap(item -> item.getFeeDetails() != null ? item.getFeeDetails().stream() : Stream.empty())
                .filter(fee -> fee != null && fee.getType() == SettlementRequestOrderFeeDetailType.DEDUCTION && fee.getFee() != null)
                .map(SettlementRequestOrderFeeDetail::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        //补款费用
        var additionAmount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(this.items)) {
            additionAmount = this.items.stream()
                .flatMap(item -> item.getFeeDetails() != null ? item.getFeeDetails().stream() : Stream.empty())
                .filter(fee -> fee != null && fee.getType() == SettlementRequestOrderFeeDetailType.ADDITION && fee.getFee() != null)
                .map(SettlementRequestOrderFeeDetail::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        var totalAmount = amount.add(otherAmount).subtract(deductionAmount).add(additionAmount);

        this.fee.setAmount(amount);
        this.fee.setOtherAmount(otherAmount);
        this.fee.setDeductionAmount(deductionAmount);
        this.fee.setAdditionAmount(additionAmount);
        this.fee.setTotalAmount(totalAmount);
        this.settlementRequest.calculateFee();
    }

    public List<SettlementRequestOrderFeeDetail> removeFeeDetails(List<Long> detailIds) {
        var removed = Lists.<SettlementRequestOrderFeeDetail>newArrayList();
        if (CollectionUtils.isNotEmpty(this.items)) {
            for (var item : this.items) {
                if (CollectionUtils.isNotEmpty(item.getFeeDetails())) {
                    var itemRemoved = item.getFeeDetails().stream()
                        .filter(detail -> detail != null && detailIds.contains(detail.getId()))
                        .toList();
                    item.getFeeDetails().removeAll(itemRemoved);
                    removed.addAll(itemRemoved);
                }
            }
        }
        this.calculateFee();
        return removed;
    }

    public Optional<SettlementRequestOrderFeeDetail> findFeeDetail(Long detailId) {
        if (detailId == null || CollectionUtils.isEmpty(this.items)) {
            return Optional.empty();
        }
        return this.items.stream()
            .flatMap(item -> item.getFeeDetails() != null ? item.getFeeDetails().stream() : Stream.empty())
            .filter(detail -> Objects.equals(detail.getId(), detailId))
            .findFirst();
    }


    public void createItem(Long bulkOrderId, Long itemId) {
        var item = new SettlementRequestOrderItem();
        item.setSettlementRequestOrder(this);
        if (this.settlementRequest.getType() == SettlementRequestBizType.FABRIC_SETTLEMENT
            || this.settlementRequest.getType() == SettlementRequestBizType.ACCESSORY_SETTLEMENT) {
            item.setPurchaseItemId(itemId);
        } else if (this.settlementRequest.getType() == SettlementRequestBizType.PRODUCTION_SETTLEMENT) {
            item.setProductionItemId(itemId);
        } else if (this.settlementRequest.getType() == SettlementRequestBizType.DELIVERY_SETTLEMENT) {
            item.setDeliveryItemId(itemId);
        }
        item.setBulkOrderId(bulkOrderId);
        item.setPrice(BigDecimal.ZERO);
        item.setQuantity(BigDecimal.ZERO);
        item.setTotalAmount(BigDecimal.ZERO);
        this.items.add(item);
    }

    public void updateItems(List<SettlementRequestOrderItemsCommand.SettlementRequestOrderItemCommand> itemCommands) {
        AssertionUtils.must(this.status == SettlementRequestOrderStatus.UNSETTLED, INVALID_STATUS);
        AssertionUtils.must(this.settlementRequest != null && this.settlementRequest.getStatus() != SettlementRequestStatus.COMPLETED, SETTLEMENT_COMPLETED);
        //查询当前结算订单现有的item集合
        var existingItemMapById = this.items.stream()
            .collect(Collectors.toMap(
                SettlementRequestOrderItem::getId,
                Function.identity(),
                (a, b) -> a
            ));
        for (var itemCommand : itemCommands) {
            var item = existingItemMapById.get(itemCommand.getId());
            AssertionUtils.must(item != null, INVALID_DATA);
            item.setPurchaseItemId(itemCommand.getPurchaseItemId());
            item.setProductionItemId(itemCommand.getProductionItemId());
            item.setDeliveryItemId(itemCommand.getDeliveryItemId());
            item.setBulkOrderId(itemCommand.getBulkOrderId());
            item.setPrice(itemCommand.getPrice());
            item.setQuantity(itemCommand.getQuantity());
            item.setTotalAmount(itemCommand.getPrice().multiply(itemCommand.getQuantity()));
            item.setRemark(itemCommand.getRemark());
        }
        this.settlementRequest.updateSettledQuantity();
        this.calculateFee();
    }


}
