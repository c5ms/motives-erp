import type { DingDeptVo } from '../vo/DingDeptVo';

export interface DeptDto {
  id?: number;
  version?: number;
  code?: string;
  name?: string;
  deptId?: number;
  dept?: DingDeptVo;
  createdBy?: number;
  active?: boolean;
  type?: string;
}