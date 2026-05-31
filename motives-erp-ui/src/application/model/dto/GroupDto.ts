import type { DingDeptVo } from '../vo/DingDeptVo';

export interface GroupDto {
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