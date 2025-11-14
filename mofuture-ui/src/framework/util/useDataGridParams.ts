import XEUtils from "xe-utils/ctor";
import {reactive} from "vue";

export default function useDataGridParams<Params extends object>(defaults: Params = {} as Params) {
  const params = reactive<Params>(XEUtils.clone(defaults))

  return {
    get query(): Params {
      return params as Params
    },
    reset() {
      XEUtils.clear(params)
      XEUtils.merge(params, defaults)
    }
  }
}
