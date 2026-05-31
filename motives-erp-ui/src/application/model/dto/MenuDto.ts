export interface MenuDto {
  id?: number;
  parentId?: number;
  name?: string;
  path?: string;
  component?: string;
  sortOrder?: number;
  type?: string;
  perms?: string;
  status?: string;
  remark?: string;
  children?: MenuDto[];
}