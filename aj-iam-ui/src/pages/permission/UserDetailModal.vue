<template>
  <Modal :model-value="userId != null" title="用户详情" width="760" footer-hide scrollable
    @update:model-value="(visible: boolean) => { if (!visible) userId = null }">
    <Spin v-if="loading" fix />
    <FormLoader v-if="userId != null" :key="userId" ref="form" :use-route-id="false"
      :is-show-btns="false" @vue:mounted="loadDetail" />
  </Modal>
</template>

<script setup lang="ts">
import { ref, useTemplateRef } from 'vue';
import { FormLoader } from '@ajax-js/configurable-widget';

const userId = defineModel<number | null>({ required: true });
const form = useTemplateRef<InstanceType<typeof FormLoader>>('form');
const loading = ref(false);

async function loadDetail(): Promise<void> {
  const loader = form.value;
  if (!loader || userId.value == null) return;

  // 同时设置配置和记录 ID，避免挂载时先请求新增表单。
  loader.formId = 3;
  loader.entityId = userId.value;
  loading.value = true;
  
  try {
    await loader.load(true);
  } finally {
    if (form.value === loader) loading.value = false;
  }
}
</script>
