export interface DingApprovalDetailDto {
  processInstanceId?: string;
  businessId?: string;
  title?: string;
  processName?: string;
  status?: string;
  originatorUserId?: string;
  originatorUserName?: string;
  originatorDeptName?: string;
  createTime?: number;
  finishTime?: number;
  formComponentValues?: Record<string, string>;
  operationRecords?: Array<OperationRecordDto>;
  tasks?: Array<TaskDto>;
  ccUsers?: Array<CcUserDto>;
  businessOrderId?: number;
  businessOrderNo?: string;
  businessOrderType?: string;
}

export interface CcUserDto {
  userId?: string;
  userName?: string;
  avatar?: string;
}

export interface OperationRecordDto {
  operationType?: string;
  userId?: string;
  userName?: string;
  avatar?: string;
  deptName?: string;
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
  avatar?: string;
  deptName?: string;
  createTime?: number;
  finishTime?: number;
}
