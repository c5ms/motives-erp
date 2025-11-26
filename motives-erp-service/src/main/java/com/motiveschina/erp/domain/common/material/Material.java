package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "material")
@Getter
@Setter
public class Material extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "状态无效");

    /**
     * 类型 面料、辅料
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private MaterialCategory category;

    /**
     * 二级分类
     */
    @Column(name = "subcategory", nullable = false)
    private String subcategory;

    /**
     * 物料名称
     */
    @Column(name = "name")
    private String name;

    /**
     * 单位
     */
    @Column(name = "unit")
    private String unit;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MaterialStatus status = MaterialStatus.ENABLED;

    public void submit() {
        AssertionUtils.must(this.status == MaterialStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialStatus.ENABLED;
    }

    public void enable() {
        AssertionUtils.must(this.status == MaterialStatus.DISABLED, INVALID_STATUS);
        this.status = MaterialStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == MaterialStatus.ENABLED, INVALID_STATUS);
        this.status = MaterialStatus.DISABLED;
    }

}
