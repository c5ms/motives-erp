export default interface DingApprovalSaveCommand {
  title?: string;
  multiTitle?: string;
  days?: number;
  date?: string;
  amount?: number;
  attachments?: Array<Record<string, string>>;
  images?: Array<Record<string, string>>;
}

