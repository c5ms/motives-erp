package com.motiveschina.erp.domain.plan.bulk.support;

import com.motiveschina.erp.domain.plan.bulk.BulkPlanSize;
import com.motiveschina.erp.domain.plan.bulk.BulkPlanSku;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanSizeListConverter extends AbstractObjectListConverter<BulkPlanSize> {
}
