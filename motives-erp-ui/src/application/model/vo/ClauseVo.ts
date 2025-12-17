import type ClauseType from "../enums/ClauseType";

export default interface ClauseVo {
  id?: number;
  name?: string;
  type?: keyof typeof ClauseType;
  content?: string;
}
