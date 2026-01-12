package com.motiveschina.erp.domain.plan.bulk.support;

import com.motiveschina.erp.domain.plan.bulk.BulkPlanCustomerOrderNo;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanCustomerOrderNoListConverter extends AbstractObjectListConverter<BulkPlanCustomerOrderNo> {
}
