import type { CustomerVo } from "../vo/CustomerVo";
import type { StyleVo } from "../vo/StyleVo";

export interface SampleOrderDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleId?: number | null;
  style?: StyleVo | null;
  deliveryDate?: string | null;
  remark?: string;
  roundNo?: string | null;
  requirement?: string;
  chargeCurrency?: string;
  status?: string;
  result?: string;
  type?: string;
  totalChargeAmount?: number;
  totalQuantity?: number | null;
  progress?: string;
  items?: SampleOrderItemDto[];
  charges?: SampleOrderChargeDto[];
  createAt?: string;
  updateAt?: string;
}

export interface SampleOrderItemDto {
  id?: number;
  color?: string;
  size?: string;
  quantity?: number | null;
  description?: string;
}

export interface SampleOrderChargeDto {
  id?: number;
  feeType?: string;
  amount?: number | null;
  remark?: string;
}
