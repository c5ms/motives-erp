package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SupplierMaterialStatus implements DomainEnum {
    /** 草稿中 */
    DRAFT,
    /** 已启用 */
    ENABLED,
    /** 已禁用 */
    DISABLED;
}
