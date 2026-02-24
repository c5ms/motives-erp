export interface CommentDto {
  id?: number;
  businessType?: string;
  businessId?: number;
  parentId?: number;
  level?: CommentLevel;
  content?: string;
  isImportant?: CommentImportance;
  createBy?: number;
  createByName?: string;
  createByAvatar?: string;
  createAt?: string;
  updateAt?: string;
}
