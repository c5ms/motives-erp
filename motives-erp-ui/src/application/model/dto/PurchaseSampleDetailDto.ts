import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface PurchaseSampleDetailDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  applicationId?: number;
  devRequirement?: string;
  styleNo?: string;
  color?: string;
  samplePieceCount?: number;
  sampleConsumption?: number;
  consumptionUnit?: string;
  demandQuantity?: number;
  applicationQuantity?: number;
  category?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  materialNo?: string;
  deliveryDate?: string;
  settlementMethod?: string;
  invoiceType?: string;
  currency?: string;
  bulkUnitPrice?: number;
  sampleUnitPrice?: number;
  sampleFee?: number;
  smallBatchMachineFee?: number;
  dyeingSmallVatFee?: number;
  patternFee?: number;
  otherFee?: number;
  otherFeeDescription?: string;
  sampleFeeTotal?: number;
  sampleFeeApplicationAmount?: number;
  savedAmount?: number;
  remark?: string;
}