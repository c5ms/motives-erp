import client from '@/framework/util/apiClient.ts';
import { HttpProgress } from '@/framework/util/apiClient.ts';
import type { SysFileQuery } from '@/application/model/query/SysFileQuery';
import type { SysFileDto } from '@/application/model/dto/SysFileDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const sysFileApi = {
  query(params: SysFileQuery, page: PageQuery) {
    return client.get<PageResult<SysFileDto>>('sysFile.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<SysFileDto>(`sysFile.getById?id=${id}`);
  },

  upload(category: string, bizId: number | undefined, file: File, name?: string, fileType?: string, displayName?: string): HttpProgress<SysFileDto> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('category', category);
    if (bizId) {
      formData.append('bizId', bizId.toString());
    }
    if (name) {
      formData.append('name', name);
    }
    if (fileType) {
      formData.append('fileType', fileType);
    }
    if (displayName) {
      formData.append('displayName', displayName);
    }
    return client.upload('sysFile.upload', formData);
  },
  
  listByBiz(category: string, bizId: number): Promise<SysFileDto[]> {
    return client.get<SysFileDto[]>(`sysFile.listByBiz?category=${category}&bizId=${bizId}`);
  },

  download(id: number) {
    return client.download(`sysFile.download?id=${id}`);
  },

  getPreviewUrl(id: number): string {
    return client.url(`sysFile.preview?id=${id}`);
  },

  getContent(id: number): Promise<string> {
    return client.get<string>(`sysFile.getContent?id=${id}`);
  },

  delete(id: number) {
    return client.post(`sysFile.delete?id=${id}`);
  },

  listByIds(ids: number[]): Promise<SysFileDto[]> {
    return client.post<SysFileDto[]>('sysFile.listByIds', ids);
  },
};

export default sysFileApi;
