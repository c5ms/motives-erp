export interface DingApprovalSaveCommand {
  formType?: string;
  formTypeName?: string;
  title?: string;
  multiTitle?: string;
  days?: number;
  date?: string;
  amount?: number;
  singleSelect?: string;
  multiSelect?: Array<string>;
}
