import {Exception} from "@/framework/util/Exception.ts";

let logId = 0;

type OperationLogType = "primary" | "success" | "warning" | "info" | "error" | "default";

export default class Message {
  id: number = 0
  type: OperationLogType
  message: string = ""
  time: Date = new Date()
  validationErrors: string[] = []

  constructor(type: OperationLogType = "default", message: string = "") {
    this.id = logId++;
    this.type = type;
    this.message = message;
  }

  static success(message: string) {
    return new Message('success', message);
  }

  static warning(message: string) {
    return new Message('warning', message);
  }

  static info(message: string) {
    return new Message('info', message);
  }

  static primary(message: string) {
    return new Message('primary', message);
  }

  static empty() {
    return new Message();
  }

  static error(err: string | Error) {
    const error = Exception.from(err)
    const log = new Message('error', error.getUserMessage());

    log.validationErrors = [];
    if (!error.isHttpError) {
      console.error(err)
    }

    if (error.isClientError && error.httpResponse) {
      log.type = "warning";
      if (error.httpResponse.error === "validate_failed" && error.httpResponse.fields) {
        log.validationErrors = (error.httpResponse.fields as any[]).map(field => field.message);
      } else {
        log.validationErrors = [error.httpResponse.message];
      }
    }

    return log;
  }
}
