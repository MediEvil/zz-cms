<template>
  <div class="cms-content-list">
    <el-row v-show="moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini">
        <el-row>
          <el-form-item label="关键字" prop="title">
            <el-input v-model="queryParams.title"></el-input>
          </el-form-item>
          <el-form-item label="创建时间" prop="createTime">
            <el-date-picker
              v-model="queryParams.beginTime"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="选择日期"
            >
            </el-date-picker>
            -
            <el-date-picker v-model="queryParams.endTime" type="date" value-format="yyyy-MM-dd" placeholder="选择日期">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">检索</el-button>
            <el-button @click="moreQueryVisible = false">返回</el-button>
          </el-form-item>
        </el-row>
      </el-form>
    </el-row>
    <el-row :gutter="24" class="mb12">
      <el-col :span="12">
        <el-row :gutter="10">
          <el-button plain type="primary" icon="el-icon-back" size="mini" @click="handleback">返回</el-button>
          <el-button plain type="danger" icon="el-icon-remove" size="mini" :disabled="multiple" @click="handleDelete"
            >删除</el-button
          >
          <el-button plain type="danger" icon="el-icon-delete-solid" size="mini" @click="handleDeleteAllRecycle"
            >清空回收站</el-button
          >
          <el-button
            plain
            type="primary"
            icon="el-icon-d-arrow-left"
            size="mini"
            :disabled="multiple"
            @click="handleBatchBack"
            >还原</el-button
          >
          <el-button plain type="primary" icon="el-icon-refresh" size="mini" @click="handleAllRecycle"
            >还原所有项</el-button
          >
        </el-row>
      </el-col>
      <el-col :span="12" style="text-align: right" v-show="!moreQueryVisible">
        <el-form :model="queryParams" ref="queryForm" size="mini" :inline="true" class="el-form-search">
          <el-form-item prop="title">
            <el-input
              v-model="queryParams.title"
              placeholder="关键字"
              clearable
              style="width: 200px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" @click="handleQuery">检索</el-button>
              <el-button type="default" @click="moreQueryVisible = true">高级检索</el-button>
            </el-button-group>
          </el-form-item>
        </el-form>
      </el-col>
    </el-row>

    <el-table
      v-loading="loading"
      ref="tablecontentRecycleList"
      :data="contentRecycleList"
      :height="tableHeight"
      :max-height="tableMaxHeight"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" align="center" :selectable="checkSelectable" />
      <el-table-column label="信息标题" :show-overflow-tooltip="true" prop="title" />
      <el-table-column label="创建时间" width="210" align="center" prop="createTime" />
      <el-table-column label="所属栏目" width="310" align="center" prop="catalogName" />
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="loadRecyclecontentRecycleList"
    />
  </div>
</template>
<script>
  import {
    getRecycleContentList,
    recoverRecycleContent,
    recoverRecycleAllContent,
    deleteRecycleContents,
    deleteRecycleAllContents,
  } from '@/api/contentcore/recycle'

  export default {
    name: 'CMScontentRecycleList',
    dicts: ['CMSContentStatus'],
    props: {
      cid: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    data() {
      return {
        catalogId: this.$store.getters.catalog.id,
        moreQueryVisible: false,
        // 遮罩层
        loading: false,
        contentTypeOptions: [],
        contentRecycleList: null,
        total: 0,
        tableHeight: 600, // 表格高度
        tableMaxHeight: 600, // 表格最大高度
        selectedRows: [], // 表格选中行
        single: true,
        multiple: true,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
        },
      }
    },
    watch: {},
    created() {
      this.changeTableHeight()
      this.loadRecyclecontentRecycleList()
    },
    methods: {
      checkSelectable(row, index) {
        return row.copyType != 3
      },
      loadRecyclecontentRecycleList() {
        this.loading = true
        this.queryParams.catalogId = this.catalogId
        getRecycleContentList(this.queryParams).then(response => {
          this.contentRecycleList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleSelectionChange(selection) {
        this.selectedRows = selection
        this.single = selection.length != 1
        this.multiple = !selection.length
      },
      handleQuery() {
        this.queryParams.page = 1
        this.loadRecyclecontentRecycleList()
      },
      changeTableHeight() {
        let height = document.body.offsetHeight // 网页可视区域高度
        this.tableHeight = height - 330
        this.tableMaxHeight = this.tableHeight
      },
      handleback() {
        this.$parent.showRecycleList('contentList')
      },
      // 还原
      handleBatchBack() {
        const params = this.selectedRows.map(row => row.contentId)
        this.$modal
          .confirm('是否要还原')
          .then(function () {
            return recoverRecycleContent(params)
          })
          .then(() => {
            this.$modal.msgSuccess('操作成功')
            this.loadRecyclecontentRecycleList()
          })
      },
      // 还原所有项
      handleAllRecycle() {
        let params = {
          catalogId: this.catalogId,
        }
        this.$modal
          .confirm('还原所有项')
          .then(function () {
            return recoverRecycleAllContent(params)
          })
          .then(() => {
            this.$modal.msgSuccess('操作成功')
            this.loadRecyclecontentRecycleList()
          })
      },
      // 删除
      handleDelete() {
        const params = this.selectedRows.map(row => row.contentId)
        this.$modal
          .confirm('确认删除')
          .then(function () {
            return deleteRecycleContents(params)
          })
          .then(() => {
            this.$modal.msgSuccess('操作成功')
            this.loadRecyclecontentRecycleList()
          })
      },
      // 清空回收站
      handleDeleteAllRecycle() {
        let params = this.catalogId
        this.$modal
          .confirm('清空回收站')
          .then(function () {
            return deleteRecycleAllContents(params)
          })
          .then(() => {
            this.$modal.msgSuccess('操作成功')
            this.loadRecyclecontentRecycleList()
          })
      },
    },
  }
</script>
<style scoped>
  .head-container .el-select .el-input {
    width: 110px;
  }
  .el-divider {
    margin-top: 10px;
  }
  .el-tabs__header {
    margin-bottom: 10px;
  }
  .pagination-container {
    height: 30px;
  }
  .row-more-btn {
    padding-left: 10px;
  }
  .top-icon {
    font-weight: bold;
    font-size: 12px;
    color: green;
  }
  .content_attr {
    margin-left: 2px;
  }
</style>
