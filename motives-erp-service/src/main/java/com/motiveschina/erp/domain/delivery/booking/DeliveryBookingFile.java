package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.domain.customs.sas.CusDeclareHead;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 订舱单据统一实体，仅持久化分组锚点与文件元数据，业务字段由出运明细等表在列表/导出时生成。
 * 可选关联 CusDeclareHead：生成订舱单据时可将数据写入 CusDeclareHead/CusDeclareGood 表结构，便于报关与导出。
 */
@Table(name = "delivery_booking_file")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryBookingFile extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_id", nullable = false)
    private DeliveryBooking deliveryBooking;

    /** 走货发票号 */
    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    /** 货物类型，对应分组来源 MATERIAL/BULK，用于与出运明细分组对齐 */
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

    /** 关联报关单表头（可选）：生成订舱单据时可使用 CusDeclareHead 相关表结构存储/导出 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cus_declare_head_id")
    private CusDeclareHead cusDeclareHead;

    /** 分组键中的 sourceType 字符串，与 goodType 对应：BULK/MATERIAL */
    public String getSourceType() {
        return goodType == null ? null : goodType.name();
    }

    public void setSourceType(String sourceType) {
        if (sourceType == null || sourceType.isBlank()) {
            this.goodType = null;
            return;
        }
        this.goodType = "MATERIAL".equalsIgnoreCase(sourceType) ? DeliveryGoodType.MATERIAL : DeliveryGoodType.BULK;
    }
}
