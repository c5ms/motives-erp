<template>
  <pre>{{ refTest }}</pre>

  <div class="space-y-1 w-64">
    <mo-input label="名字" v-model="refTest.user.name" :max-length="5"/>
    <mo-input label="地址" v-model="refTest.user.address"/>
    <mo-input label="年龄" v-model.number="refTest.user.age" placeholder="输入年龄">
      <template #append>
        <el-button @click="handleClick">点击</el-button>
      </template>
    </mo-input>
  </div>

</template>

<script setup lang="ts">
import {ref} from 'vue';
import MoInput from "@/framework/component/MoInput.vue";

const refTest = ref({
  user: {
    name: '张三',
    age: 18,
    sex: '男',
    address: '北京',
    phone: '12345678901',
    email: 'zhangsan@163.com',
    id: 1
  }
})

const handleClick = () => {
  // refTest.value={ user: {name: "ross"} }
  refTest.value.user.name = 'asd'
}
</script>

