package com.motiveschina.erp.domain.order.support;

import com.motiveschina.erp.domain.order.BulkMaterialColor;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkMaterialColorListConverter extends AbstractObjectListConverter<BulkMaterialColor> {
}
