import client from '@/framework/util/apiClient';
import type { PurchaseTestingFeeReportDto } from '@/application/model/dto/PurchaseTestingFeeReportDto';
import type { PurchaseTestingFeeReportQuery } from '@/application/model/query/PurchaseTestingFeeReportQuery';

const purchaseTestingFeeReportApi = {
  query(params: PurchaseTestingFeeReportQuery) {
    return client.get<PurchaseTestingFeeReportDto>('purchaseTestingFeeReport.query', params);
  }
};

export default purchaseTestingFeeReportApi;