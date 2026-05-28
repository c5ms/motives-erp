import type { SystemGroupVo } from '../vo/SystemGroupVo';

export interface DingUserDto {
  id?: number;
  userId?: string;
  unionId?: string;
  jobNumber?: string;
  hiredDate?: string;
  name?: string;
  avatar?: string;
  email?: string;
  mobile?: string;
  departmentName?: string;
  level1Dept?: string;
  level2Dept?: string;
  level3Dept?: string;
  deptManager?: string;
  directSupervisor?: string;
  directSupervisorId?: string;
  position?: string;
  officeLocation?: string;
  remark?: string;
  companyAge?: number;
  alias?: string;
  active?: boolean;
  lastLoginTime?: string;
  roleIds?: Array<number>;
  purchasePositionIds?: Array<number>;
  systemGroupIds?: number[];
  systemGroups?: SystemGroupVo[];
  systemGroupNames?: string;
  systemGroupValidFrom?: string;
  systemGroupValidTo?: string;
}
