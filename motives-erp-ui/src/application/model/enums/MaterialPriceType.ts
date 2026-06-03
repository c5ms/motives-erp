export enum MaterialPriceType {
  STANDARD = 'STANDARD',
  SPECIAL = 'SPECIAL',
  EXCLUSIVE = 'EXCLUSIVE',
}

export const MaterialPriceTypeLabels: Record<MaterialPriceType, string> = {
  [MaterialPriceType.STANDARD]: '标准价',
  [MaterialPriceType.SPECIAL]: '特价',
  [MaterialPriceType.EXCLUSIVE]: '独占价',
};

export function getMaterialPriceTypeLabel(type: MaterialPriceType): string {
  return MaterialPriceTypeLabels[type] || type;
}

export default {
  STANDARD: { name: 'STANDARD', label: '标准价', type: 'primary' },
  SPECIAL: { name: 'SPECIAL', label: '特价', type: 'warning' },
  EXCLUSIVE: { name: 'EXCLUSIVE', label: '独占价', type: 'danger' },
};