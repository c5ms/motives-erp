<script lang="ts" setup>
import {ref} from 'vue'
import {QuillEditor} from '@vueup/vue-quill'

const model = defineModel<string>({
  default: ''
})

const quillEditor = ref<InstanceType<typeof QuillEditor>>()

const toolbarOptions = [
  [{ 'header': [1, 2, 3, 4, 5, 6, false] }],
  [{ 'font': [] }],
  [{ 'size': ['small', false, 'large', 'huge'] }],
  ['bold', 'italic', 'underline', 'strike'],
  [{ 'color': [] }, { 'background': [] }],
  [{ 'script': 'sub'}, { 'script': 'super' }],
  [{ 'list': 'ordered'}, { 'list': 'bullet' }],
  [{ 'indent': '-1'}, { 'indent': '+1' }],
  [{ 'direction': 'rtl' }],
  [{ 'align': [] }],
  ['link'],
  ['clean']
]

const editorOptions = {
  theme: 'snow',
  placeholder: '请输入内容...',
  modules: {
    toolbar: toolbarOptions
  }
}
</script>

<template>
  <div class="w-full h-full border border-gray-200 flex flex-col bg-white z-50">
    <QuillEditor
      ref="quillEditor"
      v-model:content="model"
      content-type="html"
      :options="editorOptions"
      class="grow overflow-auto custom-quill-editor"
      style="height:100%;"
    />
  </div>
</template>

<style>
@import '@vueup/vue-quill/dist/vue-quill.snow.css';

.custom-quill-editor {
  display: flex;
  flex-direction: column;
}

.custom-quill-editor .ql-container {
  flex: 1;
  overflow-y: auto;
}

.custom-quill-editor .ql-editor {
  min-height: 200px;
}

.custom-quill-editor .ql-editor h1,
.custom-quill-editor .ql-editor h2,
.custom-quill-editor .ql-editor h3,
.custom-quill-editor .ql-editor h4,
.custom-quill-editor .ql-editor h5,
.custom-quill-editor .ql-editor h6 {
  font-size: revert;
  font-weight: revert;
  line-height: normal;
  color: initial;
}

.custom-quill-editor .ql-editor img,
.custom-quill-editor .ql-editor svg,
.custom-quill-editor .ql-editor video,
.custom-quill-editor .ql-editor canvas,
.custom-quill-editor .ql-editor audio,
.custom-quill-editor .ql-editor iframe,
.custom-quill-editor .ql-editor embed,
.custom-quill-editor .ql-editor object {
  display: revert;
}
</style>
