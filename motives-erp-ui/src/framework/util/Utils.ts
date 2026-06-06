import dayjs from 'dayjs';
import weekday from 'dayjs/plugin/weekday';
import localeData from 'dayjs/plugin/localeData';
import utc from 'dayjs/plugin/utc';
import timezone from 'dayjs/plugin/timezone';
import isBetween from 'dayjs/plugin/isBetween';
import quarterOfYear from 'dayjs/plugin/quarterOfYear';
import ElevenNotifier from '@/framework/util/Notifier.ts';
import { format as formatTimeAgo } from 'timeago.js';
import XEUtils from 'xe-utils/ctor';
import objectMethods from 'xe-utils/object';
import arrayMethods from 'xe-utils/array';
import baseMethods from 'xe-utils/base';
import numberMethods from 'xe-utils/number';
import dateMethods from 'xe-utils/date';
import stringMethods from 'xe-utils/string';
import functionMethods from 'xe-utils/function';
import urlMethods from 'xe-utils/url';
import webMethods from 'xe-utils/web';

dayjs.extend(weekday);
dayjs.extend(localeData);
dayjs.extend(utc);
dayjs.extend(timezone);
dayjs.extend(isBetween);
dayjs.extend(quarterOfYear);

/**
 * 日期范围
 */
export interface DateRange {
  begin: Date;
  end: Date;
}

/**
 * 文件选择配置
 */
export interface FileSelectConfig {
  /**
   * 多选
   */
  multiple?: boolean;
  /**
   * 接受文件类型 例如： 'image/*' ，参考 <input type='file' accept/>
   */
  accept?: string;
  /**
   * 最大文件大小单位 byte
   */
  maxSize?: number;
}

/**
 * 货币格式化配置
 */
export interface CurrencyConfig {
  currency?: string;
  digits?: number;
  locale?: string;
}

/**
 * 数量格式化配置
 */
export interface NumberConfig {
  digits?: number;
  locale?: string;
  unit?: string;
}

/**
 * 文件工具类
 */
class FileUtils {
  /**
   * 弹出文件选择框，选择文件
   * @param config 配置
   */
  static select(config: FileSelectConfig = { multiple: false, maxSize: 0 }): Promise<File[]> {
    return new Promise<File[]>((resolve, reject) => {
      const input = document.createElement('input');
      input.value = '选择文件';
      input.type = 'file';

      if (config.multiple) {
        input.multiple = true;
      }
      if (config.accept) {
        input.accept = config.accept;
      }

      input.onchange = (event: Event) => {
        const target = event?.target as HTMLInputElement;
        const files = target?.files as FileList;

        if (files.length === 0) {
          reject(new Error('未选择文件'));
          return;
        }

        const result: File[] = Array.from(files);

        if (config.maxSize && config.maxSize > 0) {
          for (const file of result) {
            if (file.size > config.maxSize!) {
              ElevenNotifier.messageError(`文件[${file.name}]太大，请重新选择!`);
              reject(new Error(`文件[${file.name}]超过大小限制`));
              return;
            }
          }
        }

        resolve(result);
      };

      input.click();
    });
  }

  /**
   * 文件读取成 base 64 格式
   * @param file 文件
   */
  static toBase64(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();

      reader.onerror = () => reject(new Error('文件读取失败'));
      reader.onloadend = event => {
        const result = event.target?.result as string;
        if (result) {
          resolve(result);
        } else {
          reject(new Error('文件读取失败'));
        }
      };

      reader.readAsDataURL(file);
    });
  }

  /**
   * 获取文件扩展名
   * @param filename 文件名
   */
  static getExtension(filename: string): string {
    return filename.slice(((filename.lastIndexOf('.') - 1) >>> 0) + 2);
  }

  /**
   * 格式化文件大小
   * @param bytes 字节数
   */
  static formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 B';

    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));

    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }
}

/**
 * 日期工具类
 */
class DateUtils {
  /**
   * 获取本周日期范围
   */
  static getThisWeek(): DateRange {
    const begin = dayjs().startOf('week').add(1, 'days').toDate();
    const end = dayjs().endOf('week').add(1, 'days').toDate();
    return { begin, end };
  }

  /**
   * 获取上周日期范围
   */
  static getPreviousWeek(): DateRange {
    const begin = dayjs().subtract(1, 'weeks').startOf('week').add(1, 'days').toDate();
    const end = dayjs().subtract(1, 'weeks').endOf('week').add(1, 'days').toDate();
    return { begin, end };
  }

