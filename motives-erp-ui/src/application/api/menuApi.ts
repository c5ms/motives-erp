import client from '@/framework/util/apiClient.ts';
import type { MenuDto } from '@/application/model/dto/MenuDto.ts';

export default {
  list() {
    return client.get<MenuDto[]>('menu.list');
  },
  tree() {
    return client.get<MenuDto[]>('menu.tree');
  },
  getById(id: number) {
    return client.get<MenuDto>(`menu.getById?id=${id}`);
  },
  save(dto: MenuDto) {
    return client.post<MenuDto>('menu.save', dto);
  },
  delete(id: number) {
    return client.post(`menu.delete?id=${id}`);
  },
};