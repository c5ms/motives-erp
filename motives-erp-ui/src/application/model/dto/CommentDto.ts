import type { CommentBusinessTypeValue } from "@/application/model/enums/CommentBusinessType.ts";
import type { CommentImportanceValue } from "@/application/model/enums/CommentImportance.ts";
import type { CommentLevelValue } from "@/application/model/enums/CommentLevel.ts";

export default interface CommentDto {
  id?: number;
  businessType?: CommentBusinessTypeValue;
  businessId?: number;
  parentId?: number;
  level?: CommentLevelValue;
  content?: string;
  isImportant?: CommentImportanceValue;
  createBy?: number;
  createByName?: string;
  createByAvatar?: string;
  createAt?: string;
  updateAt?: string;
}
