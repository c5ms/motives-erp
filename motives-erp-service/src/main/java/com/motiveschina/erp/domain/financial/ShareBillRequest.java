package com.motiveschina.erp.domain.financial;


import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "share_bill_request")
@Getter
@Setter
@FieldNameConstants
public class ShareBillRequest extends AbstractDomainRoot {

    /**
     * 账单编号
     */
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    /**
     * 费用类型（如 出口快递费、国内快递费、进口快递费）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 64)
    private ShareBillRequestFeeType feeType;

    /**
     * 费用总金额
     */
    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    /**
     * 付款方
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    /**
     * 收款方
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    /**
     * 是否垫付
     */
    @Column(name = "advance_payment")
    private Boolean advancePayment;

    /**
     * 收款方类型（货代公司/三方公司）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payee_type", length = 32)
    private ShareBillRequestPayeeType payeeType;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShareBillRequestStatus status = ShareBillRequestStatus.DRAFT;

    /**
     * 关联物流明细
     */
    @OneToMany(mappedBy = "shareBillRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShareLogisticsBill> logisticsBills = Lists.newArrayList();

    public ShareLogisticsBill findLogisticsBill(Long id) {
        return logisticsBills.stream().filter(i -> i.hasTheSameId(id)).findFirst().orElseGet(() -> {
            var newItem = new ShareLogisticsBill();
            newItem.setShareBillRequest(this);
            newItem.setForwarder(this.forwarder);
            newItem.setStatus(ShareLogisticsBillStatus.UNCONFIRMED);
            this.logisticsBills.add(newItem);
            return newItem;
        });
    }

    public Optional<ShareLogisticsBill> findLogisticsBillById(Long itemId) {
        if (logisticsBills == null) return Optional.empty();
        return logisticsBills.stream().filter(i -> i.hasTheSameId(itemId)).findFirst();
    }

    public void recalcTotalAmount() {
        if (logisticsBills == null || logisticsBills.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        this.totalAmount = logisticsBills.stream().map(ShareLogisticsBill::getSettleAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
