import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { SasNptsEmlImportResult } from '@/application/model/dto/SasNptsEmlImportResult.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';
import type { SasNptsEmlQuery } from '@/application/model/query/SasNptsEmlQuery.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { AvailableEmlImgDto } from '@/application/model/dto/AvailableEmlImgDto.ts';

const sasNptsEmlApi = {
  query(params: SasNptsEmlQuery, page: PageQuery) {
    return client.get<PageResult<SasNptsEmlHeadDto>>('sasNptsEml.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<SasNptsEmlHeadDto>(`sasNptsEml.getById?id=${id}`);
  },

  /** 按加贸手册ID查询该手册下上传的导入文件列表 */
  listFilesByEmlHeadId(headId: number) {
    return client.get<SysFileDto[]>(`sasNptsEml.listFilesByEmlHeadId?headId=${headId}`);
  },

  delete(id: number) {
    return client.post<void>(`sasNptsEml.delete?id=${id}`);
  },

  /** 导入加贸手册（.xls / .xlsx） */
  importExcel(file: File, headId?: number) {
    const formData = new FormData();
    formData.append('file', file);
    const url = headId != null ? `sasNptsEml.importExcel?headId=${headId}` : 'sasNptsEml.importExcel';
    return client.post<SasNptsEmlImportResult>(url, formData);
  },

  /** 按加工厂新建加贸手册草稿 */
  createByFactory(factoryId: number) {
    return client.post<SasNptsEmlHeadDto>(`sasNptsEml.createByFactory?factoryId=${factoryId}`);
  },

  /** 提交加贸手册 */
  submit(id: number, ignoreFactoryMismatch = false) {
    return client.post<SasNptsEmlHeadDto>(`sasNptsEml.submit?id=${id}&ignoreFactoryMismatch=${ignoreFactoryMismatch}`);
  },

  search(keyword: string, page: PageQuery) {
    return client.get<PageResult<SasNptsEmlHeadDto>>('sasNptsEml.search', { keyword, ...page });
  },

  listSchedulesByEmlHeadId(headId: number) {
    return client.get<ProductionScheduleDto[]>(`sasNptsEml.listSchedulesByEmlHeadId?headId=${headId}`);
  },

  listAvailableSchedules(factoryId: number) {
    return client.get<ProductionScheduleDto[]>(`sasNptsEml.listAvailableSchedules?factoryId=${factoryId}`);
  },

  bindSchedulesToEml(emlHeadId: number, scheduleIds: number[]) {
    return client.post<void>(`sasNptsEml.bindSchedules?emlHeadId=${emlHeadId}`, scheduleIds);
  },

  listAvailableImgs(searchText?: string) {
    debugger
    return client.get<AvailableEmlImgDto[]>('sasNptsEml.listAvailableImgs', { searchText });
  },
};

export default sasNptsEmlApi;
