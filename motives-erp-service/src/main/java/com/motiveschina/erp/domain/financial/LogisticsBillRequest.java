package com.motiveschina.erp.domain.financial;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.payment.PaymentRequest;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.PayeeType;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "logistics_bill_request")
@Getter
@Setter
@FieldNameConstants
public class LogisticsBillRequest extends AbstractDomainRoot {

    // 付款状态常量
    public static final String PAYMENT_UNPAID = "UNPAID";
    public static final String PAYMENT_PARTIAL = "PARTIAL_PAID";
    public static final String PAYMENT_PAID = "PAID";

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
    private PayeeType payeeType;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "currency", length = 20)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private LogisticsBillRequestStatus status = LogisticsBillRequestStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    @Column(name = "is_paid")
    private Boolean isPaid = false;

    @Column(name = "payment_status", length = 20)
    private String paymentStatus = PAYMENT_UNPAID;

    @OneToMany(mappedBy = "logisticsBillRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsBillRequestEntry> entries = Lists.newArrayList();

    @OneToMany(mappedBy = "logisticsBillRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsBillRequestItem> items = Lists.newArrayList();

    @OneToMany(mappedBy = "logisticsBillRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsBillRequestDept> depts = Lists.newArrayList();

    public LogisticsBillRequestItem findLogisticsBill(Long id) {
        if (id == null) {
            var newItem = new LogisticsBillRequestItem();
            newItem.setLogisticsBillRequest(this);
            newItem.setForwarder(this.forwarder);
            newItem.setStatus(LogisticsBillRequestItemStatus.UNCONFIRMED);
            this.items.add(newItem);
            return newItem;
        }
        return items.stream()
            .filter(i -> i.hasTheSameId(id))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("明细不存在: " + id));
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

    public void recalcDepts(Map<Long, String> deptNameMap) {
        Map<Long, BigDecimal> amountByDept = entries.stream()
            .filter(e -> e.getDeptId() != null)
            .collect(Collectors.groupingBy(
                LogisticsBillRequestEntry::getDeptId,
                Collectors.reducing(BigDecimal.ZERO,
                    e -> e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO,
                    BigDecimal::add)
            ));

        Map<Long, Company> existingCompanyMap = (depts != null ? depts : List.<LogisticsBillRequestDept>of()).stream()
            .filter(d -> d.getDeptId() != null && d.getCompany() != null)
            .collect(Collectors.toMap(
                LogisticsBillRequestDept::getDeptId,
                LogisticsBillRequestDept::getCompany,
                (a, b) -> a
            ));

        if (depts != null) {
            depts.clear();
        }

        for (var entry : amountByDept.entrySet()) {
            Long deptId = entry.getKey();
            BigDecimal amount = entry.getValue();

            var dept = new LogisticsBillRequestDept();
            dept.setLogisticsBillRequest(this);
            dept.setDeptId(deptId);
            dept.setDeptName(deptNameMap.get(deptId));
            dept.setAmount(amount);
            dept.setCompany(existingCompanyMap.get(deptId));

            if (depts != null) {
                depts.add(dept);
            }
        }
    }

    public boolean isAllDeptsBound() {
        if (depts == null || depts.isEmpty()) {
            return false;
        }
        return depts.stream().allMatch(d -> d.getCompany() != null);
    }

    public void updatePaidStatus() {
        if (depts == null || depts.isEmpty()) {
            this.paymentStatus = PAYMENT_UNPAID;
            this.isPaid = false;
            return;
        }
        long paidCount = depts.stream()
            .filter(d -> Boolean.TRUE.equals(d.getIsPaid()))
            .count();
        
        if (paidCount == 0) {
            this.paymentStatus = PAYMENT_UNPAID;
            this.isPaid = false;
        } else if (paidCount == depts.size()) {
            this.paymentStatus = PAYMENT_PAID;
            this.isPaid = true;
        } else {
            this.paymentStatus = PAYMENT_PARTIAL;
            this.isPaid = false;
        }
    }

    public void attachToPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.status == LogisticsBillRequestStatus.SUBMITTED, "账单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "账单已付款");
        AssertionUtils.must(this.paymentRequest == null, "账单已关联其他付款申请");
        AssertionUtils.must(this.forwarder != null
            && this.forwarder.getId().equals(paymentRequest.getForwarder().getId()), "收款方不一致");
        AssertionUtils.must(this.currency != null
            && this.currency.equals(paymentRequest.getCurrency()), "币种不一致");
        this.paymentRequest = paymentRequest;
    }

    public void detachFromPaymentRequest() {
        AssertionUtils.must(this.paymentRequest != null, "账单未关联付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "账单已付款，无法移除");
        this.paymentRequest = null;
    }

    public void markPaid() {
        AssertionUtils.must(this.status == LogisticsBillRequestStatus.SUBMITTED, "账单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "账单已付款");
        AssertionUtils.must(this.paymentRequest != null, "账单未关联付款申请");
        this.isPaid = true;
    }

    public void revokePayment() {
        AssertionUtils.must(Boolean.TRUE.equals(this.isPaid), "账单未付款");
        this.paymentRequest = null;
        this.isPaid = false;
    }
}
