<template>
  <svg class="svg-icon" :style="{ width: size, height: size, fill: color }" aria-hidden="true">
    <use :xlink:href="`#icon-${name}`" />
  </svg>
</template>

<script setup>
defineProps({
  name: { type: String, required: true },
  size: { type: String, default: '1em' },
  color: { type: String, default: 'currentColor' }
})
</script>

<style scoped>
.svg-icon {
  vertical-align: middle;
}
</style>
