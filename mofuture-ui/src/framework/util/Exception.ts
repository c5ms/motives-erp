export class Exception extends Error {
  public readonly id: number;
  public readonly timestamp: number;
  public readonly cause: unknown;


  // HTTP 相关属性
  public readonly isHttpError: boolean = false;
  public readonly httpStatus?: number;
  public readonly httpUrl?: string;
  public readonly httpMethod?: string;
  public readonly httpRequest?: any;
  public readonly httpResponse?: any;
  public readonly httpError?: string;

  // 错误分类
  public isNetworkError: boolean = false;
  public isClientError: boolean = false;
  public isServerError: boolean = false;
  public isNotFound: boolean = false;
  public isUnauthorized: boolean = false;
  public isForbidden: boolean = false;
  public isValidationError: boolean = false;

  private static idCounter = 0;

  constructor(
    message: string,
    cause?: unknown,
    httpContext?: {
      status?: number;
      url?: string;
      method?: string;
      request?: unknown;
      response?: unknown;
      error?: string;
    }
  ) {
    super(message);
    this.name = 'HttpException';
    this.id = ++Exception.idCounter;
    this.timestamp = Date.now();
    this.cause = cause;

    if (httpContext) {
      this.isHttpError = true;
      this.httpStatus = httpContext.status;
      this.httpUrl = httpContext.url;
      this.httpMethod = httpContext.method;
      this.httpRequest = httpContext.request;
      this.httpResponse = httpContext.response;
      this.httpError = httpContext.error;

      // 根据状态码分类错误
      this.classifyError();
    }
  }

  private classifyError(): void {
    if (!this.httpStatus) return;

    this.isClientError = this.httpStatus >= 400 && this.httpStatus < 500;
    this.isServerError = this.httpStatus >= 500 && this.httpStatus < 600;
    this.isNotFound = this.httpStatus === 404;
    this.isUnauthorized = this.httpStatus === 401;
    this.isForbidden = this.httpStatus === 403;
    this.isValidationError = this.httpStatus === 422;
  }

  /**
   * 创建网络错误
   */
  static networkError(message: string = '网络连接失败', cause?: unknown): Exception {
    const exception = new Exception(message, cause);
    exception.isNetworkError = true;
    return exception;
  }

  /**
   * 创建 HTTP 错误
   */
  static httpError(
    status: number,
    message: string,
    context?: {
      url?: string;
      method?: string;
      request?: unknown;
      response?: unknown;
      error?: string;
    }
  ): Exception {
    return new Exception(message, undefined, {
      status,
      ...context
    });
  }

  /**
   * 从任何错误创建 HttpException
   */
  static from(error: unknown): Exception {
    if (error instanceof Exception) {
      return error;
    }

    if (error instanceof Error) {
      return new Exception(error.message, error);
    }

    if (typeof error === 'string') {
      return new Exception(error);
    }

    return new Exception('未知错误', error);
  }

  /**
   * 获取用户友好的错误消息
   */
  getUserMessage(): string {
    if (this.isNetworkError) return '网络连接失败，请检查网络设置';
    if (this.isUnauthorized) return '身份验证失败，请重新登录';
    if (this.isForbidden) return '权限不足或，未登入';
    if (this.isNotFound) return '请求地址不存在';
    if (this.isValidationError) return '数据验证失败，请检查输入';
    if (this.isServerError) return '服务器内部错误，请稍后重试';
    if (this.isClientError) return this.httpResponse.message || '服务器拒绝处理，请检查数据';

    return this.message || '发生未知错误';
  }

}
