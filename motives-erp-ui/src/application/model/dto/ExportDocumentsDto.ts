import type { ExportContract } from '@/application/model/dto/ExportContract.ts';
import type { ExportDeclaration } from '@/application/model/dto/ExportDeclaration.ts';
import type { ExportInvoice } from '@/application/model/dto/ExportInvoice.ts';
import type { ExportPackingList } from '@/application/model/dto/ExportPackingList.ts';

export interface ExportDocumentsDto {
  invoice?: ExportInvoice;
  packingList?: ExportPackingList;
  contract?: ExportContract;
  declaration?: ExportDeclaration;
}