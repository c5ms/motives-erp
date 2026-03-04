export interface ShareBillRequestQuery {
  no?: string;
  companyId?: number;
  forwarderId?: number;
  feeType?: string;
   payeeType?: string;
  advancePayment?: boolean;
  status?: string;
}

