package com.motiveschina.erp.domain.bulk.material;

import lombok.Data;

import java.io.Serializable;

@Data
public class BulkMaterialSkuConfig implements Serializable {

    private String skuCode;

    private Long materialId;

}
