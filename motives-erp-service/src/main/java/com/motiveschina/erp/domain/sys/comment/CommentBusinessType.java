package com.motiveschina.erp.domain.sys.comment;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * Comment business type
 */
public enum CommentBusinessType implements DomainEnum {
    BULK_ORDER,
    PURCHASE,
    PRODUCE,
    DELIVERY
}
