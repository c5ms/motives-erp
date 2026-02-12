package com.motiveschina.erp.domain.production.technic;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.LongListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "technic_manual")
@FieldNameConstants
public class TechnicManual extends AbstractDomainRoot {


    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no", length = 50)
    private String styleNo;

    @Column(name = "remark", length = 500)
    private String remark;

    @Lob
    @Column(name = "description")
    private String description;

    @Convert(converter = LongListConverter.class)
    @Column(name = "files", columnDefinition = "JSON")
    private List<Long> files = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TechnicManualStatus status = TechnicManualStatus.DRAFT;
}
