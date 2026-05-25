/**
 * 样料采购状态（执行域）
 */
export type SampleMaterialPurchaseStatus = 'PENDING_PURCHASE' | 'PURCHASED' | 'CANCELLED'

/**
 * 样料收货状态（执行域）
 */
export type SampleMaterialReceiveStatus = 'PENDING_RECEIVE' | 'RECEIVED' | 'COMPLETED'

/**
 * 样料采购状态显示配置
 */
export const SampleMaterialPurchaseStatusDisplay = {
  PENDING_PURCHASE: { name: 'PENDING_PURCHASE', label: '待采购', type: 'warning' },
  PURCHASED: { name: 'PURCHASED', label: '已采购', type: 'success' },
  CANCELLED: { name: 'CANCELLED', label: '已取消', type: 'danger' },
}

/**
 * 样料收货状态显示配置
 */
export const SampleMaterialReceiveStatusDisplay = {
  PENDING_RECEIVE: { name: 'PENDING_RECEIVE', label: '待收货', type: 'warning' },
  RECEIVED: { name: 'RECEIVED', label: '已收货', type: 'success' },
  COMPLETED: { name: 'COMPLETED', label: '已完成', type: 'success' },
}