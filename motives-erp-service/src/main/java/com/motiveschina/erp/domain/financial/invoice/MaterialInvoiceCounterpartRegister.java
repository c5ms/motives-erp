package com.motiveschina.erp.domain.financial.invoice;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料发票对开登记单
 * <p>
 * 用于国内工厂加工走货场景下，外贸企业与工厂之间的发票对开管理：
 * - 工厂开成衣发票给外贸企业（物料 + 加工费 = 成衣）
 * - 外贸企业开物料发票给工厂（用于工厂的进项抵扣）
 * </p>
 *
 * <h3>校验规则</h3>
 * <ul>
 *   <li>规则：差额在0.01内视为BALANCED（平衡）</li>
 *   <li>规则：差额>0为SURPLUS（溢出），差额<0为DEFICIT（不足）</li>
 * </ul>
 */
@Entity
@Table(name = "material_invoice_counterpart_register")
@Getter
@Setter
@FieldNameConstants
public class MaterialInvoiceCounterpartRegister extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_factory_id")
    private Factory paymentFactory;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private MaterialInvoiceCounterpartRegisterStatus status = MaterialInvoiceCounterpartRegisterStatus.DRAFT;

    @Column(name = "material_invoice_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialInvoiceAmount = BigDecimal.ZERO;

    @Column(name = "processing_invoice_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingInvoiceAmount = BigDecimal.ZERO;

    @Column(name = "garment_invoice_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal garmentInvoiceAmount = BigDecimal.ZERO;

    @Column(name = "garment_invoice_ids", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<Long> garmentInvoiceIds = new ArrayList<>();

    @Column(name = "validation_status", length = 20)
    private String validationStatus;

    @Column(name = "difference_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal differenceAmount = BigDecimal.ZERO;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "bulk_shipment_ids", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<Long> bulkShipmentIds = new ArrayList<>();

    @Column(name = "bulk_material_cost_ids", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<Long> bulkMaterialCostIds = new ArrayList<>();

    @Column(name = "register_date")
    private LocalDate registerDate;

    @Column(name = "registrant", length = 50)
    private String registrant;

    @OneToMany(mappedBy = "register", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 32)
    private List<MaterialInvoiceCounterpartRegisterItem> items = Lists.newArrayList();

    public void addItem(MaterialInvoiceCounterpartRegisterItem item) {
        item.setRegister(this);
        this.items.add(item);
    }

    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }

    // 公式：差额 = 物料发票金额 + 加工费发票金额 - 成衣发票金额
    // 规则：差额在0.01内视为BALANCED，差额>0为SURPLUS，差额<0为DEFICIT
    public void calculateDifference() {
        BigDecimal totalInput = BigDecimal.ZERO;
        if (this.materialInvoiceAmount != null) {
            totalInput = totalInput.add(this.materialInvoiceAmount);
        }
        if (this.processingInvoiceAmount != null) {
            totalInput = totalInput.add(this.processingInvoiceAmount);
        }

        BigDecimal garment = this.garmentInvoiceAmount != null ? this.garmentInvoiceAmount : BigDecimal.ZERO;
        this.differenceAmount = totalInput.subtract(garment);

        BigDecimal tolerance = new BigDecimal("0.01");
        if (this.differenceAmount.abs().compareTo(tolerance) <= 0) {
            this.validationStatus = "BALANCED";
            this.differenceAmount = BigDecimal.ZERO;
        } else if (this.differenceAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.validationStatus = "SURPLUS";
        } else {
            this.validationStatus = "DEFICIT";
        }
    }

    // 规则：只有草稿可提交，提交后状态变为EFFECTIVE
    public void submit() {
        this.status = MaterialInvoiceCounterpartRegisterStatus.EFFECTIVE;
    }

    // 规则：撤销后状态变为CANCELLED
    public void revoke() {
        this.status = MaterialInvoiceCounterpartRegisterStatus.CANCELLED;
    }

    public boolean canEdit() {
        return this.status == MaterialInvoiceCounterpartRegisterStatus.DRAFT;
    }

    public boolean canDelete() {
        return this.status == MaterialInvoiceCounterpartRegisterStatus.DRAFT;
    }
}
