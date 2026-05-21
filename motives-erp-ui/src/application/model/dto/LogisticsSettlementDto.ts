import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { LogisticsAcceptanceDto } from '@/application/model/dto/LogisticsAcceptanceDto.ts';
import type { LogisticsSettlementFeeDto } from '@/application/model/dto/LogisticsSettlementFeeDto.ts';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';

export interface LogisticsSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  logisticsAcceptanceId?: number;
  logisticsAcceptance?: Partial<LogisticsAcceptanceDto>;
  payerId?: number;
  payer?: Partial<CompanyDto>;
  payeeId?: number;
  payee?: Partial<ForwarderDto>;
  currency?: string;
  status?: string;
  totalAmount?: number;
  settlementFees?: Array<LogisticsSettlementFeeDto>;
  remark?: string;
  invoiceRemark?: string;
  settlementDate?: string;
  settler?: string;
  paymentRequestId?: number;
  isPaid?: boolean;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
    createPaymentRequest?: boolean;
  };
}
