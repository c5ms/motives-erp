import client from '@/framework/util/apiClient';
import type { FinancialCostReportDto } from '@/application/model/dto/FinancialCostReportDto';
import type { FinancialCostReportQuery } from '@/application/model/query/FinancialCostReportQuery';

const financialCostReportApi = {
  query(params: FinancialCostReportQuery) {
    return client.get<FinancialCostReportDto>('financialCostReport.query', params);
  }
};

export default financialCostReportApi;