import type { BulkShipmentCostDetailDto } from '@/application/model/dto/BulkShipmentCostDetailDto.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { OtherFeeSimpleDto } from '@/application/model/dto/OtherFeeSimpleDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface BulkCostDto {
  id?: number;
  no?: string;
  styleId?: number;
  style?: Partial<StyleDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  materialCost?: number;
  processingCost?: number;
  shippingCost?: number;
  commissionCost1?: number;
  commissionCost2?: number;
  commissionRate1?: number;
  commissionRate2?: number;
  totalCost?: number;
  materialCostUsd?: number;
  processingCostUsd?: number;
  taxCostUsd?: number;
  totalCostUsd?: number;
  coreCostUsd?: number;
  customsAcceptanceDate?: string;
  otherCost?: number;
  materialShipmentCostUsd?: number;
  foreignExchangeAmount?: number;
  profit?: number;
  profitRate?: number;
  totalShipQuantity?: number;
  status?: string;
  exchangeRates?: Array<CurrencyExchangeRateDto>;
  shipments?: Array<BulkShipmentDto>;
  shippingCostDetails?: Array<BulkShipmentCostDetailDto>;
  otherFeeDetails?: Array<OtherFeeSimpleDto>;
  createAt?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    revoke?: boolean;
    delete?: boolean;
  };
}
