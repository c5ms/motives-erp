<template>
  <div
    ref="containerRef"
    :class="[
      'cell-editor',
      {
        'cell-editor--editing': isEditing,
        'cell-editor--disabled': disabled,
        'cell-editor--readonly': readonly,
        'cell-editor--border': border,
        'cell-editor--compact': compact,
      }
    ]"
    @dblclick="handleDblClick"
    @click="handleClick"
  >
    <!-- 编辑模式 -->
    <div v-if="isEditing && !disabled && !readonly" class="cell-editor__input-wrapper">
      <!-- 文本输入 -->
      <el-input
        v-if="type === 'text'"
        ref="inputRef"
        v-model="editValue"
        :placeholder="placeholder"
        :clearable="clearable"
        :maxlength="maxlength"
        :show-word-limit="showWordLimit"
        :disabled="disabled"
        :readonly="readonly"
        :size="size"
        class="cell-editor__input"
        @blur="handleBlur"
        @keydown.enter="handleEnter"
        @keydown.esc="handleEsc"
        @clear="handleClear"
      >
        <template v-if="$slots.prepend" #prepend>
          <slot name="prepend"/>
        </template>
        <template v-if="$slots.append" #append>
          <slot name="append"/>
        </template>
      </el-input>

      <!-- 数字输入 -->
      <el-input-number
        v-else-if="type === 'number'"
        ref="inputRef"
        v-model="editValue"
        :placeholder="placeholder"
        :min="min"
        :max="max"
        :step="step"
        :precision="precision"
        :disabled="disabled"
        :readonly="readonly"
        :size="size"
        :controls-position="numberControlsPosition"
        class="cell-editor__input"
        @blur="handleBlur"
        @keydown.enter="handleEnter"
        @keydown.esc="handleEsc"
      />

      <!-- 多行文本（使用自定义 AutoTextarea） -->
      <auto-textarea
        v-else-if="type === 'textarea'"
        ref="inputRef"
        v-model="editValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readonly"
        :maxlength="maxlength"
        :rows="rows"
        :min-rows="textareaMinRows"
        :max-rows="textareaMaxRows"
        :autosize="textareaAutosize"
        @blur="handleBlur"
        @keydown.enter.ctrl="handleEnter"
        @keydown.esc="handleEsc"
      />

      <!-- 选择器 -->
      <el-select
        v-else-if="type === 'select'"
        ref="inputRef"
        v-model="editValue"
        :placeholder="placeholder"
        :clearable="clearable"
        :filterable="filterable"
        :multiple="multiple"
        :disabled="disabled"
        :size="size"
        :loading="selectLoading"
        class="cell-editor__input"
        @blur="handleBlur"
        @keydown.enter="handleEnter"
        @keydown.esc="handleEsc"
        @visible-change="handleSelectVisibleChange"
      >
        <el-option
          v-for="option in selectOptions"
          :key="getOptionValue(option)"
          :label="getOptionLabel(option)"
          :value="getOptionValue(option)"
          :disabled="getOptionDisabled(option)"
        />
        <template v-if="$slots.options" #default>
          <slot name="options"/>
        </template>
      </el-select>

      <!-- 日期选择器 -->
      <el-date-picker
        v-else-if="type === 'date'"
        ref="inputRef"
        v-model="editValue"
        :type="datePickerType"
        :placeholder="placeholder"
        :format="dateFormat"
        :value-format="dateValueFormat"
        :disabled="disabled"
        :readonly="readonly"
        :size="size"
        :clearable="clearable"
        class="cell-editor__input"
        @blur="handleBlur"
        @keydown.esc="handleEsc"
      />

      <!-- 时间选择器 -->
      <el-time-picker
        v-else-if="type === 'time'"
        ref="inputRef"
        v-model="editValue"
        :placeholder="placeholder"
        :format="timeFormat"
        :value-format="timeValueFormat"
        :disabled="disabled"
        :readonly="readonly"
        :size="size"
        :clearable="clearable"
        class="cell-editor__input"
        @blur="handleBlur"
        @keydown.esc="handleEsc"
      />

      <!-- 开关 -->
      <el-switch
        v-else-if="type === 'switch'"
        ref="inputRef"
        v-model="editValue"
        :disabled="disabled"
        :size="switchSize"
        :active-text="switchActiveText"
        :inactive-text="switchInactiveText"
        :active-value="switchActiveValue"
        :inactive-value="switchInactiveValue"
        class="cell-editor__input"
        @change="handleSwitchChange"
      />

      <!-- 评分 -->
      <el-rate
        v-else-if="type === 'rate'"
        ref="inputRef"
        v-model="editValue"
        :disabled="disabled"
        :max="rateMax"
        :allow-half="rateAllowHalf"
        :show-text="rateShowText"
        :texts="rateTexts"
        class="cell-editor__input"
        @change="handleRateChange"
      />

      <!-- 自定义输入插槽 -->
      <slot v-else-if="type === 'custom'" name="input" :value="editValue" :update="updateEditValue"/>

      <!-- 后缀内容 -->
      <div v-if="$slots.suffix || suffix" class="cell-editor__suffix">
        <slot name="suffix">{{ suffix }}</slot>
      </div>
    </div>

    <!-- 显示模式 -->
    <div
      v-else
      :class="[
        'cell-editor__display',
        {
          'cell-editor__display--empty': isEmpty,
          'cell-editor__display--clickable': clickToEdit && !disabled && !readonly,
        }
      ]"
      :title="displayTitle"
    >
      <slot name="display" :value="displayValue" :formatted="formattedDisplay">
        <span v-if="isEmpty" class="cell-editor__empty">{{ emptyText }}</span>
        <span v-else>{{ formattedDisplay }}</span>
        <span v-if="($slots.suffix || suffix) && !isEmpty" class="cell-editor__suffix">
          <slot name="suffix">{{ suffix }}</slot>
        </span>
      </slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch, onMounted } from 'vue';
