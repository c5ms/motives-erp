import SampleCategory from '@/application/model/enums/SampleCategory';
import ApplicationCategory from '@/application/model/enums/ApplicationCategory';
import type { PurchaseSampleDetailDto } from '@/application/model/dto/PurchaseSampleDetailDto';

export type SampleCategoryType = typeof SampleCategory[keyof typeof SampleCategory];
export type ApplicationCategoryType = typeof ApplicationCategory[keyof typeof ApplicationCategory];

export interface PurchaseSampleApplicationSimpleDto {
  id: number;
  no: string;
  sampleCategory: SampleCategoryType;
  applicationCategory: ApplicationCategoryType;
  supplierId: number;
  supplierName: string;
  currency: string;
  totalAmount: number;
  purchaseManager: string;
  details?: PurchaseSampleDetailDto[];
}