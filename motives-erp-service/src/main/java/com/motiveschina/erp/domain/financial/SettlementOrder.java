package com.motiveschina.erp.domain.financial;


import com.google.common.collect.Lists;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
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
@Table(name = "settlement_order")
@Getter
@Setter
@FieldNameConstants
public class SettlementOrder extends AbstractDomainRoot {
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
     * 待结算项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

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
    private SettlementBizType type;

    /**
     * 结算项费用组成
     */
    @Embedded
    private SettlementOrderFee fee = SettlementOrderFee.empty();

    /**
     * 结算币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 结汇方式（如 电汇TT、信用证LC”）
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
    private SettlementOrderStatus status = SettlementOrderStatus.UNSETTLED;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 主要结算费用明细
     */
    @OneToMany(mappedBy = "settlementOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementOrderItem> items = Lists.newArrayList();



    public void submit() {
        AssertionUtils.must(this.status == SettlementOrderStatus.UNSETTLED, INVALID_STATUS);
        AssertionUtils.must(this.settlement != null && this.settlement.getStatus() != SettlementStatus.COMPLETED, SETTLEMENT_COMPLETED);
        this.status = SettlementOrderStatus.SETTLED;
    }

    public void calculateFee() {
        var amount = BigDecimal.ZERO;
        //物料费用
        if (CollectionUtils.isNotEmpty(this.items)) {
            amount = this.items.stream()
                .map(SettlementOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        //其他费用
        var otherAmount = BigDecimal.ZERO;
        if (Boolean.TRUE.equals(this.hasOtherFee)) {
            otherAmount = this.settlement.getFee().getOtherAmount();
        }
        //扣款费用
        var deductionAmount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(this.items)) {
            deductionAmount = this.items.stream()
                .flatMap(item -> item.getFeeDetails() != null ? item.getFeeDetails().stream() : Stream.empty())
                .filter(fee -> fee != null && fee.getType() == SettlementOrderFeeDetailType.DEDUCTION && fee.getFee() != null)
                .map(SettlementOrderFeeDetail::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        //补款费用
        var additionAmount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(this.items)) {
            additionAmount = this.items.stream()
                .flatMap(item -> item.getFeeDetails() != null ? item.getFeeDetails().stream() : Stream.empty())
                .filter(fee -> fee != null && fee.getType() == SettlementOrderFeeDetailType.ADDITION && fee.getFee() != null)
                .map(SettlementOrderFeeDetail::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        var totalAmount = amount.add(otherAmount).subtract(deductionAmount).add(additionAmount);

        this.fee.setAmount(amount);
        this.fee.setOtherAmount(otherAmount);
        this.fee.setDeductionAmount(deductionAmount);
        this.fee.setAdditionAmount(additionAmount);
        this.fee.setTotalAmount(totalAmount);
        this.settlement.calculateFee();
    }

    public List<SettlementOrderFeeDetail> removeFeeDetails(List<Long> detailIds) {
        var removed = Lists.<SettlementOrderFeeDetail>newArrayList();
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

    public Optional<SettlementOrderFeeDetail> findFeeDetail(Long detailId) {
        if (detailId == null || CollectionUtils.isEmpty(this.items)) {
            return Optional.empty();
        }
        return this.items.stream()
            .flatMap(item -> item.getFeeDetails() != null ? item.getFeeDetails().stream() : Stream.empty())
            .filter(detail -> Objects.equals(detail.getId(), detailId))
            .findFirst();
    }


    public SettlementOrderFeeDetail createNewFeeDetail(Long salesOrderId) {
        var item = this.items.stream()
            .filter(i -> Objects.equals(i.getSalesOrderId(), salesOrderId))
            .findFirst()
            .orElseThrow(() -> SettlementOrder.INVALID_DATA.toException());
        var detail = new SettlementOrderFeeDetail();
//        detail.setSettlementOrderItemId(item);
        detail.setSettlementOrderId(this.getId());
        item.getFeeDetails().add(detail);
        return detail;
    }

    public void updateItems(List<SettlementOrderItemsCommand.SettlementOrderItemCommand> itemCommands) {
        AssertionUtils.must(this.status == SettlementOrderStatus.UNSETTLED, INVALID_STATUS);
        AssertionUtils.must(this.settlement != null && this.settlement.getStatus() != SettlementStatus.COMPLETED, SETTLEMENT_COMPLETED);
        //查询当前结算订单现有的item集合
        var existingItems = this.items;
        var existingItemMapById = existingItems.stream()
            .collect(Collectors.toMap(
                SettlementOrderItem::getId,
                Function.identity(),
                (a, b) -> a
            ));
        //查询当前结算订单通过PurchaseOrderItemId进行整理的集合
        var existingItemMapByKey = existingItems.stream()
            .collect(Collectors.toMap(
                item -> this.getId() + "_" + item.getPurchaseItemId(),
                Function.identity(),
                (a, b) -> a
            ));
        for (var itemCommand : itemCommands) {
            SettlementOrderItem item;
            if (itemCommand.getId() != null) {
                item = existingItemMapById.get(itemCommand.getId());
                AssertionUtils.must(item != null, INVALID_DATA);
            } else {
                var key = this.getId() + "_" + itemCommand.getPurchaseItemId();
                item = existingItemMapByKey.get(key);
                if (item == null) {
                    item = new SettlementOrderItem();
                    item.setSettlementOrder(this);
                    this.items.add(item);
                }
            }
            item.setPurchaseItemId(itemCommand.getPurchaseItemId());
            item.setSalesOrderId(itemCommand.getSalesOrderId());
            item.setPrice(itemCommand.getPrice());
            item.setQuantity(itemCommand.getQuantity());
            item.setTotalAmount(itemCommand.getPrice().multiply(itemCommand.getQuantity()));
            item.setRemark(itemCommand.getRemark());
        }
        this.settlement.updateSettledQuantity();
        this.calculateFee();
    }


}
