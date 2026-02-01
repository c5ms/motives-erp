package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

@Table(name = "material_dev_request")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialDevRequest extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apply_id")
    private MaterialDevApply apply;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no", length = 100)
    private String styleNo;

    @Column(name = "development_start_date")
    private LocalDateTime developmentStartDate;

    @Column(name = "development_completed_date")
    private LocalDateTime developmentCompletedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialDevRequestStatus status = MaterialDevRequestStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_material_id")
    private Material completedMaterial;

    @Column(name = "remark", length = 500)
    private String remark;

    public void startDevelop() {
        this.status = MaterialDevRequestStatus.DEVELOPING;
        this.developmentStartDate = LocalDateTime.now();
    }

    /** 取消开发：仅 DEVELOPING 可调用，回退为待开发，申请同步为已提交。 */
    public void cancelDevelop() {
        this.status = MaterialDevRequestStatus.PENDING;
        this.developmentStartDate = null;
    }

    public void complete(Material material) {
        this.completedMaterial = material;
        this.status = MaterialDevRequestStatus.COMPLETED;
        this.developmentCompletedDate = LocalDateTime.now();
    }

    public void revoke() {
        this.completedMaterial = null;
        this.developmentCompletedDate = null;
        this.status = MaterialDevRequestStatus.DEVELOPING;
    }
}
