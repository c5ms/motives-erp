package com.motiveschina.erp.domain.order.support;

import com.motiveschina.erp.domain.order.SalesOrderMaterialSize;
import com.motiveschina.erp.framework.core.jpa.AbstractListConverter;
import jakarta.persistence.Converter;

@Converter
public class SalesOrderMaterialSizeListConverter extends AbstractListConverter<SalesOrderMaterialSize> {
}


