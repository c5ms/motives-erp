import {computed, type ComputedRef, reactive, type Reactive, type Ref, ref} from "vue";
import {useFuse} from "@vueuse/integrations/useFuse";
import Fuse from "fuse.js";
import XEUtils from "xe-utils";
import {UseDataGrid} from "@/framework/util/useDataGrid.ts";

export type HighlightTerm = {
  content: string,
  highlight: boolean,
}

const generateTerms = (inputText: string, regions: readonly Fuse.RangeTuple[] = []): Array<HighlightTerm> => {
  let items = new Array<HighlightTerm>;
  let nextUnHighlightedRegionStartingIndex = 0;

  regions.forEach(region => {
    const lastRegionNextIndex = region[1] + 1;

    items.push({
      content: inputText.substring(nextUnHighlightedRegionStartingIndex, region[0]),
      highlight: false,
    })

    items.push({
      content: inputText.substring(region[0], lastRegionNextIndex),
      highlight: true,
    })

    nextUnHighlightedRegionStartingIndex = lastRegionNextIndex;
  });

  items.push({
    content: inputText.substring(nextUnHighlightedRegionStartingIndex),
    highlight: false,
  })
  return items;
};

export interface IAppGridFilter<Model> {
  props: string[];
  keyword: Ref<string> | any;
  results: ComputedRef<Fuse.FuseResult<Model>[]> | unknown;

  get rows(): Model[] | unknown;

  getHighlightTerms(index: number, prop: string): Array<HighlightTerm>;
}


export default function useDataGridFilter<Model>(grid: Reactive<UseDataGrid<Model>>, props: string[] = []): IAppGridFilter<Model> {
  const keyword = ref("")
  const rows = computed(oldValue => {
    return grid.rows;
  })

  const {results} = useFuse(keyword, rows as ComputedRef<Model[]>, {
    fuseOptions: {
      keys: props,
      includeMatches: true,
      shouldSort: false, // 不需要排序，因为只关心完全匹配
      useExtendedSearch: true, // 使用扩展搜索语法
      threshold: 1, // 阈值为0，表示必须完全匹配
    },
    resultLimit: 500,
    matchAllWhenSearchEmpty: true,
  })

  const _generateTerms = (data: Fuse.FuseResult<Model>, prop: string) => {
    const match = data?.matches?.find((match: any) => match.key === prop)
    if (!match || !match.value || !match.indices) {
      return [{
        highlight: false,
        content: XEUtils.get(data?.item, prop)
      }]
    }
    return generateTerms(match.value, match.indices)
  }

  return reactive({
    props,
    keyword: keyword as Ref<string>,
    results: results as ComputedRef<Fuse.FuseResult<Model>[]>,

    get rows() {
      return results.value.map(value => value.item)
    },

    getHighlightTerms(index: number, prop: string) {
      return _generateTerms(results.value[index], prop)
    },
  })

}

