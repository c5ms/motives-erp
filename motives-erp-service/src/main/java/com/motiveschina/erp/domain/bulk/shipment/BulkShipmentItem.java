package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "bulk_shipment_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentItem extends AbstractDomainRoot {

    /**
     * 大货出运
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id", nullable = false)
    private BulkShipment bulkShipment;

    /**
     * 尺码
     */
    @Column (name = "size",  length = 50)
    private String size;

    /**
     * 总数量
     */
    @Column (name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 备注
     */
    @Column (name = "remark", length = 100)
    private String remark;

}
