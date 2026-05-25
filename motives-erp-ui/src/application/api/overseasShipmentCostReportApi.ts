import client from '@/framework/util/apiClient';
import type { OverseasShipmentCostReportDto } from '@/application/model/dto/OverseasShipmentCostReportDto';
import type { FinancialCostReportQuery } from '@/application/model/query/FinancialCostReportQuery';

const overseasShipmentCostReportApi = {
  query(params: FinancialCostReportQuery) {
    return client.get<OverseasShipmentCostReportDto>('overseasShipmentCostReport.query', params);
  }
};

export default overseasShipmentCostReportApi;