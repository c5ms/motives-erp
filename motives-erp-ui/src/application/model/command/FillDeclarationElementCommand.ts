export interface FillDeclarationElementCommand {
  type: 'BULK' | 'MATERIAL';
  entityId: number;
  hsCode?: string;
  gdsModelDesc?: string;
  customsUnit?: string;
  domesticSource?: string;
}
