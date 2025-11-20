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
      const defines = new Map<string, Dictionary>();
      for (let [_, value] of Object.entries(BizDictionary)) {
        defines.set(value.schema?.code!, value)
      }

      for (let remoteDictionary of remoteDictionaries) {
        if (remoteDictionary.status !== BizDictStatus.ENABLED) {
          continue;
        }
        const find = defines.get(remoteDictionary.dictionary!)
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
