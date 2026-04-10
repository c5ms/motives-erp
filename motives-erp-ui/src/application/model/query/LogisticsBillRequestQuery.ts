export interface LogisticsBillRequestQuery {
  no?: string;
  forwarderId?: number;
  feeType?: string;
  payeeType?: string;
  advancePayment?: boolean;
  status?: string;
  currency?: string;
  paymentStatus?: string; // UNPAID | PARTIAL_PAID | PAID
}
