import {reactive} from "vue";

export class UseDataSelector<Model> {
  public isOpening: boolean = false;
  public isLoading: boolean = false;

  public data: Model | null = null;

  public select(data: Model) {
    this.data = data;
    this.closeDialog();
  }

  public clear() {
    this.data = null;
  }

  startLoading() {
    this.isLoading = true;
  }

  stopLoading() {
    this.isLoading = false;
  }

  showDialog() {
    this.isOpening = true;
  }

  closeDialog() {
    this.isOpening = false;
  }

}

export default function useDataSelector<Model>() {
  const selector = new UseDataSelector<Model>()
  return reactive(selector) as UseDataSelector<Model>;
}

