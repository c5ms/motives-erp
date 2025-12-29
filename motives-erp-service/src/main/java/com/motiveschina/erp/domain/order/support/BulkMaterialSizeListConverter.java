package com.motiveschina.erp.domain.order.support;

import com.motiveschina.erp.domain.order.BulkMaterialSize;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkMaterialSizeListConverter extends AbstractObjectListConverter<BulkMaterialSize> {
}
