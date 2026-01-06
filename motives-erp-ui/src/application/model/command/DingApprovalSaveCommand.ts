export default interface DingApprovalSaveCommand {
  formType: string;
  formTypeName?: string;
  title?: string;
  multiTitle?: string;
  days?: number;
  date?: string;
  amount?: number;
  singleSelect?: string;
  multiSelect?: string[];
  attachments?: Array<Record<string, string>>;
  images?: Array<Record<string, string>>;
}

