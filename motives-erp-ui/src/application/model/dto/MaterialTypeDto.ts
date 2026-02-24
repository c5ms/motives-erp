export interface MaterialTypeDto {
  id?: number;
  parentId?: number;
  category?: string;
  name?: string;
  nature?: MaterialNature;
  description?: string;
  code?: string;
  path?: string;
}