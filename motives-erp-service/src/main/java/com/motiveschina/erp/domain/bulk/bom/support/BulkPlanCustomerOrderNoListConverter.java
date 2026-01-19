package com.motiveschina.erp.domain.bulk.bom.support;

import com.motiveschina.erp.domain.bulk.bom.BulkPlanCustomerOrderNo;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanCustomerOrderNoListConverter extends AbstractObjectListConverter<BulkPlanCustomerOrderNo> {
}
