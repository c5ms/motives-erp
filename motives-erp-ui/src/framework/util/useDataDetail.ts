import {reactive} from "vue";
import XEUtils from "xe-utils/ctor";


export class DataDetail<D> {
  isReady: boolean = false
  isWriting: boolean = false
  isEditing: boolean = false
  isLoading: boolean = false

  original: D  = {} as D
  data: D  = {} as D 

  load(data: D ): void {
    if (!data) {
      return;
    }
    this.original = data;
    this.data = data
    this.isReady = true;
  }

  startEdit(): void {
    if (!this.isReady) {
      return
    }
    this.isEditing = true;
  }

  endEdit(): void {
    this.isEditing = false;
  }

  cancelEdit(): void {
    if (!this.isReady) {
      return
    }
    this.isEditing = false;
    XEUtils.merge(this.data, this.original)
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

  startLoading() {
    this.isLoading = true;
  }

  finishLoading() {
    this.isLoading = false;
  }


}

export default function useDataDetail<D = any>(data: D | null = null): DataDetail<D> {
  const editor = reactive(new DataDetail<D>())
  if (data) {
    editor.load(data)
  }
  return editor as DataDetail<D>;
}

