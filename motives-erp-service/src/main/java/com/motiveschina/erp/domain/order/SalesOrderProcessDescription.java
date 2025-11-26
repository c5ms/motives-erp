package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;


@Table(name = "sales_order_process_description")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderProcessDescription extends AbstractDomainRoot {

    /**
     * 主订单ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false,referencedColumnName = "id")
    private SalesOrder salesOrder;

    /**
     * 工艺说明描述
     */
    @Column (name = "description", length = 500)
    private String description;

    /**
     * 工艺说明文件
     */
    @Column (name = "image", length = 500)
    private String image;
}
