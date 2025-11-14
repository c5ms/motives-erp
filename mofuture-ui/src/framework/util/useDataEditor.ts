import {reactive} from "vue";
import XEUtils from "xe-utils/ctor";
import Message from "@/framework/util/Message.ts";

interface EditorData {
  id?: any
}

export class UseDataEditor<D> {
  original: D & EditorData = {} as D & EditorData
  data: D & EditorData = {} as D & EditorData
  isVisible: boolean = false
  isWriting: boolean = false
  isReading: boolean = false
  log?: Message | null = null

  open(data: D & EditorData | null = null): void {
    if (data == null) {
      this.isVisible = true
      this.isReading = true;
      this.log = null;
      return;
    }
    this.edit(data)
  }

  close(): void {
    this.isVisible = false;
    this.log = null;
    this.isReading = false;
    this.isWriting = false;
    this.data = {} as D & EditorData
  }

  edit(data: D & EditorData): void {
    this.original = data;
    this.data = XEUtils.clone(data, true);
    this.isVisible = true;
    this.isReading = false;
    this.log = null;
  }

  merge(data: D): void {
    XEUtils.merge(this.data, data);
    XEUtils.merge(this.original, this.data)
  }


  startWriting() {
    this.isWriting = true;
  }

  finishWriting() {
    this.isWriting = false;
  }


  get isCreate() {
    return !this.data?.id;
  }

  get isEdit() {
    return this.data?.id;
  }

  get isLoading() {
    return this.isReading || this.isWriting;
  }

  addError(err: string | Error) {
    this.finishWriting();
    const log = Message.error(err)
    this.setLog(log)
  }

  addWarning(message: string) {
    this.setLog(Message.warning(message))
  }

  addSuccess(message: string) {
    this.setLog(Message.success(message))
  }

  private setLog(log: Message) {
    this.log = log;
  }

}

export default function useDataEditor<D = any>(data: D | null = null): UseDataEditor<D> {
  const editor = reactive(new UseDataEditor<D>())
  if (data) {
    editor.edit(data)
  }
  return editor as UseDataEditor<D>;
}

