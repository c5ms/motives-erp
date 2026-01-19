package com.motiveschina.erp.domain.purchase.plan.support;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanPurpose;

// this is an experimental functionality which will be implemented after release.
public interface ContractPending {

    Supplier getSupplier();

    String getCurrency();

    MaterialPlanPurpose getPurpose();

    MaterialCategory getCategory();

    MaterialSource getSource();

}
