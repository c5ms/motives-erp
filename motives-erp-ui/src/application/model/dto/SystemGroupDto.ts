import type { SystemGroupVo } from '../vo/SystemGroupVo';

export interface SystemGroupDto {
  id?: number;
  version?: number;
  code?: string;
  name?: string;
  deptIds?: number[];
  depts?: Array<{ deptId?: number; name?: string }>;
  createdBy?: number;
  autoCreated?: boolean;
  active?: boolean;
}