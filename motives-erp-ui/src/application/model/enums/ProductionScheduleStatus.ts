/**
 * 生产排产状态
 *
 * 状态流转规则：
 * - DRAFT → EFFECTIVE：用户提交排产
 * - EFFECTIVE → CONTRACTED：合同生效后自动变更
 * - CONTRACTED → EFFECTIVE：合同撤销后自动回退
 *
 * 业务规则：
 * - DRAFT 状态：可编辑、可拆分、可删除
 * - EFFECTIVE 状态：禁止拆分，可签合同
 * - CONTRACTED 状态：禁止拆分、禁止取消
 */
export default {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '生效', type: 'warning' },
  CONTRACTED: { name: 'CONTRACTED', label: '已签合同', type: 'success' },
};
