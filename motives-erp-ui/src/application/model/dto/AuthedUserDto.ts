import type { PurchaseRoleDto } from "@/application/model/dto/PurchaseRoleDto.ts";

export interface AuthedUserDto {
  id?: number;
  avatar?: string;
  departmentId?: number;
  departmentName?: string;
  nick?: string;
  email?: string;
  mobile?: string;
  purchaseRoleIds?: Array<number>;
  purchaseRoles?: Array<PurchaseRoleDto>;
}