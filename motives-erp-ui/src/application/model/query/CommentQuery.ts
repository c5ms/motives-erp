import type { CommentBusinessTypeValue } from "@/application/model/enums/CommentBusinessType.ts";

export default interface CommentQuery {
  businessType: CommentBusinessTypeValue;
  businessId: number;
}
