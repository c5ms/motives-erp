/**
 * HTML打印工具类
 * 提供各种HTML元素的打印功能
 */

// 打印配置接口
interface PrintOptions {
  /** 打印标题 */
  title?: string;
  /** 是否显示打印预览 */
  showPreview?: boolean;
  /** 是否自动打印 */
  autoPrint?: boolean;
  /** 打印延迟时间（毫秒） */
  printDelay?: number;
  /** 自定义样式 */
  customStyles?: string;
  /** 打印后是否自动关闭窗口 */
  autoClose?: boolean;
  /** 页面边距 */
  margin?: string;
  /** 页面方向 */
  orientation?: 'portrait' | 'landscape';
  /** 本地元素选择器 */
  selector?: string;
  /** 远程内容URL */
  src?: string;
  /** 远程内容请求选项 */
  fetchOptions?: RequestInit;
  /** 远程内容选择器（用于从远程HTML中提取特定元素） */
  remoteSelector?: string;
}

// 打印结果接口
interface PrintResult {
  success: boolean;
  message?: string;
  printWindow?: Window;
}

// 样式表信息接口
interface StyleSheetInfo {
  href?: string;
  rules: string;
}

// 远程内容获取结果接口
interface RemoteContentResult {
  success: boolean;
  message?: string;
  html?: string;
}

/**
 * HTML打印工具类
 */
class HtmlPrintUtil {
  private static readonly DEFAULT_OPTIONS: Required<Omit<PrintOptions, 'selector' | 'src' | 'fetchOptions' | 'remoteSelector'>> = {
    title: '打印预览',
    showPreview: true,
    autoPrint: true,
    printDelay: 500,
    customStyles: '',
    autoClose: true,
    margin: '20px',
    orientation: 'portrait'
  };

  /**
   * 打印元素或远程内容
   * @param options 打印选项
   * @returns 打印结果
   */
  static printElement(options: PrintOptions = {}): Promise<PrintResult> {
    return new Promise(async (resolve) => {
      try {
        let htmlContent: string;

        // 如果提供了远程URL，则获取远程内容
        if (options.src) {
          const remoteContent = await this.fetchRemoteContent(options.src, options.fetchOptions);
          if (!remoteContent.success) {
            resolve(remoteContent);
            return;
          }

          // 如果指定了远程选择器，则从远程HTML中提取特定元素
          if (options.remoteSelector) {
            const tempDiv = document.createElement('div');
            tempDiv.innerHTML = remoteContent.html!;
            const element = tempDiv.querySelector(options.remoteSelector);
            if (!element) {
              resolve({
                success: false,
                message: `在远程内容中未找到选择器: ${options.remoteSelector}`
              });
              return;
            }
            htmlContent = element.outerHTML;
          } else {
            htmlContent = remoteContent.html!;
          }
        } else if (options.selector) {
          // 使用本地元素
          const element = document.querySelector(options.selector);
          if (!element) {
            resolve({
              success: false,
              message: `未找到需要打印的元素: ${options.selector}`
            });
            return;
          }
          htmlContent = element.outerHTML;
        } else {
          resolve({
            success: false,
            message: '请提供 selector 或 src 参数'
          });
          return;
        }

        this.printHtml(htmlContent, options)
          .then(resolve)
          .catch((error) => {
            resolve({
              success: false,
              message: `打印失败: ${error.message}`
            });
          });
      } catch (error) {
        resolve({
          success: false,
          message: `打印失败: ${error instanceof Error ? error.message : '未知错误'}`
        });
      }
    });
  }

