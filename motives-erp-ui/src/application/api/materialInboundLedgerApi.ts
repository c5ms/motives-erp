import client from '@/framework/util/apiClient.ts';
import type { MaterialInboundLedgerDto } from '@/application/model/dto/MaterialInboundLedgerDto.ts';
import type { MaterialInboundLedgerTransactionDto } from '@/application/model/dto/MaterialInboundLedgerTransactionDto.ts';
import type { MaterialInboundLedgerQuery } from '@/application/model/query/MaterialInboundLedgerQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialInboundLedgerApi = {
  query(params: MaterialInboundLedgerQuery, page: PageQuery) {
    return client.get<PageResult<MaterialInboundLedgerDto>>('materialInboundLedger.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialInboundLedgerDto>('materialInboundLedger.getById', { id });
  },

  listTransactions(ledgerId: number) {
    return client.get<MaterialInboundLedgerTransactionDto[]>('materialInboundLedger.listTransactions', { ledgerId });
  },
};

export default materialInboundLedgerApi;
