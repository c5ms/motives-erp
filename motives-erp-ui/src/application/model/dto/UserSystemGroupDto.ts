import type { SystemGroupVo } from '../vo/SystemGroupVo';

export interface UserSystemGroupDto {
  id?: number;
  version?: number;
  userId?: number;
  systemGroupId?: number;
  systemGroup?: SystemGroupVo;
  validFrom?: string;
  validTo?: string;
}