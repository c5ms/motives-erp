export interface DingDeptDto {
  id?: number;
  deptId?: number;
  parentId?: number;
  name?: string;
  children?: Array<DingDeptDto>;
}
