export interface DeptVo {
  id?: number;
  code?: string;
  name?: string;
  active?: boolean;
  type?: string;
  deptIds?: number[];
  depts?: Array<{ deptId?: number; name?: string }>;
}