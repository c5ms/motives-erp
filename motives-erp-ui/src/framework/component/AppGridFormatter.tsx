import type { TableColumnInstance } from 'element-plus';
import type { Dictionary } from '@/framework/util/Dictionary.ts';
import utils from '@/framework/util/Utils.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';

export default {
  link(handler: (row: any) => unknown) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue) {
        return (
          <el-link underline="always" onClick={() => handler(row)}>
            <span class="text-gray-400">未知</span>
          </el-link>
        );
      }
      return (
        <el-link underline="always" onClick={() => handler(row)}>
          {cellValue}
        </el-link>
      );
    };
  },

  dict(dict: Dictionary, empty?: string) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue) {
        if (empty) {
          return (
            <AppTag type="warning" text>
              {empty}
            </AppTag>
          );
        }
        return <span class="text-gray-300">{empty}</span>;
      }
      return <AppDictRender dictionary={dict} value={cellValue} />;
    };
  },

  onEmpty(label: string) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue) {
        return <AppTag text>{label}</AppTag>;
      } else {
        return <span>{cellValue}</span>;
      }
    };
  },

  date(format: string) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue) {
        return <span class="text-gray-300">-</span>;
      }
      return <span>{utils.formatter.date(cellValue, format)}</span>;
    };
  },

  timeAge() {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      return <span>{utils.formatter.timeAge(cellValue)}</span>;
    };
  },

  onTrue(label: string, type: 'primary' | 'success' | 'warning' | 'danger' | 'info' = 'info') {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      return !!cellValue ? <AppTag type={type} text>{label}</AppTag> : null;
    };
  },

  yesOrNo(yes: string = '是', no: string = '否', yesIsWarning: boolean = false) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!yesIsWarning) {
        return cellValue === true ? (
          <AppTag text type={'success'}>
            {yes}
          </AppTag>
        ) : (
          <AppTag text type="warning">
            {no}
          </AppTag>
        );
      }
      return cellValue === true ? (
        <AppTag text type={'warning'}>
          {yes}
        </AppTag>
      ) : (
        <AppTag text type="success">
          {no}
        </AppTag>
      );
    };
  },


  boolean(yes: string = '是', no: string = '否') {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      return cellValue === true ? (
        <AppTag text type={'primary'}>
          {yes}
        </AppTag>
      ) : (
        <AppTag text type="primary">
          {no}
        </AppTag>
      );
    };
  },

  suffix(suffix: string) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue) {
        return <span class="text-gray-300">-</span>;
      }
      return (
        <span>
          {cellValue}
          {suffix}
        </span>
      );
    };
  },

  prefix(prefix: string) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue) {
        return <span class="text-gray-300">-</span>;
      }
      return (
        <span>
          {prefix}
          {cellValue}
        </span>
      );
    };
  },

  number(digits: number = 2) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue && cellValue !== 0) {
        return <span class="text-gray-300">-</span>;
      }
      return <span>{utils.formatter.number(cellValue, { digits })}</span>;
    };
  },

  stripNumber() {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (cellValue == null || cellValue === '' || Number.isNaN(Number(cellValue))) {
        return <span class="text-gray-300">-</span>;
      }
      return <span>{Number(cellValue).toLocaleString('en-US', { minimumFractionDigits: 0, maximumFractionDigits: 20 })}</span>;
    };
  },

  percent(digits: number = 2) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue && cellValue !== 0) {
        return <span class="text-gray-300">-</span>;
      }
      // 公式：百分比显示 = 小数值 × 100
      return <span>{utils.formatter.number(cellValue * 100, { digits })}%</span>;
    };
  },

  money(currency = 'CNY', digits: number = 2) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (cellValue == null || cellValue === '' || Number.isNaN(cellValue)) {
        return <span class="text-gray-300">-</span>;
      }
      return <span>{utils.formatter.money(cellValue, { currency, digits })}</span>;
    };
  },

  moneyFromRow(getCurrency: (row: any) => string | undefined | null, digits: number = 2) {
    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (cellValue == null || cellValue === '' || Number.isNaN(cellValue)) {
        return <span class="text-gray-300">-</span>;
      }
      const currency = getCurrency(row) || 'CNY';
      return <span>{utils.formatter.money(cellValue, { currency, digits })}</span>;
    };
  },

  array(splitter: string = '') {
    if (splitter) {
      return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
        if (!cellValue) {
          return <span class="text-gray-300">-</span>;
        }
        return <span> {(cellValue as Array<any>).join(splitter)}</span>;
      };
    }

    return (row: any, column: TableColumnInstance, cellValue: any, index: number) => {
      if (!cellValue || !Array.isArray(cellValue) || cellValue.length === 0) {
        return '';
      }
      return (
        <div class={'space-x-1'}>
          {cellValue.map((item: any, index: number) => (
            <AppTag key={index} plain>
              {item}
            </AppTag>
          ))}
        </div>
      );
    };
  },
};
