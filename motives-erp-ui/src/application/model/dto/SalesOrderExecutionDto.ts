import type {CustomerVo} from "../vo/CustomerVo";
import type {SalesOrderMaterialDto} from "./SalesOrderMaterialDto";

export interface SalesOrderExecutionDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  name?: string;
  status?: string;
  budgetStatus?: string;
  remark?: string;
  sizes?: string[];
  colors?: string[];
  materialDemandCount?: number;
  materialCompletedCount?: number;
  fabrics?: SalesOrderMaterialDto[];
  accessories?: SalesOrderMaterialDto[];
  createAt?: string;
  updateAt?: string;
}

