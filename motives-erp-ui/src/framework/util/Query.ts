export interface PageQuery {
  /**
   * 页长
   */
  size?: number;
  /**
   * 页码
   */
  page?: number;

  /**
   * 排序
   */
  sort?: string | null;
}

export interface PageResult<T = any> {
  /**
   * 总条数
   */
  total: number;
  /**
   * 数据行
   */
  items: Array<T>;
}
