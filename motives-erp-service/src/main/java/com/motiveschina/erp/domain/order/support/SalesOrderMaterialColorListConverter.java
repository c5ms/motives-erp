package com.motiveschina.erp.domain.order.support;

import com.motiveschina.erp.domain.order.SalesOrderMaterialColor;
import com.motiveschina.erp.framework.core.jpa.AbstractListConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class SalesOrderMaterialColorListConverter extends AbstractListConverter<SalesOrderMaterialColor> {
}


