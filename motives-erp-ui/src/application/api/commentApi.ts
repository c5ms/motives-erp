import client from '@/framework/util/apiClient.ts';
import type { CommentDto } from '@/application/model/dto/CommentDto.ts';
import type { CommentQuery } from '@/application/model/query/CommentQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const commentApi = {
  query(params: CommentQuery, page: PageQuery) {
    return client.get<PageResult<CommentDto>>('comment.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<CommentDto>(`comment.getById?id=${id}`);
  },

  save(dto: CommentDto) {
    return client.post<CommentDto>('comment.save', dto);
  },

  reply(dto: CommentDto) {
    return client.post<CommentDto>('comment.reply', dto);
  },

  delete(id: number) {
    return client.post(`comment.delete?id=${id}`);
  },
};

export default commentApi;
