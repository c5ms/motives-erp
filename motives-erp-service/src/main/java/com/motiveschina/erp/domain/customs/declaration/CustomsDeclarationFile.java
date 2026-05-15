package com.motiveschina.erp.domain.customs.declaration;

import com.motiveschina.erp.domain.customs.CusDeclareHead;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "customs_declaration_file")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CustomsDeclarationFile extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customs_declaration_id", nullable = false)
    private CustomsDeclaration customsDeclaration;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType = DeliveryGoodType.BULK;

    @Column(name = "group_invoice_no", length = 100)
    private String groupInvoiceNo;

    @Column(name = "group_split_label", length = 100)
    private String groupSplitLabel;

    @Column(name = "group_eml_head_id")
    private Long groupEmlHeadId;

    @Column(name = "remark", length = 1000)
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cus_declare_head_id")
    private CusDeclareHead cusDeclareHead;
}