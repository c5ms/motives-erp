import http from "@/application/common/http";


export interface BizDict {
  id?: number;
  dictionary?: string;
  code?: string;
  label?: string;
  description?: string;
  extension?: Record<string, string>;
  status?: string;
}

class BizDictApi {

  listByDictionary(dictionary:string) {
    return http.get<Array<BizDict>>(`bizDict.listByDictionary?dictionary=${dictionary}`)
  }

  listAll() {
    return http.get<Array<BizDict>>(`bizDict.listAll`)
  }

  getById(id: number) {
    return http.get<BizDict>(`bizDict.getById?id=${id}`)
  }

  save(bizDict: BizDict) {
    return http.post<BizDict>('bizDict.save', bizDict)
  }

  delete(id: number) {
    return http.post(`bizDict.delete?id=${id}`)
  }

  submit(id: number) {
    return http.post<BizDict>(`bizDict.submit?id=${id}`)
  }

  enable(id: number) {
    return http.post<BizDict>(`bizDict.enable?id=${id}`)
  }

  disable(id: number) {
    return http.post<BizDict>(`bizDict.disable?id=${id}`)
  }

  saveBatch(bizDicts: BizDict[]) {
    return http.post<Array<BizDict>>('bizDict.saveBatch', bizDicts)
  }
}

export default new BizDictApi();

