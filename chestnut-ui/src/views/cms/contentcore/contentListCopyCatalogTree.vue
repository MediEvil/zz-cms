<template>
  <el-scrollbar style="height: 400px; flex: 1">
    <i class="el-icon-s-home" style="font-weight: bold; margin-bottom: 8px">
      {{ siteName }}
    </i>
    <el-tree
      ref="tree"
      v-loading="treeLoading"
      :data="catalogTree"
      :expand-on-click-node="false"
      highlight-current
      node-key="id"
    >
      <template #default="{ node, data }">
        <button :disabled="node.disabled" class="tree-button" @click="handleNodeClick(data)">
          {{ node.label }}
        </button>
      </template>
    </el-tree>
  </el-scrollbar>
</template>

<script>
  // todo: 以后这个和catalogTree需要合并，以此保证tree的样式统一性
  export default {
    name: 'contentListCopyCatalogTree',
    props: {
      siteName: {
        type: String,
        required: true,
      },
      treeLoading: {
        type: Boolean,
        required: true,
      },
      catalogTree: {
        type: Array,
        required: false,
        default: () => [],
      },
    },
    methods: {
      handleNodeClick(data) {
        this.$emit('node-click', data)
      },
    },
  }
</script>

<style lang="scss" scoped>
  .tree-button {
    border: 0;
    background: 0;
    color: #606266;
  }

  .tree-button[disabled] {
    color: rgb(177, 171, 171) !important;
  }
</style>
