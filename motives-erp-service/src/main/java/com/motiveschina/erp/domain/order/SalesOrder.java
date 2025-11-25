package com.motiveschina.erp.domain.order;
import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Table(name = "sales_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrder extends AbstractDomainRoot {

    /**
     * 订单编号(系统生成)
     */
    @Column(name = "order_no", unique = true, length = 50)
    private String orderNo;

    /**
     * 订单日期
     */
    @Column(nullable = false, name = "order_date")
    private LocalDate orderDate;

    /**
     * 款号
     */
    @Column(nullable = false, length = 50)
    private String styleNo;

    /**
     * 预算项
     */
    //todo 有个字典配置项目，这里存对应key和值


    /**
     * 订单类型 内外贸
     */
    @Column(nullable = false, length = 20)
    private SalesOrderType orderType;

    /**
     * 订单样图
     */
    @Column (name = "image", length = 500)
    private String image;

    /**
     * 客户ID
     */
    @Column(name = "customer_id")
    private Long customerId;

    /**
     * 品名
     */
    @Column(name = "product_name", nullable = false, length = 50)
    private String productName;

    /**
     * 单价 -- 展示使用
     */
    @Column(name = "unit_price",nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /**
     * 币种 (人民币、美元等)
     */
    @Column(name = "currency", nullable = false, length = 20)
    private String currency;

    /**
     * 首件样交期日期
     */
    @Column (name = "first_sample_delivery_date", nullable = false)
    private LocalDate firstSampleDeliveryDate;

    /**
     * 船样交期日期
     */
    @Column(name = "ship_sample_delivery_date", nullable = false)
    private LocalDate shipSampleDeliveryDate;

    /**
     * 船样数量（可选）
     */
    @Column(name = "ship_sample_quantity")
    private Integer shipSampleQuantity;

    /**
     * 船样备注（可选）
     */
    @Column(length = 500, name = "ship_sample_remark")
    private String shipSampleRemark;

    /**
     * 大货交期日期 -- 展示使用
     */
    @Column(name = "bulk_delivery_date",nullable = false)
    private LocalDate bulkDeliveryDate;


    /**
     * 单位（如 件、套）
     */
    @Column (name = "unit")
    private String unit;

    /**
     * 大货尺码（分号分隔，如“S;M”）
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "bulk_sizes", columnDefinition = "JSON")
    private List<String> bulkSizes;


    /**
     *  颜色（分号分隔，如“红色;蓝色”）--根据分色明细数据汇总内容颜色字段
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<String> colors;

    /**
     * 大货件数总数（自动合计分色用量）
     */
    @Column(name = "bulk_quantity")
    private Integer bulkQuantity;

    /**
     * 季节（如“春”“秋”）
     */
    @Column(name="season", length = 50)
    private String season;

    /**
     * 价格条款（如FOB、CIF）
     */
    @Column(name = "price_term", length = 50)
    private String priceTerm;

    /**
     * 结汇方式（如 电汇TT、信用证LC”）
     */
    @Column(length = 50)
    private String settlementMethod;

    /**
     * 订单备注
     */
    @Column(length = 500)
    private String remark;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SalesOrderStatus status;

    /**
     * 订单明细列表
     */
    @OneToMany(mappedBy = "salesOrder")
    List<SalesOrderItem> salesOrderItem = Lists.newArrayList();

    /**
     * 物料列表
     */
    @OneToMany(mappedBy = "salesOrder")
    List<SalesOrderMaterial> salesOrderMaterialList = Lists.newArrayList();

    /**
     * 工艺说明
     */
    @OneToMany(mappedBy = "salesOrder")
    List<SalesOrderProcessDescription> salesOrderProcessDescriptionList = Lists.newArrayList();

    //todo 订单可能有各种附件
}