  /**
   * 获取本月日期范围
   */
  static getThisMonth(): DateRange {
    const begin = dayjs().startOf('month').toDate();
    const end = dayjs().endOf('month').toDate();
    return { begin, end };
  }

  /**
   * 获取上个月日期范围
   */
  static getPreviousMonth(): DateRange {
    const begin = dayjs().subtract(1, 'month').startOf('month').toDate();
    const end = dayjs().subtract(1, 'month').endOf('month').toDate();
    return { begin, end };
  }

  /**
   * 获取本季度日期范围
   */
  static getThisQuarter(): DateRange {
    const currentQuarter = Math.ceil((dayjs().month() + 1) / 3);
    const begin = dayjs().quarter(currentQuarter).startOf('quarter').toDate();
    const end = dayjs().quarter(currentQuarter).endOf('quarter').toDate();
    return { begin, end };
  }

  /**
   * 获取本年日期范围
   */
  static getThisYear(): DateRange {
    const begin = dayjs().startOf('year').toDate();
    const end = dayjs().endOf('year').toDate();
    return { begin, end };
  }

  /**
   * 计算两个日期之间的工作日数量（排除周末）
   * @param startDate 开始日期
   * @param endDate 结束日期
   */
  static getWorkingDays(startDate: Date, endDate: Date): number {
    let count = 0;
    const current = dayjs(startDate);
    const end = dayjs(endDate);

    while (current.isBefore(end) || current.isSame(end, 'day')) {
      if (current.day() !== 0 && current.day() !== 6) {
        count++;
      }
      current.add(1, 'day');
    }

    return count;
  }

  /**
   * 计算交期（从下单日期开始计算）
   * @param orderDate 下单日期
   * @param leadTime 生产周期（天数）
   */
  static calculateDeliveryDate(orderDate: Date, leadTime: number): Date {
    return dayjs(orderDate).add(leadTime, 'day').toDate();
  }

  /**
   * 检查日期是否在指定范围内
   * @param date 检查的日期
   * @param startDate 开始日期
   * @param endDate 结束日期
   */
  static isDateInRange(date: Date, startDate: Date, endDate: Date): boolean {
    return dayjs(date).isBetween(startDate, endDate, 'day', '[]');
  }

  /**
   * 获取时区偏移量
   * @param timezone 时区名称
   */
  static getTimezoneOffset(timezone: string): number {
    return dayjs().tz(timezone).utcOffset();
  }

  /**
   * 转换时区
   * @param date 日期
   * @param fromTimezone 源时区
   * @param toTimezone 目标时区
   */
  static convertTimezone(date: Date, fromTimezone: string, toTimezone: string): Date {
    return dayjs(date).tz(fromTimezone).tz(toTimezone).toDate();
  }
}

/**
 * 格式化工具类
 */
class FormatterUtils {
  /**
   * 日期格式化
   * @param date 日期
   * @param format 格式
   */
  static date(date: Date | string, format: string = 'YYYY-MM-DD'): string {
    return dayjs(date).format(format);
  }

  /**
   * 时间格式化
   * @param date 日期
   * @param format 格式
   */
  static time(date: Date | string, format: string = 'HH:mm:ss'): string {
    return dayjs(date).format(format);
  }

  /**
   * 日期时间格式化
   * @param date 日期
   * @param format 格式
   */
  static datetime(date: Date | string, format: string = 'YYYY-MM-DD HH:mm:ss'): string {
    return dayjs(date).format(format);
  }

  static timeAge(time: Date | string): string {
    return formatTimeAgo(time, 'zh_CN', { minInterval: 1000 });
  }

  /**
   * 数字格式化
   * @param number 数字
   * @param config 配置
   */
static number(number?: number, config: NumberConfig = {}): string {
      if (number === null || number === undefined) {
        return '';
      }
    const { digits = 0, locale = navigator.language, unit = '' } = config;

    const formatter = new Intl.NumberFormat(locale, {
      style: 'decimal',
      minimumFractionDigits: digits,
      maximumFractionDigits: digits,
    });

    return formatter.format(number) + unit;
  }

  /**
   * 货币格式化
   * @param amount 金额
   * @param config 配置
   */
  static money(amount?: number, config: CurrencyConfig = {}): string {
    if (!amount && amount !== 0) {
      return '';
    }
    const { currency = 'CNY', digits = 2, locale = navigator.language } = config;

    try {
      const formatter = new Intl.NumberFormat(locale, {
        style: 'currency',
        currency: currency || 'CNY',
        currencyDisplay: 'narrowSymbol',
        minimumFractionDigits: digits,
        maximumFractionDigits: digits,
      });

      return formatter.format(amount);
    } catch (e) {
      console.error(e);
      return '';
    }
  }

