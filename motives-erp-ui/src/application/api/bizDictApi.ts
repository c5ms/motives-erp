import http from "@/application/common/http";
import type { BizDictDto } from "@/application/model/dto/BizDictDto";
import type { BizDictBatchImportCommand } from "@/application/model/command/BizDictBatchImportCommand";

const bizDictApi = {
  listByDictionary(dictionary: string) {
    return http.get<Array<BizDictDto>>(`bizDict.listByDictionary?dictionary=${dictionary}`)
  },

  listAll() {
    return http.get<Array<BizDictDto>>(`bizDict.listAll`)
  },

  getById(id: number) {
    return http.get<BizDictDto>(`bizDict.getById?id=${id}`)
  },

  save(bizDict: BizDictDto) {
    return http.post<BizDictDto>('bizDict.save', bizDict)
  },

  delete(id: number) {
    return http.post(`bizDict.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<BizDictDto>(`bizDict.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<BizDictDto>(`bizDict.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<BizDictDto>(`bizDict.disable?id=${id}`)
  },

  batchImport(command: BizDictBatchImportCommand) {
    return http.post<Array<BizDictDto>>('bizDict.batchImport', command)
  }
};

export default bizDictApi;

