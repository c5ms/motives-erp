export interface CommentDto {
  id?: number;
  orderNo?: string;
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
