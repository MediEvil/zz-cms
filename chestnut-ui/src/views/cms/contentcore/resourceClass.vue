<template>
  <div class="app-container cms-file">
    <resource-type v-if="resourceTypeShow"></resource-type>
    <resource-content v-else></resource-content>
  </div>
</template>
<script>
  import resourceType from '@/views/cms/contentcore/resourceType'
  import resourceContent from '@/views/cms/contentcore/resourceContent'

  export default {
    name: 'CMSResourceClass',
    components: {
      resourceType,
      resourceContent,
    },
    data() {
      return {
        resourceTypeShow: false,
      }
    },
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (JSON.stringify(newVal) !== '{}') {
            // 树状图最上级点击 不需要跳转页面
            if (!newVal.isRoot) {
              if (newVal.children) {
                this.resourceTypeShow = true
              } else {
                this.resourceTypeShow = false
              }
            }
          }
        },
        immediate: true,
      },
    },
  }
</script>
