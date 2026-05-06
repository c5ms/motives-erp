import client from '@/framework/util/apiClient.ts'
import type { MaterialIntercompanyLedgerDto } from '@/application/model/dto/MaterialIntercompanyLedgerDto.ts'
import type { MaterialIntercompanyLedgerTransactionDto } from '@/application/model/dto/MaterialIntercompanyLedgerTransactionDto.ts'
import type { MaterialIntercompanyLedgerQuery } from '@/application/model/query/MaterialIntercompanyLedgerQuery.ts'
import type { PageQuery, PageResult } from '@/framework/util/Query.ts'

const materialIntercompanyLedgerApi = {
  query(params: MaterialIntercompanyLedgerQuery, page: PageQuery) {
    return client.get<PageResult<MaterialIntercompanyLedgerDto>>('materialIntercompanyLedger.query', { ...params, ...page })
  },

  getById(id: number) {
    return client.get<MaterialIntercompanyLedgerDto>('materialIntercompanyLedger.getById', { id })
  },

  listTransactions(ledgerId: number) {
    return client.get<MaterialIntercompanyLedgerTransactionDto[]>('materialIntercompanyLedger.listTransactions', { ledgerId })
  }
}

export default materialIntercompanyLedgerApi