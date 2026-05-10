import client from '@/framework/util/apiClient.ts'
import type { SampleMaterialRequestDto } from '@/application/model/dto/SampleMaterialRequestDto'
import type { SampleMaterialRequestType, MaterialCategory } from '@/application/model/dto/SampleMaterialRequestDto'
import type { SampleMaterialPurchaseStatus, SampleMaterialReceiveStatus } from '@/application/model/enums/SampleMaterialPurchaseStatus'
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

  query(keyword: string | undefined, category: MaterialCategory | undefined, purchaseStatus: SampleMaterialPurchaseStatus | undefined, receiveStatus: SampleMaterialReceiveStatus | undefined, page: PageQuery) {
    return client.get<PageResult<SampleMaterialRequestDto>>('sampleMaterialRequest.query', { keyword, category, purchaseStatus, receiveStatus, ...page })
  },

  updatePurchaseQty(id: number, purchaseQty: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.updatePurchaseQty?id=${id}&purchaseQty=${purchaseQty}`)
  },

  markPurchased(id: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.markPurchased?id=${id}`)
  },

  markReceived(id: number, receivedQty: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.markReceived?id=${id}&receivedQty=${receivedQty}`)
  },

  markCompleted(id: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.markCompleted?id=${id}`)
  },

  quickComplete(id: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.quickComplete?id=${id}`)
  },

  cancelCompleted(id: number) {
    return client.post<SampleMaterialRequestDto>(`sampleMaterialRequest.cancelCompleted?id=${id}`)
  },
}

export default sampleMaterialRequestApi