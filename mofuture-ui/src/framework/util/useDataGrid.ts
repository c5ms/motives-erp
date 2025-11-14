import {reactive} from "vue";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

interface GridConfig {
  pageNumber?: number
  pageSize?: number
}

export class UseDataGrid<Model> {
  private readonly config: GridConfig;

  changeVersion = 0;

  isLoading: boolean = false;

  page: { curr: number; size: number; } = {curr: 1, size: 20}

  queryResult = {
    items: [] as Model[],
    total: 0 as number
  }

  selection = [] as Model[]

  constructor(config: GridConfig) {
    this.config = config;
    this.page.curr = this.config.pageNumber!;
    this.page.size = this.config.pageSize!;
  }

  selectAll() {
    this.selection = [...this.rows]
  }

  select(selection: Model[]) {
    this.selection = [...selection]
  }

  startLoading() {
    this.isLoading = true;
  }

  finishLoading() {
    this.isLoading = false;
  }

  updatePage(result: PageResult<Model>) {
    this.queryResult.items = result?.items
    this.queryResult.total = result?.total
    this.selection = [];
  }

  updateRows(rows: Model[]) {
    this.queryResult.items = rows
    this.selection = [];
  }

  clear() {
    this.queryResult.items = []
    this.queryResult.total = 0;
    this.selection = [];
  }

  get rows() {
    return this.queryResult.items
  }

  get isEmpty() {
    return this.rows.length === 0;
  }

  get total() {
    return this.queryResult.total
  }

  get pagination(): PageQuery {
    return {
      ...{
        page: this.page.curr - 1,
        size: this.page.size,
      },
    }
  }

}

export default function useDataGrid<Model>(config: GridConfig = {}) {
  config.pageNumber = config.pageNumber || 1;
  config.pageSize = config.pageSize || 20;
  const grid = new UseDataGrid<Model>(config)
  return reactive(grid) as UseDataGrid<Model>;
}

