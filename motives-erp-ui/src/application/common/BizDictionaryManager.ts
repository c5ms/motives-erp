import {AbstractStore} from "@/application/store/AbstractStore.ts";
import bizDictApi from "@/application/api/bizDictApi.ts";
import {Dictionary} from "@/framework/util/Dictionary.ts";
import {Record} from "@icon-park/vue-next";
import BizDictionary from "@/application/common/BizDictionary.ts";
import {BizDictStatus} from "@/application/common/enums.ts";


class BizDictionaryManager extends AbstractStore {

  async load() {
    try {
      this.startLoading()

      // 后台所有业务字典
      const remoteDictionaries = await bizDictApi.listAll()
      const defines = BizDictionary as Record<string, Dictionary>

      // todo 应该只关心enabled
      for (let remoteDictionary of remoteDictionaries) {
        if (remoteDictionary.status !== BizDictStatus.ENABLED) {
          continue;
        }
        const find = defines[remoteDictionary.dictionary!];
        if (find) {
          find.addEntries([{
            code: remoteDictionary.code!,
            label: remoteDictionary.label!,
            attributes: remoteDictionary.extension
          }])
        }
      }
    } finally {
      this.finishLoading()
    }
  }
}

const bizDictionaryManager = new BizDictionaryManager()


export default bizDictionaryManager;
