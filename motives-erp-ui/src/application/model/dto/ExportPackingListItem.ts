export interface ExportPackingListItem {
  id?: number;
  exportPackingListId?: number;
  itemNo?: number;
  descriptionEn?: string;
  width?: string;
  composition?: string;
  quantity?: number;
  unitEn?: string;
  netWeight?: number;
  grossWeight?: number;
  measurement?: number;
  packageCount?: number;
  materialShipmentId?: number;
}