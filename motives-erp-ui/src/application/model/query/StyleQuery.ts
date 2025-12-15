import StyleStatus from "@/application/model/enums/StyleStatus.ts";

export default interface StyleQuery {
  customerId?: number;
  styleNo?: string;
  styleName?: string;
  status?: keyof typeof StyleStatus;
}
