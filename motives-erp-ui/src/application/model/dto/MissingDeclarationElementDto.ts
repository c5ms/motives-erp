export interface MissingDeclarationElementDto {
  type: 'BULK' | 'MATERIAL';
  entityId: number;
  entityCode: string;
  entityName: string;
  hsCode?: string;
  gdsModelDesc?: string;
  customsUnit?: string;
  domesticSource?: string;
}
