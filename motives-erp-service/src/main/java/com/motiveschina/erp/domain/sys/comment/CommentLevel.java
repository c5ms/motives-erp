package com.motiveschina.erp.domain.sys.comment;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * Comment level: root comment or reply
 */
public enum CommentLevel implements DomainEnum {
    COMMENT,
    REPLY
}
