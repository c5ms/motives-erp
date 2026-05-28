export interface SystemGroupVo {
  id?: number;
  code?: string;
  name?: string;
  active?: boolean;
  deptIds?: number[];
  depts?: Array<{ deptId?: number; name?: string }>;
}