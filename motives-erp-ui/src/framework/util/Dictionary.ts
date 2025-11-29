export  type DictionaryType = "info" | "primary" | "success" | "warning" | "danger"

export interface DictionaryEntry {
  code: string,
  label: string,
  type?: DictionaryType
  attributes?: Record<string, any>
}

export interface DictionarySchema {
  code: string,
  label: string,
  extension?: Array<{
    code: string,
    label: string,
    type: 'string' | 'number'
  }>
}

type EnumConfig<T extends string = string> = {
  [K in T]: {
    name?: string,
    label: string,
    type?: DictionaryType
    attributes?: Record<string, any>
  };
};

type Enum<T extends string = string> = {
  [K in T]: string
};

export class Dictionary {
  private _store: Map<string, DictionaryEntry>;
  private readonly _entries: DictionaryEntry[] = []
  private _schema?: DictionarySchema;

  public get entries(): DictionaryEntry[] {
    return this._entries
  }

  public get schema(): DictionarySchema | undefined {
    return this._schema
  }

  public static fromEntries(entries: DictionaryEntry[]): Dictionary {
    return new Dictionary(entries)
  }

  public static fromSchema(schema: DictionarySchema) {
    schema.extension = schema.extension || []
    const dictionary = new Dictionary([])
    dictionary._schema = schema;
    return dictionary
  }

  public static fromEnums<T extends string>(e: EnumConfig<T>): Enum<T> & Dictionary {
    // 创建Dictionary实例
    const entries: DictionaryEntry[] = [];
    for (const key of Object.keys(e) as T[]) { // 断言为具体键名类型T[]
      const entry = e[key];
      entries.push({
        code: entry.name || key,
        label: entry.label,
        type: entry.type,
        attributes: entry.attributes,
      });
    }
    const dict = new Dictionary(entries);

    // 构建枚举对象（保留具体键名）
    const en = {} as Enum<T>;
    for (const key of Object.keys(e) as T[]) {
      const entry = e[key];
      en[key] = entry.name || key;
    }

    // 合并Dictionary的方法到枚举对象
    Object.assign(en, {
      findEntry: dict.findEntry.bind(dict),
      findLabel: dict.findLabel.bind(dict),
      entries: dict.entries,
    });

    // 冻结对象确保不可修改
    Object.freeze(en);
    return en as Enum<T> & Dictionary;
  }

  constructor(entries: DictionaryEntry[]) {
    this._store = new Map<string, DictionaryEntry>();
    this._entries = entries;
    for (let entry of entries) {
      this._store.set(entry.code, entry)
    }
  }

  private addEntry(entry: DictionaryEntry) {
    this._store.set(entry.code, entry)
    this._entries.push(entry)
  }

  addEntries(entries: Array<DictionaryEntry>) {
    for (const entry of entries) {
      this.addEntry(entry)
    }
  }

  findEntry(value: string | null): DictionaryEntry | null {
    if (!value) {
      return null;
    }
    return this._store.get(value) || null
  }

  findLabel(value: string): string | null {
    const entry = this._store.get(value) || null
    return entry ? entry.label : null
  }
}
