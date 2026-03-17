package com.motiveschina.erp.domain.financial;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "logistics_bill_request")
@Getter
@Setter
@FieldNameConstants
public class LogisticsBillRequest extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 64)
    private LogisticsBillRequestFeeType feeType;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    @Column(name = "advance_payment")
    private Boolean advancePayment;

    @Enumerated(EnumType.STRING)
    @Column(name = "payee_type", length = 32)
    private LogisticsBillRequestPayeeType payeeType;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "currency", length = 20)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private LogisticsBillRequestStatus status = LogisticsBillRequestStatus.DRAFT;


    @OneToMany(mappedBy = "logisticsBillRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsBillRequestEntry> entries = Lists.newArrayList();

    @OneToMany(mappedBy = "logisticsBillRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsBillRequestItem> items = Lists.newArrayList();

    public LogisticsBillRequestItem findLogisticsBill(Long id) {
        return items.stream().filter(i -> i.hasTheSameId(id)).findFirst().orElseGet(() -> {
            var newItem = new LogisticsBillRequestItem();
            newItem.setLogisticsBillRequest(this);
            newItem.setForwarder(this.forwarder);
            newItem.setStatus(LogisticsBillRequestItemStatus.UNCONFIRMED);
            this.items.add(newItem);
            return newItem;
        });
    }

    public Optional<LogisticsBillRequestItem> findLogisticsBillById(Long itemId) {
        if (items == null) return Optional.empty();
        return items.stream().filter(i -> i.hasTheSameId(itemId)).findFirst();
    }

    public void recalcTotalAmount() {
        if (items == null || items.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        this.totalAmount = items.stream().map(LogisticsBillRequestItem::getSettleAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    public void recalcEntries() {
        this.entries.clear();
        if (this.items == null || this.items.isEmpty()) return;

        Map<String, LogisticsBillRequestEntry> byKey = new HashMap<>();
        for (LogisticsBillRequestItem item : items) {
            Long deptId = item.getDeptId();
            var customer = item.getCustomer();
            Long customerId = customer != null ? customer.getId() : null;
            LogisticsBillRequestEntryType type = (item.getFeeType() != null && item.getFeeType().contains("税金"))
                ? LogisticsBillRequestEntryType.TAX
                : LogisticsBillRequestEntryType.FREIGHT;
            String key = (deptId != null ? deptId.toString() : "null") + "#" +
                (customerId != null ? customerId.toString() : "null") + "#" + type.name();

            LogisticsBillRequestEntry entry = byKey.get(key);
            if (entry == null) {
                entry = new LogisticsBillRequestEntry();
                entry.setLogisticsBillRequest(this);
                entry.setDeptId(deptId);
                entry.setCustomer(customer);
                entry.setType(type);
                entry.setAmount(BigDecimal.ZERO);
                entry.setQuantity(0);
                byKey.put(key, entry);
            }

            BigDecimal amount = Optional.ofNullable(item.getSettleAmount()).orElse(BigDecimal.ZERO);
            entry.setAmount(entry.getAmount().add(amount).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            entry.setQuantity(entry.getQuantity() + 1);
        }

        entries.addAll(byKey.values());
    }
}
