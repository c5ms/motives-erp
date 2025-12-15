import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type SalesOrderMaterialVo from "@/application/model/vo/SalesOrderMaterialVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type MaterialPlanStatus from "@/application/model/enums/MaterialPlanStatus.ts";
import type MaterialPlanType from "@/application/model/enums/MaterialPlanType.ts";
import type MaterialRequirementDto from "@/application/model/dto/MaterialRequirementDto.ts";

export default interface MaterialPlanDto {
  id?: number;
  materialId?: number;
  material?: MaterialVo;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  status?: keyof typeof MaterialPlanStatus;
  salesOrderMaterialId?: number;
  salesOrderMaterial?: SalesOrderMaterialVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  type?: keyof typeof MaterialPlanType;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  requirements?: MaterialRequirementDto[];
}

