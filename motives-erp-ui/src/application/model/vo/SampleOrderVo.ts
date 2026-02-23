import type { CustomerVo } from "./CustomerVo"
import type { StyleVo } from "./StyleVo"

export interface SampleOrderItemVo {
  color?: string;
  size?: string;
  quantity?: number | null;
  description?: string;
}

export interface SampleOrderVo {
  id?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleId?: number | null;
  style?: StyleVo | null;
  deliveryDate?: string | null;
  totalQuantity?: number | null;
  producedQuantity?: number | null;
  totalChargeAmount?: number;
  chargeCurrency?: string;
  status?: string;
  type?: string;
  result?: string;
  requirement?: string;
  remark?: string;
  items?: SampleOrderItemVo[];
}
