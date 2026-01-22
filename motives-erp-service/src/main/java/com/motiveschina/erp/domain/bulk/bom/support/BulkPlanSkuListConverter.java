package com.motiveschina.erp.domain.bulk.bom.support;

import com.motiveschina.erp.domain.bulk.bom.BulkBomSku;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkPlanSkuListConverter extends AbstractObjectListConverter<BulkBomSku> {
}
