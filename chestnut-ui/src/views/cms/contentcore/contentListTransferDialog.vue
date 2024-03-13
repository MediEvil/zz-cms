<template>
  <el-dialog
    title="信息转移"
    :visible="transferDialogVisible"
    width="550px"
    :close-on-click-modal="false"
    append-to-body
    @close="close"
  >
    <div style="color: red; margin-top: -10px">多信息转移，且转移后发布状态不变。</div>

    <el-scrollbar style="height: 400px; margin-top: 20px">
      <i class="el-icon-s-home" style="font-weight: bold; margin-bottom: 8px">
        {{ siteName }}
      </i>
      <el-tree
        ref="tree"
        v-loading="treeLoading"
        :data="treeData"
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

    <div slot="footer" style="text-align: right">
      <el-button type="primary" @click="handleOk">确定</el-button>
      <el-button @click="close">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { transferTreeData, moveContent } from '@/api/contentcore/content'
  export default {
    name: 'contentListTransferDialog',
    props: {
      catalogId: {
        type: String,
        default: undefined,
        required: false,
      },
      selectedContents: {
        type: Array,
        default: [],
        required: false,
      },
    },
    data() {
      return {
        transferDialogVisible: false,
        treeLoading: false,
        siteName: 'Dalian North Railway Station',
        treeData: [],
        selectedSite: undefined,
      }
    },
    methods: {
      open() {
        this.transferDialogVisible = true
        this.loadTreeData()
      },
      close() {
        this.treeData = []
        this.selectedSite = undefined
        this.transferDialogVisible = false
      },
      loadTreeData() {
        this.treeLoading = true
        transferTreeData({
          catalogId: this.catalogId,
        }).then(response => {
          this.treeData = response.data.rows
          this.siteName = response.data.siteName
          this.treeLoading = false
        })
      },
      handleNodeClick(data) {
        console.log(data)
        this.selectedSite = data.catalogId
      },
      handleOk() {
        if (this.selectedSite == undefined) {
          this.$message.error({
            message: '请选择需要转移的栏目',
          })
          return
        }
        let params = {
          contentIds: this.selectedContents.map(row => row.contentId),
          catalogId: this.selectedSite,
        }
        moveContent(params).then(res => {
          if (res.code == 200) {
            this.close()
            this.$emit('ok')
          }
        })
      },
    },
  }
</script>

<style lang="scss">
  .tree-button {
    border: 0;
    background: 0;
    color: #606266;
  }

  .tree-button[disabled] {
    color: rgb(177, 171, 171) !important;
  }
</style>
