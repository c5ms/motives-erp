<template>
  <div class="flex flex-col size-full space-y-1  paper-texture bg-blue-50">

    <div v-if="$slots.buttons">
      <div class="bg-gray-50 border-b border-b-gray-200 p-1 flex justify-between items-center">
        <div>
          <slot name="title"/>
        </div>
        <div>
          <slot name="buttons"/>
        </div>
      </div>
    </div>

    <div class="grow">
      <el-skeleton :rows="6" :loading="props.editor.isReading" :throttle="150">
        <app-block @vue:mounted="onMountedForm" v-if="!props.editor.isReading">
          <el-scrollbar>
            <slot name="default"/>
          </el-scrollbar>
        </app-block>
      </el-skeleton>
    </div>
    <div>
      <app-state-bar :msg="props.editor.log" v-if="showLogs"/>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {type VNode} from "vue"
import {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import AppStateBar from "@/framework/component/AppStateBar.vue";
import AppBlock from "@/framework/component/AppBlock.vue";
import {useQuickSave} from "@/framework/util/UseQucickSave.ts";

declare type Props = {
  editor: UseDataEditor<any>;
  showLogs?: boolean;
  autoFocus?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  showLogs: false,
  autoFocus: true
})

const emits = defineEmits([
  'ready',
  'close',
  'save'
])

useQuickSave(() => doSave())

const onMountedForm = (node: VNode) => {
  setTimeout(() => {
    const inputs = node.el?.querySelectorAll(".el-input__inner, .el-select__input") as Array<HTMLInputElement>;
    for (let input of inputs) {
      if (!input.disabled) {
        // input?.focus();
        break
      }
    }
    onReady();
  }, 75)
}

const doSave = () => {
  emits('save')
}

const onReady = () => {
  emits('ready')
}

</script>

<style>
.paper-texture {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Cg fill-rule='evenodd'%3E%3Cg fill='%23bfa98e' fill-opacity='0.05'%3E%3Cpath opacity='.5' d='M96 95h4v1h-4v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9zm-1 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm9-10v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm9-10v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm9-10v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9z'/%3E%3Cpath d='M6 5V0H5v5H0v1h5v94h1V6h94V5H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E"),
  radial-gradient(rgba(187, 166, 130, 0.1) 1px, transparent 1px);
  background-size: 100px 100px, 20px 20px;
}
</style>


