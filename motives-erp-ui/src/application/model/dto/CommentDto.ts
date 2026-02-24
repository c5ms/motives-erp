export interface CommentDto {
  id?: number;
  businessType?: string;
  businessId?: number;
  parentId?: number;
  level?: string;
  content?: string;
  isImportant?: string;
  createBy?: number;
  createByName?: string;
  createByAvatar?: string;
  createAt?: string;
  updateAt?: string;
}