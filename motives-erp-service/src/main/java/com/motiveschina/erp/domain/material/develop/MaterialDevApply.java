package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

@Table(name = "material_dev_apply")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialDevApply extends AbstractDomainRoot {

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "requirement", length = 1000)
    private String description;

    @Column(name = "style_no", length = 100)
    private String styleNo;

    @Column(name = "required_delivery_date")
    private LocalDate requiredDeliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialDevApplyStatus status = MaterialDevApplyStatus.DRAFT;

    @Column(name = "remark", length = 500)
    private String remark;

    public void submit() {
        this.status = MaterialDevApplyStatus.SUBMITTED;
    }

    /** 撤回提交：仅 SUBMITTED 可调用，回退为草稿。 */
    public void revokeSubmit() {
        this.status = MaterialDevApplyStatus.DRAFT;
    }

    public void toSubmitted() {
        this.status = MaterialDevApplyStatus.SUBMITTED;
    }

    public void toDeveloping() {
        this.status = MaterialDevApplyStatus.DEVELOPING;
    }

    public void toCompleted() {
        this.status = MaterialDevApplyStatus.COMPLETED;
    }
}