import type { ComponentPublicInstance } from 'vue';
import utils from '@/framework/util/Utils.ts';
import AutoTextarea from './AutoTextarea.vue';

// 类型定义
type CellEditorType =
  | 'text'
  | 'number'
  | 'textarea'
  | 'select'
  | 'date'
  | 'time'
  | 'switch'
  | 'rate'
  | 'custom';

type SelectOption = {
  label?: string;
  value?: any;
  disabled?: boolean;
  [key: string]: any;
};

type DatePickerType = 'date' | 'datetime' | 'daterange' | 'datetimerange' | 'month' | 'year';

// Props
interface Props {
  modelValue?: string | number | boolean | Date | Array<any> | null;
  isEditing?: boolean;
  disabled?: boolean;
  readonly?: boolean;
  type?: CellEditorType;
  placeholder?: string;
  emptyText?: string;
  border?: boolean;
  compact?: boolean;
  size?: 'large' | 'default' | 'small';
  clickToEdit?: boolean;
  autoFocus?: boolean;
  validateOnBlur?: boolean;
  clearable?: boolean;
  // Text/Textarea props
  maxlength?: number;
  showWordLimit?: boolean;
  rows?: number;
  textareaAutosize?: boolean | { minRows?: number; maxRows?: number };
  textareaMinRows?: number;
  textareaMaxRows?: number;
  // Number props
  min?: number;
  max?: number;
  step?: number;
  precision?: number;
  numberControlsPosition?: 'right' | '';
  // Select props
  selectOptions?: SelectOption[] | (() => Promise<SelectOption[]>);
  selectOptionLabel?: string | ((option: SelectOption) => string);
  selectOptionValue?: string | ((option: SelectOption) => any);
  selectOptionDisabled?: string | ((option: SelectOption) => boolean);
  filterable?: boolean;
  multiple?: boolean;
  selectLoading?: boolean;
  // Date props
  datePickerType?: DatePickerType;
  dateFormat?: string;
  dateValueFormat?: string;
  // Time props
  timeFormat?: string;
  timeValueFormat?: string;
  // Switch props
  switchSize?: 'large' | 'default' | 'small';
  switchActiveText?: string;
  switchInactiveText?: string;
  switchActiveValue?: any;
  switchInactiveValue?: any;
  // Rate props
  rateMax?: number;
  rateAllowHalf?: boolean;
  rateShowText?: boolean;
  rateTexts?: string[];
  // Format props
  displayFormatter?: (value: any) => string;
  // Suffix
  suffix?: string;
}

const props = withDefaults(defineProps<Props>(), {
  isEditing: false,
  disabled: false,
  readonly: false,
  type: 'text',
  placeholder: '请输入',
  emptyText: '-',
  border: false,
  compact: false,
  size: 'small',
  clickToEdit: true,
  autoFocus: true,
  validateOnBlur: true,
  clearable: true,
  rows: 3,
  textareaAutosize: true,
  textareaMinRows: undefined,
  textareaMaxRows: undefined,
  min: undefined,
  max: undefined,
  step: 1,
  precision: undefined,
  numberControlsPosition: '',
  selectOptions: () => [],
  selectOptionLabel: 'label',
  selectOptionValue: 'value',
  selectOptionDisabled: 'disabled',
  filterable: false,
  multiple: false,
  selectLoading: false,
  datePickerType: 'date',
  dateFormat: undefined,
  dateValueFormat: undefined,
  timeFormat: 'HH:mm:ss',
  timeValueFormat: undefined,
  switchSize: 'default',
  switchActiveText: '',
  switchInactiveText: '',
  switchActiveValue: true,
  switchInactiveValue: false,
  rateMax: 5,
  rateAllowHalf: false,
  rateShowText: false,
  rateTexts: undefined,
  displayFormatter: undefined,
  suffix: undefined,
});

