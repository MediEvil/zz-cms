<template>
  <div class="app-container cms-file">
    <resource-list v-if="listShow" @openList="handleOpenList"></resource-list>
    <resource-recycle-list v-else @openList="handleOpenList"></resource-recycle-list>
  </div>
</template>
<script>
  import resourceRecycleList from '@/views/cms/contentcore/resourceRecycleList'
  import resourceList from '@/views/cms/contentcore/resourceList'

  export default {
    name: 'resourceContent',
    components: {
      resourceRecycleList,
      resourceList,
    },
    data() {
      return {
        listShow: true,
      }
    },
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (JSON.stringify(newVal) !== '{}') {
            // 树状图最上级点击 不需要跳转页面
            if (!newVal.isRoot) {
              this.listShow = true
            }
          }
        },
        immediate: true,
      },
    },
    methods: {
      handleOpenList(open) {
        this.listShow = open
      },
    },
  }
</script>
