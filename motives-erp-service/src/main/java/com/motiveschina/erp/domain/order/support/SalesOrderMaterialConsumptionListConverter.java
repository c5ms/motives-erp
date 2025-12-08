package com.motiveschina.erp.domain.order.support;

import com.motiveschina.erp.domain.order.SalesOrderMaterialConsumption;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class SalesOrderMaterialConsumptionListConverter extends AbstractObjectListConverter<SalesOrderMaterialConsumption> {


}
