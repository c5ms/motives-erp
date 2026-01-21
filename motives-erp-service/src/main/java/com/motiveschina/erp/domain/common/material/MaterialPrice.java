package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.BooleanUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "com_material_price")
@Getter
@Setter
@FieldNameConstants
public class MaterialPrice extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price;

    @Column(name = "special_price", nullable = false)
    private Boolean specialPrice = false;

    @Column(name = "exclusive", nullable = false)
    private Boolean exclusive = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 价格唯一标识码，由 material_id + exclusive + customer_id + special_price 组合生成
     * 用于在提交时识别相同组合的价格
     */
    @Column(name = "code", length = 200)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPriceStatus status = MaterialPriceStatus.DRAFT;

    @Column(name = "enabled_date")
    private LocalDate enabledDate;

    @Column(name = "register_date")
    private LocalDate registerDate;

    /**
     * 生成价格唯一标识码
     * 格式：materialId-exclusive-customerId-specialPrice
     */
    public void tidy() {
        var customerId = this.customer != null ? this.customer.getId() : null;
        this.code = String.format(
            "%d-%d-%s-%d",
            this.material.getId(),
            BooleanUtils.isTrue(this.exclusive) ? 1 : 0,
            customerId != null ? customerId : "null",
            BooleanUtils.isTrue(this.specialPrice) ? 1 : 0
        );
    }

    public void submit() {
        this.status = MaterialPriceStatus.ENABLED;
        this.enabledDate = LocalDate.now();
    }

    public void disable() {
        this.status = MaterialPriceStatus.DISABLED;
    }
}

