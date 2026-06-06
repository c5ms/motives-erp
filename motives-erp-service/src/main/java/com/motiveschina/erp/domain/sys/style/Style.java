package com.motiveschina.erp.domain.sys.style;

import com.motiveschina.erp.domain.core.model.StyleCategory;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sys_style", uniqueConstraints = {
    @UniqueConstraint(name = "uk_customer_bulk_style_season_year", columnNames = {"customer_id", "bulk_style_no", "style_season", "style_year"})
})
@Getter
@Setter
@FieldNameConstants
public class Style extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "bulk_style_no", length = 100)
    private String bulkStyleNo;

    @Column(name = "dev_style_no", length = 100)
    private String devStyleNo;

    @Column(name = "style_season", length = 50)
    private String styleSeason;

    @Column(name = "style_year")
    private Integer styleYear;

    @Column(name = "style_name", length = 200)
    private String styleName;

    @Column(name = "product_name_cn", length = 200)
    private String productNameCn;

    @Column(name = "product_name_en", length = 200)
    private String productNameEn;

    @Column(name = "garment_unit", length = 20)
    private String garmentUnit;

    @Column(name = "style_description", length = 500)
    private String styleDescription;

    @Column(name = "remark", length = 2000)
    private String remark;

    /**
     * HS编码
     */
    @Column(name = "hs_code", length = 20)
    private String hsCode;

    /**
     * 规格型号描述（申报要素）
     */
    @Column(name = "gds_model_desc", length = 1000)
    private String gdsModelDesc;

    /**
     * 报关单位
     */
    @Column(name = "customs_unit", length = 20)
    private String customsUnit;

    /**
     * 境内货源地
     */
    @Column(name = "domestic_source", length = 200)
    private String domesticSource;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "style_image_file_id")
    private SysFile styleImageFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "style_category", length = 20)
    private StyleCategory styleCategory = StyleCategory.SUIT;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StyleStatus status = StyleStatus.DRAFT;

    public void enable() {
        this.status = StyleStatus.ENABLED;
    }

    public void disable() {
        this.status = StyleStatus.DISABLED;
    }

    public void submit() {
        this.status = StyleStatus.ENABLED;
    }
}
