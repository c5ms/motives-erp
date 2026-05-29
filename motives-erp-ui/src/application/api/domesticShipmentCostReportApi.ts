import client from '@/framework/util/apiClient';
import type { DomesticShipmentCostReportDto } from '@/application/model/dto/DomesticShipmentCostReportDto';
import type { FinancialCostReportQuery } from '@/application/model/query/FinancialCostReportQuery';

const domesticShipmentCostReportApi = {
  query(params: FinancialCostReportQuery) {
    return client.get<DomesticShipmentCostReportDto>('domesticShipmentCostReport.query', params);
  }
};

export default domesticShipmentCostReportApi;