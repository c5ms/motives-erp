import client from '@/framework/util/apiClient.ts';
import type { MaterialExportOrderDto } from '@/application/model/dto/MaterialExportOrderDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto';
import type { MaterialPackingDto } from '@/application/model/dto/MaterialPackingDto';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { AvailableImportDto } from '@/application/model/dto/AvailableImportDto';
import type { AddMaterialFromContractCommand } from '@/application/model/command/AddMaterialFromContractCommand';
import type { AddMaterialFromImportCommand } from '@/application/model/command/AddMaterialFromImportCommand';
import type { UpdateMaterialShipmentCommand } from '@/application/model/command/UpdateMaterialShipmentCommand';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialExportOrderApi = {
  search(keyword: string) {
    return client.get<MaterialExportOrderDto[]>(`materialExportOrder.search?keyword=${encodeURIComponent(keyword)}`);
  },
  getById(id: number) {
    return client.get<MaterialExportOrderDto>(`materialExportOrder.getById?id=${id}`);
  },
  query(query: ShipmentOrderQuery, page: PageQuery) {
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
    return client.post<MaterialShipmentDto[]>('materialExportOrder.addMaterialsFromContract', command);
  },
  addMaterialsFromImport(command: AddMaterialFromImportCommand) {
    return client.post<MaterialShipmentDto[]>('materialExportOrder.addMaterialsFromImport', command);
  },
  removeMaterial(materialShipmentId: number) {
    return client.post<void>(`materialExportOrder.removeMaterial?materialShipmentId=${materialShipmentId}`);
  },
  listMaterials(orderId: number) {
    return client.get<MaterialShipmentDto[]>(`materialExportOrder.listMaterials?orderId=${orderId}`);
  },
  updateMaterialExports(command: UpdateMaterialShipmentCommand) {
    return client.post<MaterialShipmentDto>('materialExportOrder.updateMaterialExports', command);
  },
  updateMaterialCustoms(materialShipmentId: number, emlHeadId: number, emlItemNo: number) {
    return client.post<MaterialShipmentDto>(`materialExportOrder.updateMaterialCustoms?materialShipmentId=${materialShipmentId}&emlHeadId=${emlHeadId}&emlItemNo=${emlItemNo}`);
  },
  listAvailableImports() {
    return client.get<AvailableImportDto[]>('materialExportOrder.listAvailableImports');
  },
  generateReceipts(id: number) {
    return client.post<MaterialReceiptDto[]>(`materialExportOrder.generateReceipts?id=${id}`);
  },

  createBooking(command: any) {
    return client.post<ShipmentBookingDto>('materialExportOrder.createBooking', command);
  },
};
export default materialExportOrderApi;
