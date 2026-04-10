import client from '@/framework/util/apiClient'
import type { MaterialTestRequestQuery } from '@/application/model/query/MaterialTestRequestQuery'
import type { MaterialTestRequestDto } from '@/application/model/dto/MaterialTestRequestDto'
import type { PageQuery, PageResult } from '@/framework/util/Query'

const materialTestRequestApi = {
  query(params: MaterialTestRequestQuery, page: PageQuery) {
    return client.get<PageResult<MaterialTestRequestDto>>(`MaterialTestRequest.query`, { ...params, ...page })
  },

  search(keyword: string, page: PageQuery) {
    return client.get<PageResult<MaterialTestRequestDto>>(`MaterialTestRequest.search`, { keyword, ...page })
  },

  getById(id: number) {
    return client.get<MaterialTestRequestDto>(`MaterialTestRequest.getById?id=${id}`)
  },

  save(dto: MaterialTestRequestDto) {
    return client.post<MaterialTestRequestDto>(`MaterialTestRequest.save`, dto)
  },

  delete(id: number) {
    return client.post(`MaterialTestRequest.delete?id=${id}`)
  },

  submit(id: number) {
    return client.post<MaterialTestRequestDto>(`MaterialTestRequest.submit?id=${id}`)
  },

  start(id: number) {
    return client.post<MaterialTestRequestDto>(`MaterialTestRequest.start?id=${id}`)
  },

  complete(id: number, reportNo: string, reportDate: string) {
    return client.post<MaterialTestRequestDto>(`MaterialTestRequest.complete?id=${id}&reportNo=${reportNo}&reportDate=${reportDate}`)
  },

  settle(id: number, settlementAmount: number) {
    return client.post<MaterialTestRequestDto>(`MaterialTestRequest.settle?id=${id}&settlementAmount=${settlementAmount}`)
  },

  revoke(id: number) {
    return client.post<MaterialTestRequestDto>(`MaterialTestRequest.revoke?id=${id}`)
  },
}

export default materialTestRequestApi
