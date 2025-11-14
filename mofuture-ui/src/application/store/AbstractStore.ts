export abstract class AbstractStore {

  isLoading = false;

  startLoading() {
    this.isLoading = true;
  }

  finishLoading() {
    this.isLoading = false;
  }

}
