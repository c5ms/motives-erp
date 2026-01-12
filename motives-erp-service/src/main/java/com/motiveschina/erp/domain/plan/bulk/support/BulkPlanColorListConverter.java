package com.motiveschina.erp.domain.plan.bulk.support;

import com.motiveschina.erp.domain.plan.bulk.BulkPlanColor;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanColorListConverter extends AbstractObjectListConverter<BulkPlanColor> {
}