// Emits
const emit = defineEmits<{
  (e: 'update:modelValue', value: any): void;
  (e: 'update:isEditing', value: boolean): void;
  (e: 'change', value: any): void;
  (e: 'blur', event: FocusEvent): void;
  (e: 'focus', event: FocusEvent): void;
  (e: 'enter', value: any): void;
  (e: 'esc'): void;
  (e: 'clear'): void;
  (e: 'validate', valid: boolean, message?: string): void;
}>();

// Refs
const containerRef = ref<HTMLElement>();
const inputRef = ref<ComponentPublicInstance | HTMLElement>();
const editValue = ref<any>(props.modelValue);
const resolvedSelectOptions = ref<SelectOption[]>([]);

// Computed
const isEmpty = computed(() => {
  const val = props.modelValue;
  return val === null || val === undefined || val === '' || 
    (Array.isArray(val) && val.length === 0);
});

const displayValue = computed(() => props.modelValue);

const formattedDisplay = computed(() => {
  if (isEmpty.value) {
    return '';
  }

  if (props.displayFormatter) {
    return props.displayFormatter(props.modelValue);
  }

  const val = props.modelValue;

  // 数字格式化
  if (props.type === 'number' && typeof val === 'number') {
    if (props.precision !== undefined) {
      return utils.formatter.number(val, { digits: props.precision });
    }
    return String(val);
  }

  // 日期格式化
  if (props.type === 'date' && val) {
    if (props.dateFormat) {
      return utils.formatter.date(val, props.dateFormat);
    }
    return String(val);
  }

  // 时间格式化
  if (props.type === 'time' && val) {
    if (props.timeFormat) {
      return utils.formatter.date(val, props.timeFormat);
    }
    return String(val);
  }

  // 选择器格式化
  if (props.type === 'select' && val !== null && val !== undefined) {
    if (props.multiple && Array.isArray(val)) {
      return val.map(v => getOptionLabelByValue(v)).join(', ');
    }
    return getOptionLabelByValue(val);
  }

  // 开关格式化
  if (props.type === 'switch') {
    return val === props.switchActiveValue ? props.switchActiveText : props.switchInactiveText;
  }

  // 评分格式化
  if (props.type === 'rate' && typeof val === 'number') {
    if (props.rateShowText && props.rateTexts) {
      return props.rateTexts[val - 1] || String(val);
    }
    return String(val);
  }

  return String(val);
});

const displayTitle = computed(() => {
  if (isEmpty.value) {
    return props.emptyText;
  }
  return formattedDisplay.value;
});

// Methods
const getOptionLabel = (option: SelectOption): string => {
  if (typeof props.selectOptionLabel === 'function') {
    return props.selectOptionLabel(option);
  }
  return option[props.selectOptionLabel] ?? String(option);
};

const getOptionValue = (option: SelectOption): any => {
  if (typeof props.selectOptionValue === 'function') {
    return props.selectOptionValue(option);
  }
  return option[props.selectOptionValue] ?? option;
};

const getOptionDisabled = (option: SelectOption): boolean => {
  if (typeof props.selectOptionDisabled === 'function') {
    return props.selectOptionDisabled(option);
  }
  return option[props.selectOptionDisabled] ?? false;
};

const getOptionLabelByValue = (value: any): string => {
  const options = resolvedSelectOptions.value;
  const option = options.find(opt => getOptionValue(opt) === value);
  return option ? getOptionLabel(option) : String(value);
};

const loadSelectOptions = async () => {
  if (typeof props.selectOptions === 'function') {
    try {
      resolvedSelectOptions.value = await props.selectOptions();
    } catch (error) {
      console.error('Failed to load select options:', error);
      resolvedSelectOptions.value = [];
    }
  } else {
    resolvedSelectOptions.value = props.selectOptions;
  }
};

const updateEditValue = (value: any) => {
  editValue.value = value;
  emit('update:modelValue', value);
};

const focusInput = async () => {
  await nextTick();
  if (inputRef.value) {
    if (props.type === 'textarea') {
      // AutoTextarea 组件
      const el = inputRef.value as ComponentPublicInstance;
      if (el && typeof el.focus === 'function') {
        setTimeout(() => el.focus(), 50);
      }
    } else {
      const el = (inputRef.value as ComponentPublicInstance)?.$el || inputRef.value;
      if (el && typeof el.focus === 'function') {
        setTimeout(() => el.focus(), 50);
      }
    }
  }
};

