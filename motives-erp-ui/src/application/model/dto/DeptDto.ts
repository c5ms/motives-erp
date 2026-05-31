import type { DingDeptVo } from '../vo/DingDeptVo';

export interface DeptDto {
  id?: number;
  version?: number;
  deptCode?: string;
  name?: string;
  dingDeptId?: number;
  dingDept?: DingDeptVo;
  createdBy?: number;
  active?: boolean;
  type?: string;
}