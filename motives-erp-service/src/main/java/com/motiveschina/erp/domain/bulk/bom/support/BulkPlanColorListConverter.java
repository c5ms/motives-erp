package com.motiveschina.erp.domain.bulk.bom.support;

import com.motiveschina.erp.domain.bulk.bom.BulkPlanColor;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanColorListConverter extends AbstractObjectListConverter<BulkPlanColor> {
}
