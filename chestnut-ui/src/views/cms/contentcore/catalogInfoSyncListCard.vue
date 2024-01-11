<template>
  <el-form-item :label="label" :prop="prop">
    <el-card style="width: 300px; height: 160px" class="sync-header">
      <div slot="header" class="clearfix">
        <span>栏目列表</span>
        <el-button style="float: right" type="text" @click="handleAdd">添加 </el-button>
      </div>
      <el-scrollbar style="height: 100px; width: 100%">
        <div v-for="catalog in syncCatalogList" :key="catalog.catalogId">
          {{ catalog.nameWithSite }}
        </div>
      </el-scrollbar>
    </el-card>
  </el-form-item>
</template>

<script>
  export default {
    name: 'catalogInfoSyncListCard',

    props: {
      label: {
        type: String,
        required: true,
      },
      prop: {
        type: String,
        required: true,
      },
      type: {
        type: String,
        required: true,
      },
      syncCatalogList: {
        type: Array,
        required: true,
      },
    },

    methods: {
      handleAdd() {
        this.$emit('add', this.type)
      },
    },
  }
</script>

<style lang="scss">
  .sync-header {
    .el-card__header {
      padding: 0 16px;
    }

    .el-card__body {
      padding: 4px 16px;
    }
  }

  .card-item {
    width: 100%;
    max-height: 100px;
    overflow-y: scroll;
  }
</style>
