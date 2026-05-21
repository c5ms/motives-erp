package com.motiveschina.erp.domain.inventory.transfer;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;


@Getter
@Setter
@Entity
@Table(name = "stock_transfer_order")
@FieldNameConstants
public class StockTransferOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StockTransferOrderStatus status = StockTransferOrderStatus.DRAFT;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 调出工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_factory_id")
    private Factory originalFactory;

    /**
     * 调入工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    public static StockTransferOrder create(OrderNo no) {
        StockTransferOrder transferOrder = new StockTransferOrder();
        transferOrder.setNo(no);
        transferOrder.setStatus(StockTransferOrderStatus.DRAFT);
        return transferOrder;
    }


}
