export  type DictionaryType = "info" | "primary" | "success" | "warning" | "danger"

export interface DictionaryEntry {
  code: string,
  label: string,
  disabled?: boolean,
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


export class Dictionary {

  private readonly store: Map<string, DictionaryEntry>;
  public readonly entries: DictionaryEntry[] = []
  public schema?: DictionarySchema;

  public static fromEntries(entries: DictionaryEntry[]): Dictionary {
    return new Dictionary(entries)
  }


  public static fromSchema(schema: DictionarySchema) {
    schema.extension = schema.extension || []
    const dictionary = new Dictionary([])
    dictionary.schema = schema;
    return dictionary
  }

  public static empty(): Dictionary {
    return new Dictionary([])
  }

  constructor(entries: DictionaryEntry[]) {
    this.store = new Map<string, DictionaryEntry>();
    this.entries = entries;
    for (let entry of entries) {
      this.store.set(entry.code, entry)
    }
  }

  private addEntry(entry: DictionaryEntry) {
    this.store.set(entry.code, entry)
    this.entries.push(entry)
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
    return this.store.get(value) || null
  }

  findLabel(value: string): string | null {
    const entry = this.store.get(value) || null
    return entry ? entry.label : null
  }
}
