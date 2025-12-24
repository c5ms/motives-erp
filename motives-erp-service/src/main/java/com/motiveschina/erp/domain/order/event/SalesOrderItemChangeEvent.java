package com.motiveschina.erp.domain.order.event;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.framework.core.DomainEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class SalesOrderItemChangeEvent  implements DomainEvent {

    private final  SalesOrder salesOrder;
    private final  List<SalesOrderItem> changedItems;
    private final  List<SalesOrderItem> deletedItems;

    public static SalesOrderItemChangeEvent of(SalesOrder salesOrder, List<SalesOrderItem> changedItems,List<SalesOrderItem> deletedItems){
        return new SalesOrderItemChangeEvent(salesOrder,changedItems, deletedItems);
    }

    public static SalesOrderItemChangeEvent changed(SalesOrder salesOrder, List<SalesOrderItem> changedItems){
        return new SalesOrderItemChangeEvent(salesOrder,changedItems, new ArrayList<>());
    }

    public static SalesOrderItemChangeEvent deleted(SalesOrder salesOrder, List<SalesOrderItem> deletedItems){
        return new SalesOrderItemChangeEvent(salesOrder,new ArrayList<>(), deletedItems);
    }

}
