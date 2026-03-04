export interface ShareLogisticsBillDto {
  id?: number;
  deptId?: number;
  deptName?: string;
  customerId?: number;
  customerShortName?: string;
  forwarderId?: number;
  forwarderShortName?: string;
  waybillNo?: string;
  businessDate?: string;
  origin?: string;
  destination?: string;
  sender?: string;
  receiver?: string;
  chargeWeight?: string;
  actualWeight?: string;
  volume?: string;
  quantity?: number;
  feeType?: string;
  originalAmount?: number;
  discountAmount?: number;
  settleAmount?: number;
  status?: string;
}