  /**
   * 打印HTML字符串
   * @param html HTML字符串
   * @param options 打印选项
   * @returns 打印结果
   */
  static printHtml(html: string, options: PrintOptions = {}): Promise<PrintResult> {
    return new Promise((resolve) => {
      try {
        const config = {...this.DEFAULT_OPTIONS, ...options} as Required<PrintOptions>;

        // 创建打印窗口
        const printWindow = window.open('', '_blank', 'width=800,height=600');
        if (!printWindow) {
          resolve({
            success: false,
            message: '无法打开打印窗口，请检查浏览器弹窗设置'
          });
          return;
        }

        // 获取样式表
        this.getStyleSheets()
          .then((styles) => {
            // 写入HTML内容
            printWindow.document.write(this.generatePrintHtml(html, styles, config));
            printWindow.document.close();

            // 设置窗口事件
            this.setupPrintWindow(printWindow, config, resolve);
          })
          .catch((error) => {
            resolve({
              success: false,
              message: `获取样式失败: ${error.message}`
            });
          });
      } catch (error) {
        resolve({
          success: false,
          message: `打印失败: ${error instanceof Error ? error.message : '未知错误'}`
        });
      }
    });
  }

  /**
   * 打印当前页面
   * @param options 打印选项
   * @returns 打印结果
   */
  static printPage(options: PrintOptions = {}): Promise<PrintResult> {
    return new Promise((resolve) => {
      try {
        const config = {...this.DEFAULT_OPTIONS, ...options};
        const html = document.documentElement.outerHTML;

        this.printHtml(html, config)
          .then(resolve)
          .catch((error) => {
            resolve({
              success: false,
              message: `打印失败: ${error.message}`
            });
          });
      } catch (error) {
        resolve({
          success: false,
          message: `打印失败: ${error instanceof Error ? error.message : '未知错误'}`
        });
      }
    });
  }

  /**
   * 获取远程内容
   * @param url 远程URL
   * @param fetchOptions 请求选项
   * @returns 远程内容结果
   */
  private static async fetchRemoteContent(url: string, fetchOptions?: RequestInit): Promise<RemoteContentResult> {
    try {
      const response = await fetch(url, {
        method: 'GET',
        headers: {
          'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8',
          'Cache-Control': 'no-cache',
          ...fetchOptions?.headers
        },
        ...fetchOptions
      });

      if (!response.ok) {
        return {
          success: false,
          message: `HTTP错误: ${response.status} ${response.statusText}`
        };
      }

      const contentType = response.headers.get('content-type');
      if (!contentType || !contentType.includes('text/html')) {
        return {
          success: false,
          message: `不支持的内容类型: ${contentType}`
        };
      }

      const html = await response.text();
      return {
        success: true,
        html
      };
    } catch (error) {
      return {
        success: false,
        message: `获取远程内容失败: ${error instanceof Error ? error.message : '网络错误'}`
      };
    }
  }

  /**
   * 获取当前页面的样式表
   * @returns 样式表信息数组
   */
  private static async getStyleSheets(): Promise<StyleSheetInfo[]> {
    const styleSheets: StyleSheetInfo[] = [];

    for (const styleSheet of Array.from(document.styleSheets)) {
      try {
        const rules = Array.from(styleSheet.cssRules)
          .map(rule => rule.cssText)
          .join('\n');

        styleSheets.push({
          href: styleSheet.href || undefined,
          rules
        });
      } catch (error) {
        // 处理跨域样式表的访问限制
        console.warn('无法访问样式表:', styleSheet.href);
        styleSheets.push({
          href: styleSheet.href || undefined,
          rules: ''
        });
      }
    }

    return styleSheets;
  }

  /**
   * 生成打印用的HTML
   * @param content HTML内容
   * @param styles 样式表信息
   * @param options 打印选项
   * @returns 完整的HTML字符串
   */
  private static generatePrintHtml(content: string, styles: StyleSheetInfo[], options: Required<PrintOptions>): string {
    const allStyles = styles
      .map(style => style.rules)
      .join('\n');

    return `
      <!DOCTYPE html>
      <html lang="en">
      <head>
        <meta charset="UTF-8">
        <title>${options.title}</title>
        <style>
          ${allStyles}
          ${options.customStyles}
          
          @media print {
            body {
              margin: ${options.margin};
              font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            }
            .no-print {
              display: none !important;
            }
            @page {
              size: A4 ${options.orientation};
              margin: 1cm;
            }
          }
          
          @media screen {
            body {
              font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
              margin: 0;
              padding: 20px;
              background-color: #f5f5f5;
            }
            .print-controls {
              text-align: center;
              margin-bottom: 20px;
              padding: 15px;
              background: white;
              border-radius: 8px;
              box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            }
            .print-controls button {
              margin: 0 5px;
              padding: 10px 20px;
              border: none;
              border-radius: 4px;
              cursor: pointer;
              font-size: 14px;
              transition: background-color 0.2s;
            }
            .btn-print {
              background-color: #007bff;
              color: white;
            }
            .btn-print:hover {
              background-color: #0056b3;
            }
            .btn-close {
              background-color: #6c757d;
              color: white;
            }
            .btn-close:hover {
              background-color: #545b62;
            }
            .print-content {
              background: white;
              padding: 20px;
              border-radius: 8px;
              box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            }
          }
        </style>
      </head>
      <body>
        <div class="print-controls no-print">
          <button class="btn-print" onclick="window.print()">
            🖨️ 打印
          </button>
          <button class="btn-close" onclick="window.close()">
            ❌ 关闭
          </button>
        </div>
        <div class="print-content">
          ${content}
        </div>
      </body>
      </html>
    `;
  }

