import client from '@/framework/util/apiClient';
import type { AmoebaConsolidatedCostReportDto } from '@/application/model/dto/AmoebaConsolidatedCostReportDto';
import type { FinancialCostReportQuery } from '@/application/model/query/FinancialCostReportQuery';

const amoebaConsolidatedCostReportApi = {
  query(params: FinancialCostReportQuery) {
    return client.get<AmoebaConsolidatedCostReportDto>('amoebaConsolidatedCostReport.query', params);
  }
};

export default amoebaConsolidatedCostReportApi;