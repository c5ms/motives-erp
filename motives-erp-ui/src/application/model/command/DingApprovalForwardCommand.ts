export default interface DingApprovalForwardCommand {
  processInstanceId: string;
  toUserId: string;
  remark?: string;
}

