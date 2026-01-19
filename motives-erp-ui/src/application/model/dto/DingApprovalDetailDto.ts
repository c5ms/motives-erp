export default interface DingApprovalDetailDto {
  processInstanceId?: string;
  businessId?: string;
  title?: string;
  status?: string;
  originatorUserId?: string;
  originatorUserName?: string;
  originatorDeptName?: string;
  createTime?: number;
  finishTime?: number;
  formComponentValues?: Record<string, string>;
  operationRecords?: OperationRecordDto[];
  tasks?: TaskDto[];
  ccUsers?: CcUserDto[];
}

export interface OperationRecordDto {
  operationType?: string;
  userId?: string;
  userName?: string;
  date?: number;
  result?: string;
  remark?: string;
}

export interface TaskDto {
  taskId?: string;
  taskStatus?: string;
  taskResult?: string;
  dingUserId?: number;
  userId?: string;
  userName?: string;
  deptName?: string;
  createTime?: number;
  finishTime?: number;
}

export interface CcUserDto {
  userId?: string;
  userName?: string;
  avatar?: string;
}

