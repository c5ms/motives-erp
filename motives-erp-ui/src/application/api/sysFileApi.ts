import http from "@/application/common/http.ts";
import {HttpProgress, type PageQuery, type PageResult} from "@/framework/util/useApiClient.ts";
import type { SysFileQuery } from "@/application/model/query/SysFileQuery";
import type { SysFileDto } from "@/application/model/dto/SysFileDto";

const sysFileApi = {
  query(params: SysFileQuery, page: PageQuery) {
    return http.get<PageResult<SysFileDto>>("sysFile.query", {...params, ...page});
  },

  queryAll(page: PageQuery) {
    return http.get<PageResult<SysFileDto>>("sysFile.queryAll", page);
  },

  list(params: SysFileQuery, sort?: any) {
    return http.get<SysFileDto[]>("sysFile.list", {...params, ...sort});
  },


  getById(id: number) {
    return http.get<SysFileDto>(`sysFile.getById?id=${id}`);
  },

  upload(directory: string | undefined, file: File, name?: string): HttpProgress<SysFileDto> {
    const formData = new FormData();
    formData.append("file", file);
    if (directory) {
      formData.append("directory", directory);
    }
    if (name) {
      formData.append("name", name);
    }
    return http.upload("sysFile.upload", formData);
  },

  download(id: number) {
    return http.download(`sysFile.download?id=${id}`);
  },


  getPreviewUrl(id: number): string {
    return http.url(`sysFile.preview?id=${id}`);
  },

  getContent(id: number): Promise<string> {
    return http.get<string>(`sysFile.getContent?id=${id}`);
  },

  delete(id: number) {
    return http.post(`sysFile.delete?id=${id}`);
  },

  deleteByIds(fileIds: number[]) {
    return http.post("sysFile.deleteByIds", fileIds);
  },

  listByIds(ids: number[]): Promise<SysFileDto[]> {
    return http.post<SysFileDto[]>("sysFile.listByIds", ids);
  }
};

export default sysFileApi;





