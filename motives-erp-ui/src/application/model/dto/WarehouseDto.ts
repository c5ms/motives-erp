import type { FactoryVo } from "@/application/model/vo/FactoryVo";
import type { ForwarderVo } from "@/application/model/vo/ForwarderVo";

export interface WarehouseDto {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  address?: string;
  addressEn?: string;
  contactName?: string;
  contactPhone?: string;
  remark?: string;
  type?: string;
  factoryId?: number | null;
  factory?: FactoryVo | null;
  forwarderId?: number | null;
  forwarder?: ForwarderVo | null;
  status?: string;
}
