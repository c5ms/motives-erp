export default interface BatchCreateMaterialScheduleCommand {
  items: MaterialScheduleItem[];
}

export interface MaterialScheduleItem {
  planId: number;
  quantity?: number;
  unitPrice?: number;
  deliveryDate?: string;
  currency?: string;
  remark?: string;
}

