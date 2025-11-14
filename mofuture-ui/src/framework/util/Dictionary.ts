export  type DictionaryType = "info" | "primary" | "success" | "warning" | "danger"

export interface DictionaryEntry {
  code: string,
  label: string,
  disabled?: boolean,
  type?: DictionaryType
  attributes?: Record<string, any>
}

export class Dictionary {

  private readonly store: Map<string, DictionaryEntry>;
  public readonly entries: DictionaryEntry[]

  public static fromEntries(entries: DictionaryEntry[]): Dictionary {
    return new Dictionary(entries)
  }

  constructor(entries: DictionaryEntry[]) {
    this.store = new Map<string, DictionaryEntry>();
    this.entries = entries;
    this.addEntries(entries)
  }

  private addEntry(entry: DictionaryEntry) {
    this.store.set(entry.code, entry)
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
