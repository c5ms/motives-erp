export type DictionaryType = 'info' | 'primary' | 'success' | 'warning' | 'danger';

export interface DictionaryEntry {
  code: string;
  label: string;
  type?: DictionaryType;
  attributes?: Record<string, any>;
}

export interface DictionarySchema {
  code: string;
  label: string;
  extension?: Array<{
    code: string;
    label: string;
    type: 'string' | 'number';
  }>;
}

export class Dictionary {
  private _store: Map<string, DictionaryEntry>;
  private readonly _entries: DictionaryEntry[] = [];
  private _schema?: DictionarySchema;

  public get entries(): DictionaryEntry[] {
    return this._entries;
  }

  public get schema(): DictionarySchema | undefined {
    return this._schema;
  }

  public static fromEntries(entries: DictionaryEntry[]): Dictionary {
    return new Dictionary(entries);
  }

  public static fromSchema(schema: DictionarySchema) {
    schema.extension = schema.extension || [];
    const dictionary = new Dictionary([]);
    dictionary._schema = schema;
    return dictionary;
  }

  public static fromObject(obj: object | null | undefined): Dictionary {
    const entries: DictionaryEntry[] = [];
    if (obj == null) {
      return new Dictionary(entries);
    }
    for (const [key, value] of Object.entries(obj)) {
      const { name, label, type, ...rest } = value;
      const entry: DictionaryEntry = {
        code: name || key,
        label,
        type,
        attributes: Object.keys(rest).length > 0 ? rest : undefined,
      };
      entries.push(entry);
    }
    return new Dictionary(entries);
  }

  constructor(entries: DictionaryEntry[]) {
    this._store = new Map<string, DictionaryEntry>();
    this._entries = entries;
    for (const entry of entries) {
      this._store.set(entry.code, entry);
    }
  }

  private addEntry(entry: DictionaryEntry) {
    this._store.set(entry.code, entry);
    this._entries.push(entry);
  }

  addEntries(entries: Array<DictionaryEntry>) {
    for (const entry of entries) {
      this.addEntry(entry);
    }
  }

  findEntry(value: string | null): DictionaryEntry | null {
    if (!value) {
      return null;
    }
    return this._store.get(value) || null;
  }

  findLabel(value?: string): string | null {
    const entry = this._store.get(value!) || null;
    return entry ? entry.label : value!;
  }
}
