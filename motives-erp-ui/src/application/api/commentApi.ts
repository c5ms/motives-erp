import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {CommentDto} from "@/application/model/dto/CommentDto.ts";
import type {CommentQuery} from "@/application/model/query/CommentQuery.ts";

const commentApi = {
  query(params: CommentQuery, page: PageQuery) {
    return http.get<PageResult<CommentDto>>("comment.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<CommentDto>(`comment.getById?id=${id}`);
  },

  save(dto: CommentDto) {
    return http.post<CommentDto>("comment.save", dto);
  },

  reply(dto: CommentDto) {
    return http.post<CommentDto>("comment.reply", dto);
  },

  delete(id: number) {
    return http.post(`comment.delete?id=${id}`);
  }
};

export default commentApi;
