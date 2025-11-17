<template>
  <el-date-picker v-model="state.input"
                  :format="format"
                  :shortcuts="shortcuts"
                  :type="pickerType"
                  :value-format="format"
                  clearable
                  @change="onChange"/>
</template>

<script lang="ts" setup>
import {reactive, watch} from "vue";

const props = withDefaults(defineProps<{
  pickerType?: 'monthrange' | 'daterange' | 'datetimerange',
  useFullFormat?: boolean,
  start: string | Date | null | undefined,
  end: string | Date | null | undefined,
}>(), {
  pickerType: 'daterange',
  useFullFormat: false,
  start: null,
  end: null
});

const emit = defineEmits([
  'update:start',
  'update:end'
])

const format = (() => {
  switch (props.pickerType) {
    case 'datetimerange':
      return "YYYY-MM-DD HH:mm:ss";

    case 'daterange':
      return "YYYY-MM-DD";

    case 'monthrange':
      return "YYYY-MM";
  }
})()

const state = reactive({
  input: [props.start, props.end]
})

watch(() => [props.start, props.end], range => {
  state.input = range
})

const shortcuts = [
  {
    text: "今天",
    value: () => {
      const end = new Date();
      const start = new Date();
      start.setHours(0, 0, 0, 0);
      end.setHours(23, 59, 59, 999);
      return [start, end]
    }
  },
  {
    text: "昨天",
    value: () => {
      const end = new Date();
      const start = new Date();
      start.setTime(start.setHours(0, 0, 0, 0) - 1000 * 60 * 60 * 24);
      end.setTime(start.getTime() + 1000 * 60 * 60 * 24 - 1000);
      return [start, end]
    }
  },

  {
    text: "本周",
    value: () => {
      const end = new Date();
      const start = new Date();
      let day = start.getDay() - 1;
      start.setTime(start.setHours(0, 0, 0, 0) - 1000 * 60 * 60 * 24 * day);
      end.setTime(start.setHours(0, 0, 0, 0) + 1000 * 60 * 60 * 24 * 7);
      return [start, end]
    }
  },
  {
    text: "本月",
    value: () => {
      const date = new Date();
      const firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
      const lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0);
      return [firstDay, lastDay]
    }
  },
  {
    text: "本年",
    value: () => {
      const date = new Date();
      const firstDay = new Date(date.getFullYear(), 0, 1);
      const lastDay = new Date(date.getFullYear(), 11, 31);
      return [firstDay, lastDay]
    }
  },
  {
    text: "最近 7 天",
    value: () => {
      const end = new Date();
      const start = new Date();
      const days = 7;
      start.setTime(start.setHours(0, 0, 0, 0) - 1000 * 60 * 60 * 24 * days);
      end.setTime(new Date().setHours(23, 59, 59, 999));
      return [start, end]
    }
  },
  {
    text: "最近 30 天",
    value: () => {
      const end = new Date();
      const start = new Date();
      const days = 30;
      start.setTime(start.setHours(0, 0, 0, 0) - 1000 * 60 * 60 * 24 * days);
      end.setTime(new Date().setHours(23, 59, 59, 999));
      return [start, end]
    }
  },
  {
    text: "最近 90 天",
    value: () => {
      const end = new Date();
      const start = new Date();
      const days = 90;
      start.setTime(start.setHours(0, 0, 0, 0) - 1000 * 60 * 60 * 24 * days);
      end.setTime(new Date().setHours(23, 59, 59, 999));
      return [start, end]
    }
  }
]

const onChange = (values: Array<string>) => {
  let start = values[0]
  let end = values[1]

  if (props.useFullFormat) {
    if (props.pickerType !== 'datetimerange') {
      start = start + ' 00:00:00'
      end = end + ' 23:59:59'
    }
  }

  emit('update:start', start)
  emit('update:end', end)
}


</script>
