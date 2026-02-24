import type { CcUserDto } from '@/application/model/dto/CcUserDto.ts';
import type { OperationRecordDto } from '@/application/model/dto/OperationRecordDto.ts';
import type { TaskDto } from '@/application/model/dto/TaskDto.ts';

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
  formComponentValues?: Record<string, any><String, String>;
  operationRecords?: Array<OperationRecordDto>;
  tasks?: Array<TaskDto>;
  ccUsers?: Array<CcUserDto>;
}