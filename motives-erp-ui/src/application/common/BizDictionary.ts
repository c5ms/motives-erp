import {Dictionary} from "@/framework/util/Dictionary.ts";

const BizDictionary = {
  Incoterms: Dictionary.fromSchema({
    code: 'Incoterms',
    label: '成交方式',
    extension: [],
  })
}

export default BizDictionary;
