import client from '@/framework/util/apiClient.ts'
import type {PageQuery, PageResult} from '@/framework/util/Query.ts'
import type { DeclarationElementTemplateDto } from '@/application/model/dto/DeclarationElementTemplateDto'

const declarationElementTemplateApi = {
  query(type: | undefined, keyword: string, page: PageQuery) {
    return client.get<PageResult<DeclarationElementTemplateDto>>('declarationElementTemplate.query', { type, keyword, ...page })
  },

  getById(id: number) {
    return client.get<DeclarationElementTemplateDto>(`declarationElementTemplate.getById?id=${id}`)
  },

  save(data: DeclarationElementTemplateDto) {
    return client.post<DeclarationElementTemplateDto>('declarationElementTemplate.save', data)
  },

  delete(id: number) {
    return client.post(`declarationElementTemplate.delete?id=${id}`)
  },

  getLatestByStyle(styleId: number) {
    return client.get<DeclarationElementTemplateDto>(`declarationElementTemplate.getLatestByStyle?styleId=${styleId}`)
  },

  getLatestByMaterial(materialId: number) {
    return client.get<DeclarationElementTemplateDto>(`declarationElementTemplate.getLatestByMaterial?materialId=${materialId}`)
  },
}

export default declarationElementTemplateApi
