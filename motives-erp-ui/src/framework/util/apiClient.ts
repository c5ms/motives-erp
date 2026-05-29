import qs from 'qs';
import axios, { type AxiosError, type AxiosInstance, type AxiosProgressEvent } from 'axios';
import { Exception } from '@/framework/util/Exception.ts';
import notifier from '@/framework/util/Notifier.ts';

export class HttpProgress<T> {
  public percent: number = 0;
  public promise?: Promise<T>;
  public response?: T;
  private onProgressHandler?: (percent: number) => void;

  onProgress(handler: (percent: number) => void): HttpProgress<T> {
    this.onProgressHandler = handler;
    return this;
  }

  progress(progress: number) {
    this.percent = progress;
    this.onProgressHandler?.(progress);
  }

  await() {
    return this.promise;
  }
}

const axiosInstance: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_AJAX_BASE_URL,
  timeout: import.meta.env.VITE_AJAX_TIMEOUT,
  responseType: 'json',
  paramsSerializer: params =>
    qs.stringify(params, {
      arrayFormat: 'repeat',
      indices: false,
      encode: true,
      skipNulls: true,
      strictNullHandling: true,
    }),
});

/**
 * 读取所有 app- 开头的 meta 标签并转换为 HTTP headers
 * 转换规则：app-userId → X-App-User-Id
 */
function getAppMetaHeaders(): Record<string, string> {
  const headers: Record<string, string> = {};
  const metaTags = document.querySelectorAll('meta[name^="app-"]');
  
  metaTags.forEach(meta => {
    const name = meta.getAttribute('name') || '';
    const content = meta.getAttribute('content') || '';
    
    if (name && content) {
      const withoutPrefix = name.replace(/^app-/, '');
      const kebabCase = withoutPrefix.replace(/([a-z])([A-Z])/g, '$1-$2');
      const headerName = `X-App-${kebabCase.charAt(0).toUpperCase()}${kebabCase.slice(1)}`;
      headers[headerName] = content;
    }
  });
  
  return headers;
}

// 添加请求拦截器：每次请求自动携带 app-* meta 标签作为 header
axiosInstance.interceptors.request.use(config => {
  const metaHeaders = getAppMetaHeaders();
  Object.entries(metaHeaders).forEach(([key, value]) => {
    config.headers.set(key, value);
  });
  return config;
});

function toHttpException(error: Error | AxiosError<unknown>): Exception {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<unknown>;
    if (axiosError.code === 'ERR_NETWORK') {
      return Exception.networkError('网络连接失败', axiosError);
    }
    return Exception.httpError(axiosError.response?.status ?? 0, axiosError.message, {
      url: axiosError.config?.url,
      method: axiosError.config?.method,
      request: axiosError.config?.data,
      response: axiosError.response?.data,
      error: axiosError.code,
    });
  }
  return Exception.from(error);
}

function handleException(error: unknown): never {
  const ex = toHttpException(error as Error);
  if (ex.isClientError) {
    notifier.messageWarning(ex.getUserMessage());
  }
  if (ex.isServerError || ex.isNetworkError) {
    notifier.messageError(ex.getUserMessage());
  }
  throw ex;
}

async function get<T>(url: string, params?: unknown): Promise<T> {
  try {
    const resp = await axiosInstance.get<T>(url, { params });
    return resp.data;
  } catch (e) {
    return handleException(e);
  }
}

async function post<T>(url: string, data?: unknown): Promise<T> {
  try {
    const resp = await axiosInstance.post<T>(url, data);
    return resp.data;
  } catch (e) {
    return handleException(e);
  }
}

async function patch<T>(url: string, data?: unknown): Promise<T> {
  try {
    const resp = await axiosInstance.patch<T>(url, data);
    return resp.data;
  } catch (e) {
    return handleException(e);
  }
}

async function put<T>(url: string, data?: unknown): Promise<T> {
  try {
    const resp = await axiosInstance.put<T>(url, data);
    return resp.data;
  } catch (e) {
    return handleException(e);
  }
}

async function del<T>(url: string, params?: unknown): Promise<T> {
  try {
    const resp = await axiosInstance.delete<T>(url, { params });
    return resp.data;
  } catch (e) {
    return handleException(e);
  }
}

function upload<T>(url: string, data?: unknown): HttpProgress<T> {
  const progress = new HttpProgress<T>();
  const form = new FormData();
  if (data instanceof FormData) {
    for (const entry of data.entries()) {
      form.append(entry[0], entry[1]);
    }
  } else if (data && typeof data === 'object') {
    for (const key of Object.keys(data)) {
      const v = (data as Record<string, unknown>)[key];
      form.append(key, v instanceof Blob ? v : String(v ?? ''));
    }
  }
  progress.promise = axiosInstance
    .post<T>(url, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress(event: AxiosProgressEvent) {
        progress.progress((event.progress ?? 0) * 100);
      },
    })
    .then(resp => {
      progress.response = resp.data;
      return resp.data;
    })
    .catch(e => handleException(e));
  return progress;
}

async function download(url: string, params?: unknown): Promise<void> {
  const fullUrl = axiosInstance.getUri({ url, params });
  const link = document.createElement('a');
  link.download = '';
  link.href = fullUrl;
  link.click();
  link.remove();
}

function url(path: string): string {
  return axiosInstance.getUri({ url: path, params: {} });
}

const http = {
  get,
  post,
  patch,
  put,
  delete: del,
  upload,
  download,
  url,
};

export default http;
