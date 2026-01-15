export default interface MaterialTypeDto {
  id?: number;
  parentId?: number;
  category?: string;
  name?: string;
  nature?: string;
  description?: string;
  code?: string;
  children?: MaterialTypeDto[];
}
