package com.motiveschina.erp.domain.plan.material.support;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.material.MaterialPlanPurpose;

// this is an experimental functionality which will be implemented after release.
public interface ContractPending {

    Supplier getSupplier();

    String getCurrency();

    MaterialPlanPurpose getPurpose();

    MaterialCategory getCategory();

    MaterialSource getSource();

}
