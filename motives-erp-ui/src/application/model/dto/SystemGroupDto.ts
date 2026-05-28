import type { DingDeptVo } from '../vo/DingDeptVo';

export interface SystemGroupDto {
  id?: number;
  version?: number;
  code?: string;
  name?: string;
  deptId?: number;
  dept?: DingDeptVo;
  createdBy?: number;
  autoCreated?: boolean;
  active?: boolean;
}