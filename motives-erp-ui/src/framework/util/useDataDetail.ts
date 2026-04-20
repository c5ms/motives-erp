import { reactive } from 'vue';
import XEUtils from 'xe-utils/ctor';

export class DataDetail<D> {
  isReady: boolean = false;
  isWriting: boolean = false;
  isEditing: boolean = false;
  isLoading: boolean = false;

  original: D = {} as D;
  data: D = {} as D;

  load(data: D | null): void {
    if (!data) {
      this.isReady = false;
      return;
    }
    // 深拷贝数据，确保 original 和 data 是独立的对象
    this.original = XEUtils.clone(data, true) as D;
    this.data = XEUtils.clone(data, true) as D;
    this.isReady = true;
  }

  startEdit(): void {
    if (!this.isReady) {
      return;
    }
    this.isEditing = true;
  }

  endEdit(): void {
    this.isEditing = false;
  }

  cancelEdit(): void {
    if (!this.isReady) {
      return;
    }
    this.isEditing = false;
    XEUtils.merge(this.data, this.original);
  }

  merge(data: D): void {
    Object.assign(this.data!, data);
    Object.assign(this.original!, data);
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

  addError(error: Error) {
    console.error('Error:', error);
  }
}

export default function useDataDetail<D = any>(data: D | null = null): DataDetail<D> {
  const editor = reactive(new DataDetail<D>());
  if (data) {
    editor.load(data);
  }
  return editor as DataDetail<D>;
}
