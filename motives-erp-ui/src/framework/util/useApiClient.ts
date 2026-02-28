import qs from 'qs';
import axios, {AxiosError, type AxiosInstance, type AxiosProgressEvent} from "axios";
import {Exception} from "@/framework/util/Exception.ts";

export class HttpProgress<T> {
  public percent: number = 0;
  public promise?: Promise<T>;
  public response?: T
  private onProgressHandler?: (precent: number) => void;

  public onProgress(handler: (precent: number) => void): HttpProgress<T> {
    this.onProgressHandler = handler;
    return this
  };

  progress(progress: number) {
    this.percent = progress;
    if (this.onProgressHandler) {
      this.onProgressHandler(progress);
    }
  }

  await() {
    return this.promise
  }
}

export type ErrorHandler = (err: Exception) => void;

export interface PageQuery {
  /**
   * 页长
   */
  size?: number
  /**
   * 页码
   */
  page?: number

  /**
   * 排序
   */
  sort?: string | null


}

export interface PageResult<T = any> {
  /**
   * 总条数
   */
  total: number
  /**
   * 数据行
   */
  items: Array<T>
}

export interface UseApiClient {
  onError(handler: ErrorHandler): void;

  url(path: string): string;

  get<T>(url: string, params?: any): Promise<T>;

  post<T>(url: string, data?: any): Promise<T>;

  patch<T>(url: string, data?: any): Promise<T>;

  put<T>(url: string, data?: any): Promise<T>;

  delete<T>(url: string, params?: any): Promise<T>;

  upload<T>(url: string, data?: any): HttpProgress<T>;

  download(url: string, params?: any): Promise<void>;
}

class AxiosApiClient implements UseApiClient {
  private readonly errorHandlers = new Array<ErrorHandler>();
  private readonly axiosInstance: AxiosInstance;

  constructor(axiosInstance: AxiosInstance) {
    this.axiosInstance = axiosInstance;
  }

  private handleException(error: Error): Exception {
    const httpException = this.toHttpException(error);
    try {
      this.errorHandlers.forEach(handler => handler(httpException))
    } catch (ex) {
      console.error(ex)
    }
    return httpException;
  }

  private toHttpException(error: Error | AxiosError<any>) {
    if (axios.isAxiosError(error)) {
      const axiosError = error as AxiosError;

      if (axiosError.code === "ERR_NETWORK") {
        return Exception.networkError("网络连接失败", axiosError);
      }

      return Exception.httpError(
        axiosError.response ? axiosError.response.status : 0,
        axiosError.message,
        {
          url: axiosError.config ? axiosError.config.url : undefined,
          method: axiosError.config ? axiosError.config.method : undefined,
          request: axiosError.config ? axiosError.config.data : undefined,
          response: axiosError.response ? axiosError.response.data : undefined,
          error: axiosError.code
        }
      );
    }
    return Exception.from(error);
  }

  public onError(handler: ErrorHandler): void {
    this.errorHandlers.push(handler);
  }

  async get<T>(url: string, params?: any): Promise<T> {
    try {
      const resp = await this.axiosInstance.get<T>(url, {params});
      return resp.data;
    } catch (ex) {
      throw this.handleException(ex as AxiosError);
    }
  }

  async post<T>(url: string, data?: any): Promise<T> {
    try {
      const resp = await this.axiosInstance.post<T>(url, data);
      return resp.data;
    } catch (ex) {
      throw this.handleException(ex as AxiosError);
    }
  }

  async patch<T>(url: string, data?: any): Promise<T> {
    try {
      const resp = await this.axiosInstance.patch<T>(url, data);
      return resp.data;
    } catch (ex) {
      throw this.handleException(ex as AxiosError);
    }
  }

  async put<T>(url: string, data?: any): Promise<T> {
    try {
      const resp = await this.axiosInstance.put<T>(url, data);
      return resp.data;
    } catch (ex) {
      throw this.handleException(ex as AxiosError);
    }
  }

  async delete<T>(url: string, params?: any): Promise<T> {
    try {
      const resp = await this.axiosInstance.delete<T>(url, {params: params});
      return resp.data;
    } catch (ex) {
      throw this.handleException(ex as AxiosError);
    }
  }

  upload<T>(url: string, data?: any): HttpProgress<T> {
    const progress = new HttpProgress<T>();
    const form = new FormData();

    if (data instanceof FormData) {
      for (let entry of data.entries()) {
        form.append(entry[0], entry[1]);
      }
    } else {
      for (const key in data) {
        form.append(key, data[key]);
      }
    }

    progress.promise = this.axiosInstance
      .post(url, form, {
        headers: {"Content-Type": "multipart/form-data"},
        onUploadProgress(event: AxiosProgressEvent) {
          progress.progress((event.progress! * 100))
        },
      }).then((resp) => {
        progress.response = resp.data;
        return resp.data;
      });

    return progress;
  }

  async download(url: string, params?: any): Promise<void> {
    const fullUrl = this.axiosInstance.getUri({url, params: params});
    const link = document.createElement("a");
    link.download = "";
    link.href = fullUrl;
    link.click();
    link.remove();
  }

  url(url: string): string {
    return this.axiosInstance.getUri({url, params: {}});
  }
}

interface ApiClientConfig {
  baseURL?: string;
  timeout?: number;
  responseType?: "json" | "text" | "blob" | "arraybuffer" | "formdata" | "stream";
}

export function useApiClient(config?: ApiClientConfig): UseApiClient {
  const axiosInstance = axios.create({
    baseURL: config?.baseURL || import.meta.env.VITE_AJAX_BASE_URL,
    timeout: config?.timeout || import.meta.env.VITE_AJAX_TIMEOUT,
    responseType: config?.responseType || "json",
    paramsSysSerializer: (params) => {
      return qs.stringify(params, {
        arrayFormat: 'repeat',    // 使用重复参数名的方式，如 orderDateRange=2024-01-01&orderDateRange=2024-01-02
        indices: false,           // 不使用索引
        encode: true,             // 对参数值进行编码
        skipNulls: true,          // 忽略值为 null 的参数
        strictNullHandling: true, // 严格处理 null
      })
    }
  });
  return new AxiosApiClient(axiosInstance);
}
