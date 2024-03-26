<template>
  <div class="app-container">
    <cms-content-list v-if="activeName === 'contentList'" :cid="selectedCatalogId"></cms-content-list>
    <cms-recycle-list v-if="activeName === 'recycle'" :cid="selectedCatalogId"></cms-recycle-list>
  </div>
</template>
<script>
  import CMSContentList from '@/views/cms/contentcore/contentList'
  import CMSContentRecycleList from '@/views/cms/contentcore/contentRecycleList'

  export default {
    name: 'CMSContent',
    components: {
      'cms-content-list': CMSContentList,
      'cms-recycle-list': CMSContentRecycleList,
    },
    data() {
      return {
        loading: false,
        activeName: 'contentList',
        selectedCatalogId: 'contentList',
      }
    },
    watch: {
      '$store.getters.catalog.id': {
        immediate: true,
        handler(newVal) {
          this.activeName = 'contentList'
        },
      },
    },
    methods: {
      showRecycleList(activeName) {
        this.activeName = activeName
      },
    },
  }
</script>
