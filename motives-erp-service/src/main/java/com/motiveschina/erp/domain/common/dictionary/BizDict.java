package com.motiveschina.erp.domain.common.dictionary;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.StringMapConverter;
import com.motiveschina.erp.framework.dict.Dictionary;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;


/**
 * 业务字典
 * <li>用来动态管理一组业务字典，于业务代码无关，用来动态扩展业务数据分类属性</li>
 *
 * @see com.motiveschina.erp.framework.dict.Dictionary
 * @see com.motiveschina.erp.framework.dict.DictionaryReader
 */
@Entity
@Table(name = "com_biz_dict", uniqueConstraints = @UniqueConstraint(columnNames = {"dictionary", "code"}))
@Getter
@Setter
public class BizDict extends AbstractDomainRoot  {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode DUPLICATE_CODE = SimpleErrorCode.of("DUPLICATE_CODE", "同一字典下的编码不能重复");

    // 对应字典编码
    @Column(name = "dictionary", nullable = false, length = 100)
    private String dictionary;

    // 业务字典项编码
    @Column(name = "code", nullable = false, length = 100)
    private String code;

    // 业务字典
    @Column(name = "label", nullable = false, length = 200)
    private String label;

    // 业务字典项描述
    @Column(name = "description", length = 500)
    private String description;

    // 业务字典项扩展字段
    @Column(name = "extension", nullable = false, columnDefinition = "json")
    @Convert(converter = StringMapConverter.class)
    private Map<String, String> extension = new HashMap<>();

    // 状态：只有生效的数据可以被引用
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BizDictStatus status = BizDictStatus.DRAFT;

    public void enable() {
        AssertionUtils.must(this.status == BizDictStatus.DISABLED, INVALID_STATUS);
        this.status = BizDictStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == BizDictStatus.ENABLED, INVALID_STATUS);
        this.status = BizDictStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == BizDictStatus.DRAFT, INVALID_STATUS);
        this.status = BizDictStatus.ENABLED;
    }

}
