package com.motiveschina.erp.domain.shipment.sinosure;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 出口险单据
 * 用于管理出口保险投保信息，关联出货单进行投保申请
 */
@Table(name = "sinosure")
@Entity
@Getter
@Setter
@FieldNameConstants
public class Sinosure extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "policy_no", length = 100)
    private String policyNo;

    @Column(name = "departure_date_from")
    private LocalDate departureDateFrom;

    @Column(name = "departure_date_to")
    private LocalDate departureDateTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SinosureStatus status = SinosureStatus.DRAFT;

    @OneToMany(mappedBy = "sinosure", fetch = FetchType.LAZY)
    private List<BulkShipment> bulkShipments = new ArrayList<>();

    public boolean canEdit() {
        return this.status == SinosureStatus.DRAFT;
    }

    public boolean canDelete() {
        return this.status == SinosureStatus.DRAFT;
    }

    public void effective() {
        AssertionUtils.must(this.status == SinosureStatus.DRAFT, "只有草稿可生效");
        this.status = SinosureStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == SinosureStatus.EFFECTIVE, "只有已生效可撤销");
        this.status = SinosureStatus.DRAFT;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.status == null) {
            this.status = SinosureStatus.DRAFT;
        }
    }
}
