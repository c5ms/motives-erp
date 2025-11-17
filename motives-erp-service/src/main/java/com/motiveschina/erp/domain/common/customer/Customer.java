package com.motiveschina.erp.domain.common.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.google.common.collect.Lists;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
//@Table(name = "common_customer")
@FieldNameConstants
public class Customer  {

    //todo 缺少公共属性定义，如 ID 创建时间、更新时间、创建人、更新人
    /**
     * 客户代码（核心唯一标识,由经营管理部分配）// 非空、唯一
     */
    @Column(name = "customer_code", nullable = false, unique = true)
    private String customerCode;

    /**
     * 发展日期 yyyy-MM-dd
     */
    @Column(name = "development_date")
    private LocalDateTime developmentDate;

    /**
     * 客户名称-中文
     */
    @Column(name = "customer_name_cn")
    private String customerNameCn;

    /**
     * 客户名称-英文
     */
    @Column(name = "customer_name_en")
    private String customerNameEn;

    /**
     * 客户简称
     */
    @Column(name = "short_name")
    private String shortName;

    /**
     * 所属地区ID
     */
    @Column(name = "region_id")
    private Long regionId;

    /**
     * 所属地区名称
     */
    @Column(name = "region_name")
    private String regionName;

    /**
     * 地址 -中文
     */
    @Column(name = "address_cn")
    private String addressCn;

    /**
     * 地址 -英文
     */
    @Column(name = "address_en")
    private String addressEn;

    /**
     * 联系电话
     */
    @Column(name = "phone")
    private String phone;

    /**
     * 电子邮件
     */
    @Column(name = "email")
    private String email;

    /**
     * 成立日期
     */
    @Column(name = "establishment_date")
    private LocalDateTime establishmentDate;


    /**
     * 分管部门ID
     */
    @Column(name = "department_id")
    private Long departmentId;

    /**
     * 分管部门名称
     */
    @Column(name = "department_name")
    private String departmentName;

    /**
     * 网址
     */
    //todo : 是否考虑作废？
    @Column(name = "website")
    private String website;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 支付方式 DDP
     */
    @Column(name = "payment_method")
    private String paymentMethod;

    /**
     * 账期
     */
    @Column(name = "account_period")
    private Integer accountPeriod;

    /**
     * 付款条款
     */
    @Column(name = "付款条款")
    private String paymentTerm;

    /**
     * 银行名称
     */
    @Column(name = "银行名称")
    private String bankName;

    /**
     * 银行账号
     */
    @Column(name = "银行账号")
    private String accountNumber;
    /**
     * 银行地址
     */
    @Column(name = "银行地址")
    private String bankAddress;

    /**
     * 是否投保
     */
    @Column(name = "is_insured")
    private Boolean isInsured;

    /**
     *  保险公司ID
     */
    @Column(name = "insurance_company_id")
    private String insuranceCompanyId;

    /**
     *  保险公司名称
     */
    @Column(name = "insurance_company")
    private String insuranceCompany;

    /**
     *  保险公司买方代码
     */
    @Column(name = "insurance_buyer_Code")
    private String insuranceBuyerCode;

    /**
     * 保险投保比例
     */
    @Column(name = "insurance_ratio", precision = 10, scale = 2)
    private BigDecimal insuranceRatio;

    /**
     * 保险生效额度
     */
    @Column(name = "insurance_limit", precision = 20, scale = 2)
    private BigDecimal insurance_limit;

    /**
     * 停用标志 （1=未停用，2=已停用）
     */
    //todo 在商榷 是否使用枚举
    @Column(name = "status")
    private Integer status;

    /**
     * 停用时间
     */
    @Column(name = "disable_time")
    private LocalDateTime disableTime;

    /**
     * 删除标识
     */
    @Column(name = "is_deleted")
    private boolean deleted = false;

    /**
     * 联系人信息
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "customer")
    private List<CustomerContact> contacts = Lists.newArrayList();

    //todo 讨论系统是否需要维护  币种 开发渠道 开发渠道说明  年营业额 注册资金  自营品牌  公司类型  **验货要求 验货具体要求 具体厂家要求 (验货情况、自由品牌、开发渠道都在备注里)
    //todo 创建一对多的附件结构 （是否上系统?）


}
