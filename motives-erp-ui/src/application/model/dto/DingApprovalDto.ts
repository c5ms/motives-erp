export default interface DingApprovalDto {
  id?: number;
  version?: number;
  processInstanceId?: string;
  businessId?: string;
  title?: string;
  status?: string;
  originatorUserId?: string;
  originatorUserName?: string;
  originatorDeptName?: string;
  result?: string;
  bizAction?: string;
  fieldMap?: Record<string, string>;
  createAt?: string;
  finishTime?: string;
  updateAt?: string;
  waitExecutorUserIds?: string[];
  waitExecutorUserNames?: string[];
}

