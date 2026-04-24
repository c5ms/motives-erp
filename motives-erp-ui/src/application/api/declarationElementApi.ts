import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { DeclarationElementDto } from '@/application/model/dto/DeclarationElementDto';

const declarationElementApi = {
  query(type: undefined, keyword: string, page: PageQuery) {
    return client.get<PageResult<DeclarationElementDto>>('declarationElement.query', { type, keyword, ...page });
  },

  getById(id: number) {
    return client.get<DeclarationElementDto>(`declarationElement.getById?id=${id}`);
  },

  save(data: DeclarationElementDto) {
    return client.post<DeclarationElementDto>('declarationElement.save', data);
  },

  delete(id: number) {
    return client.post(`declarationElement.delete?id=${id}`);
  },

  getLatestByStyle(styleId: number) {
    return client.get<DeclarationElementDto>(`declarationElement.getLatestByStyle?styleId=${styleId}`);
  },

  getLatestByMaterial(materialId: number) {
    return client.get<DeclarationElementDto>(`declarationElement.getLatestByMaterial?materialId=${materialId}`);
  },

  buildDefault(type: string, styleId?: number, materialId?: number) {
    const params = new URLSearchParams();
    params.append('type', type);
    if (styleId) params.append('styleId', String(styleId));
    if (materialId) params.append('materialId', String(materialId));
    return client.get<string>(`declarationElement.buildDefault?${params.toString()}`);
  },
};

export default declarationElementApi;