const handleDblClick = () => {
  if (!props.disabled && !props.readonly && props.clickToEdit) {
    emit('update:isEditing', true);
  }
};

const handleClick = () => {
  if (!props.disabled && !props.readonly && props.clickToEdit && !props.isEditing) {
    emit('update:isEditing', true);
  }
};

const handleBlur = (event: FocusEvent) => {
  if (props.validateOnBlur) {
    emit('validate', true);
  }
  emit('blur', event);
  emit('update:isEditing', false);
  emit('change', editValue.value);
};

const handleEnter = () => {
  emit('enter', editValue.value);
  emit('update:isEditing', false);
  emit('change', editValue.value);
};

const handleEsc = () => {
  editValue.value = props.modelValue; // 恢复原值
  emit('esc');
  emit('update:isEditing', false);
};

const handleClear = () => {
  editValue.value = null;
  emit('clear');
  emit('update:modelValue', null);
};

const handleSwitchChange = (value: any) => {
  emit('update:modelValue', value);
  emit('change', value);
};

const handleRateChange = (value: number) => {
  emit('update:modelValue', value);
  emit('change', value);
};

const handleSelectVisibleChange = (visible: boolean) => {
  if (visible && typeof props.selectOptions === 'function') {
    loadSelectOptions();
  }
};

const handleTextareaKeydown = (event: KeyboardEvent) => {
  // Ctrl+Enter 确认编辑
  if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) {
    event.preventDefault();
    handleEnter();
  }
  // Esc 取消编辑
  else if (event.key === 'Escape') {
    event.preventDefault();
    handleEsc();
  }
};

// Watch
watch(() => props.modelValue, (newVal) => {
  editValue.value = newVal;
}, { immediate: true });

watch(() => props.isEditing, async (newVal) => {
  if (newVal && props.autoFocus) {
    await focusInput();
  }
});

watch(() => props.selectOptions, () => {
  if (typeof props.selectOptions !== 'function') {
    resolvedSelectOptions.value = props.selectOptions;
  }
}, { immediate: true, deep: true });

// Lifecycle
onMounted(() => {
  if (props.type === 'select' && typeof props.selectOptions === 'function') {
    loadSelectOptions();
  }
});

// Expose
defineExpose({
  focus: focusInput,
  blur: () => {
    if (props.type === 'textarea') {
      const el = inputRef.value as ComponentPublicInstance;
      if (el && typeof el.blur === 'function') {
        el.blur();
      }
    } else {
      const el = (inputRef.value as ComponentPublicInstance)?.$el || inputRef.value;
      if (el && typeof el.blur === 'function') {
        el.blur();
      }
    }
  },
  validate: () => {
    return true;
  },
});
</script>

<style scoped lang="scss">
.cell-editor {
  @apply w-full;

  &--editing {
    @apply min-w-0;
  }

  &--disabled {
    @apply opacity-60 cursor-not-allowed;
  }

  &--readonly {
    @apply cursor-default;
  }

  &--border {
    .cell-editor__display {
      @apply border border-gray-200 rounded px-1 py-0.5;
    }
  }

  &--compact {
    .cell-editor__input-wrapper {
      @apply -m-1;
    }

    .cell-editor__display {
      @apply -m-1;
    }
  }

  &__input-wrapper {
    @apply flex items-start gap-1 w-full;
  }

  &__input {
    @apply flex-1 min-w-0;

    :deep(.el-input__wrapper) {
      @apply shadow-none;
    }

    :deep(.el-input__inner) {
      @apply text-sm;
    }
  }

  &__display {
    @apply w-full min-h-[1.5rem] flex items-center gap-1;

    &--empty {
      @apply text-gray-400;
    }

    &--clickable {
      @apply cursor-pointer hover:bg-gray-50 rounded px-1 py-0.5 transition-colors;
    }
  }

  &__empty {
    @apply text-gray-400 italic;
  }

  &__suffix {
    @apply text-gray-500 text-xs ml-1 whitespace-nowrap;
  }
}

// 编辑模式下的样式优化
.cell-editor--editing {
  .cell-editor__input {
    :deep(.el-input__wrapper) {
      @apply bg-yellow-50 border-yellow-300 focus-within:border-yellow-400;
    }

    :deep(.el-input__inner) {
      @apply bg-transparent;
    }
  }

  :deep(.el-input-number) {
    .el-input__wrapper {
      @apply bg-yellow-50 border-yellow-300 focus-within:border-yellow-400;
    }
  }

  :deep(.el-select) {
    .el-input__wrapper {
      @apply bg-yellow-50 border-yellow-300 focus-within:border-yellow-400;
    }
  }
}
</style>
