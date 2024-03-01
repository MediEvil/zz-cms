<template>
  <!-- 操作及搜索 -->
  <el-container>
    <el-header style="height: 40px">
      <el-row :gutter="24" class="mb12">
        <el-col :span="8">
          <el-row :gutter="10">
            <el-button icon="el-icon-back" size="mini" @click="handleClickBack">返回</el-button>
            <el-button icon="el-icon-remove" size="mini" :disabled="multiple" @click="handleBatchDelate(1)"
              >删除</el-button
            >
            <el-button icon="el-icon-delete-solid" size="mini" @click="handleAllRecycle(0)">清空回收站</el-button>
            <el-button icon="el-icon-d-arrow-left" size="mini" :disabled="multiple" @click="handleBatchBack(1)"
              >还原</el-button
            >
            <el-button icon="el-icon-refresh" size="mini" @click="handleAllRecycle(1)">还原所有项</el-button>
          </el-row>
        </el-col>
      </el-row>
    </el-header>
    <!-- 列表 -->
    <el-main>
      <el-table
        v-loading="loading"
        ref="tableContentList"
        :data="resourceList"
        @selection-change="handleSelectionChange"
        size="mini"
      >
        <el-table-column type="selection" width="50" align="center" />

        <el-table-column label="文件名称" prop="name" align="left" />

        <el-table-column label="文件类型" prop="suffix" width="180" align="left" />

        <el-table-column label="时间" width="180" prop="createTime" align="center" />

        <el-table-column label="大小" width="180" prop="fileSizeName" align="center" />
      </el-table>
    </el-main>
  </el-container>
</template>
<script>
  import { recycleList, deleteFile, restoreEmptyRecycleBin, restoreRecycleBin } from '@/api/contentcore/resourceClass'

  export default {
    name: 'resourceRecycleList',
    data() {
      return {
        loading: false,
        // 选中数组
        selectedRows: [],
        resourceClassificationId: undefined,
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 文件列表
        resourceList: [],
        editId: undefined,
      }
    },
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (JSON.stringify(newVal) !== '{}') {
            // 树状图最上级点击 不需要跳转页面
            if (!newVal.isRoot) {
              if (newVal.id) {
                this.resourceClassificationId = newVal.id
                this.loadResourceList()
              }
            }
          }
        },
        immediate: true,
      },
    },
    methods: {
      // 列表初始化
      loadResourceList() {
        this.loading = true
        recycleList({
          resourceClassificationId: this.resourceClassificationId,
        }).then(response => {
          this.loading = false
          this.total = parseInt(response.data.total)
          this.resourceList = response.data.rows
        })
      },
      handleClickRecycle() {
        this.recoveryShow = !this.recoveryShow
        this.loadrecycleList()
      },
      handleClickBack() {
        this.$emit('openList', true)
      },
      // 批量删除 1回收站
      handleBatchDelate() {
        let params = []
        this.selectedRows.forEach(item => {
          params.push(item.resourceId)
        })
        let format = new FormData()
        format.append('resourceIds', params)
        format.append('deleted', 1)
        this.$modal
          .confirm(this.$t('Common.ConfirmDelete'))
          .then(function () {
            return deleteFile(format)
          })
          .then(() => {
            this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'))
            this.loadResourceList()
          })
      },
      // 批量还原回收站
      handleBatchBack() {
        let params = []
        this.selectedRows.forEach(item => {
          params.push(item.resourceId)
        })
        this.$modal
          .confirm('是否要还原')
          .then(function () {
            return restoreRecycleBin(params)
          })
          .then(() => {
            this.$modal.msgSuccess('还原成功')
            this.loadResourceList()
          })
      },
      // 清空/还原回收站 0 清空  1还原
      handleAllRecycle(type) {
        let text = type == 0 ? '清空回收站' : '还原回收站'
        let params = {
          resourceClassificationId: this.resourceClassificationId,
          type,
        }
        this.$modal
          .confirm(text)
          .then(function () {
            return restoreEmptyRecycleBin(params)
          })
          .then(() => {
            this.$modal.msgSuccess('操作成功')
            this.loadResourceList()
          })
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.selectedRows = selection.map(item => item)
        this.single = selection.length != 1
        this.multiple = !selection.length
      },
    },
  }
</script>
