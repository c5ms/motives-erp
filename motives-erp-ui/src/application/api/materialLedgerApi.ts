import client from '@/framework/util/apiClient.ts';
import type { MaterialLedgerDto } from '@/application/model/dto/MaterialLedgerDto.ts';
import type { MaterialLedgerTransactionDto } from '@/application/model/dto/MaterialLedgerTransactionDto.ts';
import type { MaterialLedgerQuery } from '@/application/model/query/MaterialLedgerQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialLedgerApi = {
  query(params: MaterialLedgerQuery, page: PageQuery) {
    return client.get<PageResult<MaterialLedgerDto>>('materialLedger.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialLedgerDto>('materialLedger.getById', { id });
  },

  listTransactions(ledgerId: number) {
    return client.get<MaterialLedgerTransactionDto[]>('materialLedger.listTransactions', { ledgerId });
  },
};

export default materialLedgerApi;
