package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchasePurpose;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// 采购收料单：一个采购合同可以登记多个收料单
@Entity
@Table(name = "material_purchase_receipt")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseReceipt extends AbstractDomainRoot {

    // ==================== 继承合同上下文 ====================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialPurchasePurpose purpose;

    // ==================== 关联实体 ====================

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id")
    private MaterialPurchaseSettlement settlement;

    // ==================== 用户指定字段 ====================

    // 收料人
    @Column(name = "receiver", length = 50)
    private String receiver;

    // 批次日期（前端显示为批次）
    @Column(name = "batch_date")
    private LocalDate batchDate;

    @Column(name = "remark", length = 500)
    private String remark;

    // ==================== 状态字段 ====================

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPurchaseReceiptStatus status = MaterialPurchaseReceiptStatus.DRAFT;

    @Column(name = "is_settled")
    private Boolean isSettled = false;

    // 已对应发票金额
    @Column(name = "invoiced_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoicedAmount = BigDecimal.ZERO;

    // 开票状态：未开票、部分开票、全部开票
    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_status", length = 20)
    private MaterialPurchaseReceiptInvoiceStatus invoiceStatus = MaterialPurchaseReceiptInvoiceStatus.NONE;

    // ==================== 收料明细 ====================

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseReceiptItem> items = new ArrayList<>();

    // ==================== 发货信息 ====================

    @ElementCollection
    @CollectionTable(name = "receipt_delivery_info", joinColumns = @JoinColumn(name = "receipt_id"))
    @AttributeOverrides({
        @AttributeOverride(name = "factoryId", column = @Column(name = "factory_id")),
        @AttributeOverride(name = "deliveryAddress", column = @Column(name = "delivery_address", length = 200)),
        @AttributeOverride(name = "deliveryContact", column = @Column(name = "delivery_contact", length = 50)),
        @AttributeOverride(name = "deliveryPhone", column = @Column(name = "delivery_phone", length = 30))
    })
    private List<MaterialPurchaseReceiptDelivery> deliveryInfos = new ArrayList<>();

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == MaterialPurchaseReceiptStatus.DRAFT || this.status == MaterialPurchaseReceiptStatus.CANCELED, "收料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public Optional<MaterialPurchaseReceiptItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }
}
