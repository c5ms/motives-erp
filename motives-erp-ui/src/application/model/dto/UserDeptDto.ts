import type { DeptVo } from '../vo/DeptVo';

export interface UserDeptDto {
  id?: number;
  version?: number;
  userId?: number;
  deptIds?: number[];
  depts?: DeptVo[];
  validFrom?: string;
  validTo?: string;
}