import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialDeliveryNotesQuery} from "@/application/model/query/MaterialDeliveryNotesQuery";
import type {MaterialDeliveryNotesDto} from "@/application/model/dto/MaterialDeliveryNotesDto";

const materialDeliveryNotesApi = {
  query(params: MaterialDeliveryNotesQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDeliveryNotesDto>>('materialDeliveryNotes.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<MaterialDeliveryNotesDto>(`materialDeliveryNotes.getById?id=${id}`)
  },

  save(dto: MaterialDeliveryNotesDto) {
    return http.post<MaterialDeliveryNotesDto>('materialDeliveryNotes.save', dto)
  },

  delete(id: number) {
    return http.post(`materialDeliveryNotes.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<MaterialDeliveryNotesDto>(`materialDeliveryNotes.submit?id=${id}`)
  },

  markSent(id: number) {
    return http.post<MaterialDeliveryNotesDto>(`materialDeliveryNotes.markSent?id=${id}`)
  },

  markReceived(id: number) {
    return http.post<MaterialDeliveryNotesDto>(`materialDeliveryNotes.markReceived?id=${id}`)
  },

  cancel(id: number) {
    return http.post<MaterialDeliveryNotesDto>(`materialDeliveryNotes.cancel?id=${id}`)
  },

  listByOrderId(orderId: number) {
    return http.get<MaterialDeliveryNotesDto[]>(`materialDeliveryNotes.listByOrderId?orderId=${orderId}`)
  }
};

export default materialDeliveryNotesApi;

