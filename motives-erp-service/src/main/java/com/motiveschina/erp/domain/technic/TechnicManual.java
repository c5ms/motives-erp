package com.motiveschina.erp.domain.technic;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.LongListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "状态无效");

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no", length = 50)
    private String styleNo;

    @Column(name = "remark", length = 500)
    private String remark;

    @Lob
    @Column(name = "tech_description", columnDefinition = "text")
    private String techDescription;

    @Convert(converter = LongListConverter.class)
    @Column(name = "attachments", columnDefinition = "JSON")
    private List<Long> attachments = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TechnicManualStatus status = TechnicManualStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == TechnicManualStatus.DRAFT, INVALID_STATUS);
        this.status = TechnicManualStatus.EFFECTIVE;
    }

}
