package com.motiveschina.erp.domain.bulk.bom.support;

import com.motiveschina.erp.domain.bulk.bom.BulkPlanSize;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanSizeListConverter extends AbstractObjectListConverter<BulkPlanSize> {
}
