import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialSampleOrderItemDto {
  id?: number;
  devRequirement?: string;
  color?: string;
  sampleQty?: number;
  unitConsumption?: number;
  useUnit?: string;
  demandQty?: number;
  applyQty?: number;
  sampleCategory?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  materialCode?: string;
  deliveryDate?: string;
  settlementMethod?: string;
  invoiceType?: string;
  currency?: string;
  bulkUnitPrice?: number;
  sampleUnitPrice?: number;
  sampleFee?: number;
  pilotRunFee?: number;
  plateFee?: number;
  otherFee?: number;
  savedAmount?: number;
  sampleFeeTotal?: number;
  sampleFeeApplyAmount?: number;
  remark?: string;
}
