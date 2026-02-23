export interface DingApprovalExecuteCommand {
  processInstanceId: string;
  result: 'agree' | 'refuse';
  remark?: string;
}

