import client from '@/framework/util/apiClient.ts';
import type { BizDictDto } from '@/application/model/dto/BizDictDto';
import type { BizDictBatchImportCommand } from '@/application/model/command/BizDictBatchImportCommand';

const bizDictApi = {
  listByDictionary(dictionary: string) {
    return client.get<Array<BizDictDto>>(`bizDict.listByDictionary?dictionary=${dictionary}`);
  },

  listAll() {
    return client.get<Array<BizDictDto>>(`bizDict.listAll`);
  },

  getById(id: number) {
    return client.get<BizDictDto>(`bizDict.getById?id=${id}`);
  },

  save(bizDict: BizDictDto) {
    return client.post<BizDictDto>('bizDict.save', bizDict);
  },

  delete(id: number) {
    return client.post(`bizDict.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BizDictDto>(`bizDict.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<BizDictDto>(`bizDict.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<BizDictDto>(`bizDict.disable?id=${id}`);
  },

  batchImport(command: BizDictBatchImportCommand) {
    return client.post<Array<BizDictDto>>('bizDict.batchImport', command);
  },
};

export default bizDictApi;
