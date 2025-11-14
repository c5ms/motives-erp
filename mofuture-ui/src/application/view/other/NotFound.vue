<template>
  <el-result title="404" sub-title="对不起，该页面没有找到。" icon="warning">
    <template #extra>
      <router-link :to="'/'">
        <el-button type="primary">返回主页</el-button>
      </router-link>
    </template>
  </el-result>
</template>


<style>
@import "tailwindcss";
</style>
