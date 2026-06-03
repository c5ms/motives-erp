export interface ExportOrderVo {
  id?: number;
  no?: string;
  finalCustomerId?: number;
  finalCustomerShortName?: string;
  goodType?: string;
  shipDate?: string;
  invoiceNos?: string[];
  portOfLoading?: string;
  portOfDestination?: string;
  totalPlanQuantity?: number;
  totalStockedQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalVolume?: number;
  totalValue?: number;
  remark?: string;
  status?: string;
}