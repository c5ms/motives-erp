/**
 * 生产排产状态
 *
 * 状态流转规则：
 * - DRAFT → EFFECTIVE：用户提交排产
 * - EFFECTIVE → CONTRACTED：合同生效后自动变更
 * - * → TRANSFERRED：调厂审批通过后
 * - TRANSFERRED → EFFECTIVE：撤销调厂后恢复
 *
 * 业务规则：
 * - DRAFT 状态：可编辑、可拆分、可删除
 * - EFFECTIVE 状态：禁止拆分（必须走调厂），可签合同
 * - CONTRACTED 状态：禁止拆分、禁止取消，可调厂
 * - TRANSFERRED 状态：禁止所有操作
 */
export default {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '生效', type: 'warning' },
  CONTRACTED: { name: 'CONTRACTED', label: '已签合同', type: 'success' },
  TRANSFERRED: { name: 'TRANSFERRED', label: '已调厂', type: 'danger' },
};
