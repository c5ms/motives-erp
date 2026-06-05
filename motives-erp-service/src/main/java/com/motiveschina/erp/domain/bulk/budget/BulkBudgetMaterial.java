package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "bulk_budget_material")
@Getter
@Setter
public class BulkBudgetMaterial extends AbstractDomainRoot {

    // 物料分类
    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private MaterialCategory category;

    // 预算单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id")
    private BulkBudget budget;

    /**
     * 用途
     */
    @Column(name = "purpose")
    private String purpose;

    // 物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 用料名称
    @Column(name = "name", length = 200)
    private String name;

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 单耗（每个订单单位需要的物料数量）
    @Column(name = "consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal consumption;

    // 物料品号
    @Column(name = "material_code", length = 200)
    private String materialCode;

    // 物料名称
    @Column(name = "material_name", length = 200)
    private String materialName;

    // 物料颜色
    @Column(name = "material_color", length = 100)
    private String materialColor;

    // 物料规格
    @Column(name = "material_specification", length = 200)
    private String materialSpecification;

    // 使用单位（业务字典）
    @Column(name = "use_unit", length = 50)
    private String useUnit;

    // 转换比率
    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    // 采购单价
    @Column(name = "purchase_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchasePrice;

    // 采购币种
    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    // 去税原币金额
    @Column(name = "amount_excluding_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountExcludingTax;

    // 含税金额
    @Column(name = "amount_including_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountIncludingTax;

    // 美元去税金额
    @Column(name = "usd_amount_excluding_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal usdAmountExcludingTax;

    // 美元含税金额
    @Column(name = "usd_amount_including_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal usdAmountIncludingTax;

    // 税率
    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate;

    // 汇率
    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    public void tidy() {
        setExchangeRate(budget.getExchangeRate());
        setTaxRate(budget.getTaxRate());

        if (consumption == null || null == purchasePrice) {
            setAmountExcludingTax(BigDecimal.ZERO);
            setAmountIncludingTax(BigDecimal.ZERO);
            setUsdAmountExcludingTax(BigDecimal.ZERO);
            setUsdAmountIncludingTax(BigDecimal.ZERO);
            return;
        }

        // 公式：含税金额 = 单耗 × 采购单价 ÷ 转换比率
        BigDecimal includeTax = consumption.multiply(purchasePrice).divide(conversionRate, RoundingMode.HALF_UP);
        setAmountIncludingTax(includeTax);

        // 规则：只有采购币种是人民币才进行去税计算，其他币种不去税
        if (Money.isRmb(purchaseCurrency)) {
            // 公式：去税原币金额 = 含税金额 ÷ (1 + 税率)
            BigDecimal excludeTax = includeTax.divide(BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP)), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            setAmountExcludingTax(excludeTax);
        } else {
            // 规则：美元等其他币种发票不含税，直接使用含税金额作为去税原币金额
            setAmountExcludingTax(includeTax);
        }

        // 换算汇率后结果
        // 如果采购币种是美元，则不需要转换，直接使用原值
        // 如果采购币种不是美元（如人民币），则需要根据汇率转换
        if (Money.USD.equalsIgnoreCase(purchaseCurrency)) {
            setUsdAmountExcludingTax(getAmountExcludingTax());
            setUsdAmountIncludingTax(getAmountIncludingTax());
        } else {
            if (exchangeRate != null && exchangeRate.compareTo(BigDecimal.ZERO) > 0) {
                setUsdAmountExcludingTax(getAmountExcludingTax().divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
                setUsdAmountIncludingTax(getAmountIncludingTax().divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            } else {
                setUsdAmountExcludingTax(BigDecimal.ZERO);
                setUsdAmountIncludingTax(BigDecimal.ZERO);
            }
        }
    }

}

