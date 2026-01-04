<script setup lang="ts">
import {onBeforeUnmount, ref, shallowRef} from 'vue'
import {Editor, Toolbar} from '@wangeditor-next/editor-for-vue'
import type {IEditorConfig, IToolbarConfig} from '@wangeditor-next/editor';
import AppPanel from "@/framework/component/AppPanel.vue";

// 编辑器实例，必须用 shallowRef
const editorRef = shallowRef()

const mode = ref('simple')
const model = defineModel<string>();

const toolbarConfig: Partial<IToolbarConfig> = {

  excludeKeys: [
    'insertLink',
    'insertVideo',
    'group-image',
    'codeBlock',
    'blockquote',
  ]

}
const editorConfig: Partial<IEditorConfig> = {
  placeholder: '请输入内容...',
  MENU_CONF: {
    uploadImage: {
      base64LimitSize: 10 * 1024 * 1024
    } as any,
  },
}

// 组件销毁时，也及时销毁编辑器
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})

const handleCreated = (editor: any) => {
  editorRef.value = editor // 记录 editor 实例，重要！
}
</script>

<template>
    <div class="w-full h-full border border-gray-200 flex flex-col bg-white z-50" >
      <Toolbar class="border-b border-b-gray-200"
               :editor="editorRef"
               :defaultConfig="toolbarConfig"
               :mode="mode"/>
      <Editor style="height:100%;"
              class="grow overflow-auto custom-editor"
              v-model="model"
              :defaultConfig="editorConfig"
              :mode="mode"
              @onCreated="handleCreated"/>
    </div>

</template>

<style>
@import '../../../../node_modules/.pnpm/@wangeditor-next+editor@5.6.49/node_modules/@wangeditor-next/editor/dist/css/style.css';

.custom-editor {
  h1, h2, h3, h4, h5, h6 {
    font-size: revert;
    font-weight: revert;
    line-height: normal;
    color: initial;
  }

  img, svg, video, canvas, audio, iframe, embed, object {
    display: revert;
  }
}

</style>