  /**
   * 百分比格式化
   * @param value 值
   * @param digits 小数位数
   */
  static percentage(value: number, digits: number = 2): string {
    const formatter = new Intl.NumberFormat(navigator.language, {
      style: 'percent',
      minimumFractionDigits: digits,
      maximumFractionDigits: digits,
    });

    return formatter.format(value / 100);
  }

  static toChineseAmount(amount: number, currency: string = 'CNY'): string {
    if (!amount || amount === 0) return '零元整';

    const digits = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖'];
    const units = ['', '拾', '佰', '仟'];
    const largeUnits = ['', '万', '亿', '兆'];

    const isNegative = amount < 0;
    const absAmount = Math.abs(amount);

    const intPart = Math.floor(absAmount);
    const decPart = Math.round((absAmount - intPart) * 100);

    const currencyNames: Record<string, { main: string; cent: string }> = {
      CNY: { main: '元', cent: '分' },
      USD: { main: '美元', cent: '美分' },
      EUR: { main: '欧元', cent: '欧分' },
      GBP: { main: '英镑', cent: '便士' },
      JPY: { main: '日元', cent: '' },
      HKD: { main: '港币', cent: '仙' },
    };

    const curr = currencyNames[currency] || { main: '元', cent: '分' };

    const convertInt = (num: number): string => {
      if (num === 0) return '';

      let result = '';
      let unitIndex = 0;

      while (num > 0) {
        const section = num % 10000;
        if (section > 0) {
          let sectionStr = '';
          let pos = 0;
          let temp = section;

          while (temp > 0) {
            const digit = temp % 10;
            if (digit === 0) {
              if (sectionStr && !sectionStr.startsWith('零')) {
                sectionStr = '零' + sectionStr;
              }
            } else {
              sectionStr = digits[digit] + units[pos] + sectionStr;
            }
            temp = Math.floor(temp / 10);
            pos++;
          }

          result = sectionStr + largeUnits[unitIndex] + result;
        }

        num = Math.floor(num / 10000);
        unitIndex++;
      }

      return result.replace(/零+/g, '零').replace(/零$/, '');
    };

    const intStr = convertInt(intPart);
    let result = '';

    if (intStr) {
      result = intStr + curr.main;
    }

    if (decPart > 0) {
      const jiao = Math.floor(decPart / 10);
      const fen = decPart % 10;

      if (jiao > 0) {
        result += digits[jiao] + '角';
      }
      if (fen > 0) {
        result += digits[fen] + (curr.cent || '分');
      }
    } else if (intStr) {
      result += '整';
    }

    return (isNegative ? '负' : '') + result;
  }

  /**
   * 电话号码格式化
   * @param phone 电话号码
   * @param countryCode 国家代码
   */
  static phone(phone: string, countryCode: string = '+86'): string {
    const cleanPhone = phone.replace(/\D/g, '');
    if (cleanPhone.length === 11) {
      return `${countryCode} ${cleanPhone.slice(0, 3)} ${cleanPhone.slice(3, 7)} ${cleanPhone.slice(7)}`;
    }
    return `${countryCode} ${cleanPhone}`;
  }

  /**
   * 地址格式化
   * @param address 地址对象
   */
  static address(address: { country?: string; region?: string; city?: string; address?: string; postalCode?: string }): string {
    const parts = [address.address, address.city, address.region, address.postalCode, address.country].filter(Boolean);

    return parts.join(', ');
  }

  /**
   * 文件大小格式化
   * @param bytes 字节数
   */
  static fileSize(bytes: number): string {
    return FileUtils.formatFileSize(bytes);
  }
}

/**
 * 导出工具类
 */
const utils = {
  files: FileUtils,
  dates: DateUtils,
  formatter: FormatterUtils,
};

export default utils;

export { FileUtils, DateUtils, FormatterUtils };

XEUtils.mixin(
  // Object
  objectMethods,
  // Array
  arrayMethods,
  // Base
  baseMethods,
  // Number
  numberMethods,
  // Date
  dateMethods,
  // String
  stringMethods,
  // Function
  functionMethods,
  // URL
  urlMethods,
  // Web
  webMethods,
);
