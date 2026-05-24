package com.motiveschina.erp.domain.shipment.customs;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareHead;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "customs_acceptance_file")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CustomsAcceptanceFile extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "export_order_id")
    private ExportOrder exportOrder;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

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
