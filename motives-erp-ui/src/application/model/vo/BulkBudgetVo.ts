export interface BulkBudgetVo {
  id?: number;
  no?: string;
  status?: 'DRAFT' | 'EFFECTIVE' | 'REVOKED';
}
