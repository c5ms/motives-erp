<template>
  <el-button :icon="Comment" title="评论" @click="visible = true">
    <slot name="default" />
  </el-button>
  <comment-drawer v-model="visible" :order-no="orderNo ?? null" :title="drawerTitle" />
</template>

<script lang="ts" setup>
import { Comment } from '@element-plus/icons-vue';
import { computed, ref } from 'vue';
import CommentDrawer from '@/application/view/domain/comment/CommentDrawer.vue';

const props = withDefaults(
  defineProps<{
    orderNo?: string | null;
    title?: string;
    text?: string;
  }>(),
  {},
);

const visible = ref(false);
const drawerTitle = computed(() => props.title ?? (props.orderNo ? `订单评论 - ${props.orderNo}` : '评论'));
</script>
