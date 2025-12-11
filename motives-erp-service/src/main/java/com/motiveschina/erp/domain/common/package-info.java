/**
 * Common Domain - 共享内核
 * <p>
 * 本包下的实体是系统的基础数据，采用"共享内核"（Shared Kernel）模式设计，
 * 可以被其他业务域（order、plan、purchase等）直接使用 JPA 实体关联引用。
 * <p>
 * <p>
 * 设计原则：
 * <ul>
 *   <li>这些实体变化频率低，主要是只读引用</li>
 *   <li>使用 {@code @ManyToOne(fetch = FetchType.LAZY)} 避免性能问题</li>
 *   <li>只有数据处于启用状态（ {@code  ENABLED} ）才可以被其他业务域引用</li>
 *   <li>已经启用的数据删除操作应使用软删除（status字段）而不是物理删除</li>
 *   <li>不应设置级联删除（CascadeType.REMOVE），避免跨聚合的级联问题</li>
 * </ul>
 * <p>
 * 与其他业务域聚合根的区别：
 * <ul>
 *   <li>common 域的实体：可以使用 JPA 实体关联（@ManyToOne）</li>
 *   <li>其他业务域的聚合根（如 SalesOrder、PurchaseOrder）：应使用 ID 引用（Long 类型字段）</li>
 * </ul>
 * <p>
 * 使用示例：
 * <pre>
 * // ✅ 正确：引用 common 域实体
 * {@code @ManyToOne(fetch = FetchType.LAZY)}
 * private Material material;
 *
 * // ✅ 正确：引用其他业务域聚合根
 * {@code @Column(name = "sales_order_id")}
 * private Long salesOrderId;
 * </pre>
 * <p>
 * 注意事项：
 * <ul>
 *   <li>如果未来需要拆分为微服务，common 域需要独立部署，此时需要重构为 ID 引用 + 应用层查询</li>
 *   <li>删除 common 域实体前，需要检查是否有其他域正在引用</li>
 *   <li>避免在 common 域实体上设置级联操作（CascadeType），保持聚合边界清晰</li>
 * </ul>
 */
package com.motiveschina.erp.domain.common;
