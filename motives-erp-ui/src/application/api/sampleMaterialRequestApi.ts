import client from '@/framework/util/apiClient.ts'
import type { SampleMaterialRequestDto } from '@/application/model/dto/SampleMaterialRequestDto'
import type { SampleMaterialRequestType, SampleMaterialRequestStatus, MaterialCategory } from '@/application/model/dto/SampleMaterialRequestDto'
import type { PageQuery, PageResult } from '@/framework/util/Query.ts'

const sampleMaterialRequestApi = {
  create(sampleOrderId: number, sampleBomId: number, requestType: SampleMaterialRequestType) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.create?sampleOrderId=${sampleOrderId}&sampleBomId=${sampleBomId}&requestType=${requestType}`)
  },

  save(dto: SampleMaterialRequestDto) {
    return client.post<SampleMaterialRequestDto>('sampleMaterialRequest.save', dto)
  },

  getById(id: number) {
    return client.get<SampleMaterialRequestDto>(`sampleMaterialRequest.getById?id=${id}`)
  },

  getBySampleOrderId(sampleOrderId: number) {
    return client.get<SampleMaterialRequestDto[]>(`sampleMaterialRequest.getBySampleOrderId?sampleOrderId=${sampleOrderId}`)
  },

  query(keyword: string | undefined, category: MaterialCategory | undefined, status: SampleMaterialRequestStatus | undefined, page: PageQuery) {
    return client.get<PageResult<SampleMaterialRequestDto>>('sampleMaterialRequest.query', { keyword, category, status, ...page })
  },

  updatePurchaseQty(id: number, purchaseQty: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.updatePurchaseQty?id=${id}&purchaseQty=${purchaseQty}`)
  },

  confirmCompleted(id: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.confirmCompleted?id=${id}`)
  },

  cancelCompleted(id: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.cancelCompleted?id=${id}`)
  },
}

export default sampleMaterialRequestApi