  /**
   * 设置打印窗口事件
   * @param printWindow 打印窗口
   * @param options 打印选项
   * @param resolve Promise resolve函数
   */
  private static setupPrintWindow(
    printWindow: Window,
    options: Required<PrintOptions>,
    resolve: (value: PrintResult) => void
  ): void {
    printWindow.onload = () => {
      if (options.autoPrint) {
        setTimeout(() => {
          printWindow.focus();
          printWindow.print();
        }, options.printDelay);
      }

      // 打印对话框关闭后自动关闭窗口
      if (options.autoClose) {
        printWindow.onafterprint = () => {
          printWindow.close();
        };
      }
    };

    // 窗口关闭时返回结果
    printWindow.onbeforeunload = () => {
      resolve({
        success: true,
        message: '打印完成',
        printWindow
      });
    };

    // 错误处理
    printWindow.onerror = (error: any) => {
      resolve({
        success: false,
        message: `打印窗口错误: ${error!.message ?? '未知错误'}`
      });
    };
  }

  /**
   * 检查浏览器是否支持打印功能
   * @returns 是否支持打印
   */
  static isPrintSupported(): boolean {
    return typeof window !== 'undefined' &&
      typeof window.print === 'function' &&
      typeof window.open === 'function';
  }

  /**
   * 直接打印远程内容
   * @param url 远程URL
   * @param options 打印选项
   * @returns 打印结果
   */
  static printRemoteContent(url: string, options: PrintOptions = {}): Promise<PrintResult> {
    return this.printElement({
      ...options,
      src: url
    });
  }

  /**
   * 获取打印预览URL（用于iframe嵌入）
   * @param html HTML内容
   * @param options 打印选项
   * @returns Data URL
   */
  static getPrintPreviewUrl(html: string, options: PrintOptions = {}): Promise<string> {
    return new Promise(async (resolve, reject) => {
      try {
        const config = {...this.DEFAULT_OPTIONS, ...options} as Required<PrintOptions>;
        const styles = await this.getStyleSheets();
        const fullHtml = this.generatePrintHtml(html, styles, config);

        const blob = new Blob([fullHtml], {type: 'text/html'});
        const url = URL.createObjectURL(blob);
        resolve(url);
      } catch (error) {
        reject(error);
      }
    });
  }
}

// 导出默认实例和类
export default HtmlPrintUtil;

// 导出类型和接口
export type {PrintOptions, PrintResult, StyleSheetInfo, RemoteContentResult};

// 导出便捷方法
export const printElement = HtmlPrintUtil.printElement.bind(HtmlPrintUtil);
export const printHtml = HtmlPrintUtil.printHtml.bind(HtmlPrintUtil);
export const printPage = HtmlPrintUtil.printPage.bind(HtmlPrintUtil);
export const printRemoteContent = HtmlPrintUtil.printRemoteContent.bind(HtmlPrintUtil);
export const isPrintSupported = HtmlPrintUtil.isPrintSupported.bind(HtmlPrintUtil);
export const getPrintPreviewUrl = HtmlPrintUtil.getPrintPreviewUrl.bind(HtmlPrintUtil);
