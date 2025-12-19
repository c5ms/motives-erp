export default interface ProductionScheduleVo {
  id?: number;
  quantity?: number;
  status?: string;
  deliveryDate?: string;
  fabricArrivalDate?: string;
  unitPrice?: number;
  currency?: string;
  totalAmount?: number;
}
