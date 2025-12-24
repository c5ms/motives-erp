import http from "@/application/common/http.ts";
import type {PurchaseDeliveryNotesDto} from "@/application/model/dto/PurchaseDeliveryNotesDto.ts";

const purchaseDeliveryNotesApi = {
  getById(id: number) {
    return http.get<PurchaseDeliveryNotesDto>(`purchaseDeliveryNotes.getById?id=${id}`)
  },

  save(dto: PurchaseDeliveryNotesDto) {
    return http.post<PurchaseDeliveryNotesDto>('purchaseDeliveryNotes.save', dto)
  },

  delete(id: number) {
    return http.post(`purchaseDeliveryNotes.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<PurchaseDeliveryNotesDto>(`purchaseDeliveryNotes.submit?id=${id}`)
  },

  markSent(id: number) {
    return http.post<PurchaseDeliveryNotesDto>(`purchaseDeliveryNotes.markSent?id=${id}`)
  },

  markReceived(id: number) {
    return http.post<PurchaseDeliveryNotesDto>(`purchaseDeliveryNotes.markReceived?id=${id}`)
  },

  cancel(id: number) {
    return http.post<PurchaseDeliveryNotesDto>(`purchaseDeliveryNotes.cancel?id=${id}`)
  },

  listByContractId(contractId: number) {
    return http.get<PurchaseDeliveryNotesDto[]>(`purchaseDeliveryNotes.listByContractId?contractId=${contractId}`)
  }
};

export default purchaseDeliveryNotesApi;

