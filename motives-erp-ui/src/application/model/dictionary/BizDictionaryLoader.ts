import bizDictApi from "@/application/api/bizDictApi.ts";
import {Dictionary} from "@/framework/util/Dictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";

class BizDictionaryLoader {

  async load() {
    // 后台所有业务字典
    const remoteDictionaries = await bizDictApi.listAll()
    const defines = new Map<string, Dictionary>();
    for (let [_, value] of Object.entries(BizDictionary)) {
      defines.set(value.schema?.code!, value)
    }

    for (let remoteDictionary of remoteDictionaries) {
      if (remoteDictionary.status !== BizDictStatus.ENABLED.name) {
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
  }
}

const bizDictionaryManager = new BizDictionaryLoader()


export default bizDictionaryManager;
