package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "com_material")
@Getter
@Setter
@FieldNameConstants
public class Material extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private MaterialCategory category;

    @Column(name = "type", nullable = false, length = 100)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "supplier_product_no", nullable = false, length = 100)
    private String supplierProductNo;

    @Column(name = "internal_product_no", length = 100)
    private String internalProductNo;

    @Column(name = "purchase_unit", length = 50)
    private String purchaseUnit;

    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    @Column(name = "purchase_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchasePrice;

    @Column(name = "base_unit", length = 50)
    private String baseUnit;

    @Column(name = "invoice_name", length = 200)
    private String invoiceName;

    @Column(name = "customs_name", length = 200)
    private String customsName;

    @Column(name = "specification", length = 200)
    private String specification;

    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "width", length = 50)
    private String width;

    @Column(name = "weight", precision = 18, scale = 8)
    private BigDecimal weight;

    @Column(name = "yarn_count", length = 50)
    private String yarnCount;

    @Column(name = "density", length = 50)
    private String density;

    @Column(name = "conversion_rate", precision = 18, scale = 8)
    private BigDecimal conversionRate;

    @Column(name = "remark")
    private String remark;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "material")
    private List<MaterialPrice> prices = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialStatus status = MaterialStatus.DRAFT;

    public void enable() {
        this.status = MaterialStatus.ENABLED;
    }

    public void disable() {
        this.status = MaterialStatus.DISABLED;
    }

    public void submit() {
        this.status = MaterialStatus.ENABLED;
    }

    public void enablePrice(Long priceId) {
        for (MaterialPrice materialPrice : this.prices) {
            materialPrice.disable();
        }
        for (MaterialPrice materialPrice : this.prices) {
            if (materialPrice.hasTheSameId(priceId)) {
                materialPrice.enable();
                this.purchasePrice = materialPrice.getPrice();
            }
        }
    }
}
