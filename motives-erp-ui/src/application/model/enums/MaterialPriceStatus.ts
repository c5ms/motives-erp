export enum MaterialPriceStatus {
  DRAFT = 'DRAFT',
  REVIEWING = 'REVIEWING',
  ENABLED = 'ENABLED',
  REJECTED = 'REJECTED',
}

export const MaterialPriceStatusLabels: Record<MaterialPriceStatus, string> = {
  [MaterialPriceStatus.DRAFT]: '草稿',
  [MaterialPriceStatus.REVIEWING]: '审批中',
  [MaterialPriceStatus.ENABLED]: '已生效',
  [MaterialPriceStatus.REJECTED]: '审批拒绝',
};

export function getMaterialPriceStatusLabel(status: MaterialPriceStatus): string {
  return MaterialPriceStatusLabels[status] || status;
}

export default {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  REVIEWING: { name: 'REVIEWING', label: '审批中', type: 'info' },
  ENABLED: { name: 'ENABLED', label: '已生效', type: 'success' },
  REJECTED: { name: 'REJECTED', label: '审批拒绝', type: 'danger' },
};