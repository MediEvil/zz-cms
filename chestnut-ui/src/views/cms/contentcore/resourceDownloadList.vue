<template>
  <el-dialog :visible.sync="visible" append-to-body title="下载明细" width="800px" @close="handleClose">
    <el-form :model="queryParams" :inline="true">
      <el-form-item label="IP">
        <el-input v-model="queryParams.ip" style="width: 200px"></el-input>
      </el-form-item>
      <el-form-item label="下载时间" class="ml10">
        <el-date-picker
          v-model="dateRange"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          @change="timeChange"
        ></el-date-picker>
      </el-form-item>
      <el-button type="primary" size="small" @click="loadDownloadList">检索</el-button>
    </el-form>

    <el-table
      ref="downloadTable"
      v-loading="loading"
      :data="downloadList"
      tooltip-effect="dark"
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="fileName" label="名称"></el-table-column>
      <el-table-column prop="ip" label="IP"></el-table-column>
      <el-table-column prop="createTime" label="下载时间" width="220"></el-table-column>
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="loadDownloadList"
    />
  </el-dialog>
</template>

<script>
  import { getDownloadList } from '@/api/contentcore/resourceClass'

  export default {
    name: 'resourceDownloadList',
    props: {
      open: {
        type: Boolean,
        default: false,
      },
      editId: {
        type: String,
      },
    },
    data() {
      return {
        visible: false,
        loading: false,
        downloadList: [],
        total: 0,
        selectedRows: [], // 表格选中行
        single: true,
        multiple: true,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          ip: undefined,
          beginTime: undefined,
          endTime: undefined,
          resourceId: undefined,
        },
        dateRange: [],
      }
    },
    watch: {
      editId() {
        this.queryParams.resourceId = this.editId
      },
      open() {
        this.visible = this.open
        this.loadDownloadList()
      },
    },
    methods: {
      loadDownloadList() {
        this.loading = true
        getDownloadList(this.queryParams).then(response => {
          this.downloadList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleSelectionChange(selection) {
        this.selectedRows = selection
        this.single = selection.length != 1
        this.multiple = !selection.length
      },
      handleClose() {
        this.visible = false
        this.$emit('update:open', false)
      },
      timeChange(val) {
        this.queryParams.beginTime = val[0]
        this.queryParams.beginTime = val[1]
      },
    },
  }
</script>
