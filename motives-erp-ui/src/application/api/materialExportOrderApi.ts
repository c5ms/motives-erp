import client from '@/framework/util/apiClient.ts';
import type { MaterialExportOrderDto } from '@/application/model/dto/MaterialExportOrderDto';
import type { MaterialExportDto } from '@/application/model/dto/MaterialExportDto';
import type { MaterialPackingDto } from '@/application/model/dto/MaterialPackingDto';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { AvailableImportDto } from '@/application/model/dto/AvailableImportDto';
import type { AddMaterialFromContractCommand } from '@/application/model/command/AddMaterialFromContractCommand';
import type { AddMaterialFromImportCommand } from '@/application/model/command/AddMaterialFromImportCommand';
import type { UpdateMaterialExportCommand } from '@/application/model/command/UpdateMaterialExportCommand';
import type { BulkShipmentOrderQuery } from '@/application/model/query/BulkShipmentOrderQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialExportOrderApi = {
  search(keyword: string) {
    return client.get<MaterialExportOrderDto[]>(`materialExportOrder.search?keyword=${encodeURIComponent(keyword)}`);
  },
  getById(id: number) {
    return client.get<MaterialExportOrderDto>(`materialExportOrder.getById?id=${id}`);
  },
  query(query: BulkShipmentOrderQuery, page: PageQuery) {
    return client.get<PageResult<MaterialExportOrderDto>>('materialExportOrder.query', { ...query, ...page });
  },
  save(dto: MaterialExportOrderDto) {
    return client.post<MaterialExportOrderDto>('materialExportOrder.save', dto);
  },
  delete(orderId: number) {
    return client.post<void>(`materialExportOrder.delete?orderId=${orderId}`);
  },
  submit(id: number) {
    return client.post<MaterialExportOrderDto>(`materialExportOrder.submit?id=${id}`);
  },
  complete(id: number) {
    return client.post<MaterialExportOrderDto>(`materialExportOrder.complete?id=${id}`);
  },
  revoke(orderId: number) {
    return client.post<MaterialExportOrderDto>(`materialExportOrder.revoke?orderId=${orderId}`);
  },
  saveGoods(orderId: number, goods: MaterialPackingDto[]) {
    return client.post<MaterialPackingDto[]>(`materialExportOrder.saveGoods?orderId=${orderId}`, goods);
  },
  addMaterialsFromContract(command: AddMaterialFromContractCommand) {
    return client.post<MaterialExportDto[]>('materialExportOrder.addMaterialsFromContract', command);
  },
  addMaterialsFromImport(command: AddMaterialFromImportCommand) {
    return client.post<MaterialExportDto[]>('materialExportOrder.addMaterialsFromImport', command);
  },
  removeMaterial(materialExportId: number) {
    return client.post<void>(`materialExportOrder.removeMaterial?materialExportId=${materialExportId}`);
  },
  listMaterials(orderId: number) {
    return client.get<MaterialExportDto[]>(`materialExportOrder.listMaterials?orderId=${orderId}`);
  },
  updateMaterialExports(command: UpdateMaterialExportCommand) {
    return client.post<MaterialExportDto>('materialExportOrder.updateMaterialExports', command);
  },
  updateMaterialCustoms(materialExportId: number, emlHeadId: number, emlItemNo?: number) {
    let url = `materialExportOrder.updateMaterialCustoms?materialExportId=${materialExportId}&emlHeadId=${emlHeadId}`;
    if (emlItemNo != null) url += `&emlItemNo=${emlItemNo}`;
    return client.post<MaterialExportDto>(url);
  },
  listAvailableImports() {
    return client.get<AvailableImportDto[]>('materialExportOrder.listAvailableImports');
  },
  applyForCustoms(id: number) {
    return client.post<ExportOrderDto>(`materialExportOrder.applyForCustoms?id=${id}`);
  },
  generateReceipts(id: number) {
    return client.post<MaterialReceiptDto[]>(`materialExportOrder.generateReceipts?id=${id}`);
  },

  createBooking(command: any) {
    return client.post<ShipmentBookingDto>('materialExportOrder.createBooking', command);
  },
};
export default materialExportOrderApi;
