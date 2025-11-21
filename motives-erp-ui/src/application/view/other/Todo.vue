<template>
   <el-empty description="coming soon...">Hello, This is is under developing, please wait...</el-empty>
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

