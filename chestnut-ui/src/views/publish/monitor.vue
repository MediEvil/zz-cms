<template>
  <el-container class="app-container cms-publish">
    <div>
      当前网站共有 <span style="color: #409eff">{{ 0 }}</span> 条任务
      <span style="color: #409eff; font-size: 20px">待生成</span>
    </div>
    <el-header style="height: 40px; margin-top: 20px">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-button plain type="info" icon="el-icon-remove" size="mini" @click="handleDelate">删除</el-button>
          <el-button plain type="info" icon="el-icon-delete-solid" size="mini" @click="handleClear">清空</el-button>
          <el-button plain type="info" icon="el-icon-refresh" size="mini" @click="handleRefresh">刷新</el-button>
        </el-col>

        <el-col :span="16">
          <el-form
            :model="queryParams"
            ref="queryForm"
            :inline="true"
            size="mini"
            style="text-align: right"
            class="el-form-search"
          >
            <el-form-item>
              <el-input v-model="queryParams.taskName" placeholder="请输入任务名称"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleQuery">检索</el-button>
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
    </el-header>
    <!-- 列表 -->
    <el-main>
      <el-table
        v-loading="loading"
        ref="taskList"
        :data="taskList"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        size="mini"
      >
        <el-table-column type="selection" width="50" align="center" />

        <el-table-column label="生成任务" prop="className" align="left" />
        <el-table-column label="网站ID" width="120" prop="className" align="left" />
        <el-table-column label="生成时间" width="120" prop="className" align="left" />
      </el-table>
      <pagination
        v-show="total > 0"
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="loadTaskList"
      />
    </el-main>
  </el-container>
</template>

<script>
  export default {
    name: 'publishMonitor',
    data() {
      return {
        loading: false,
        // 查询参数
        total: 0,
        multiple: true,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          taskName: undefined,
        },
        // 任务列表
        taskList: [],
        // 选中的内容
        selectedRows: [],
      }
    },
    methods: {
      // 列表初始化
      loadTaskList() {},
      // 点击删除
      handleDelate() {},
      // 点击清空
      handleClear() {},
      // 点击清空
      handleRefresh() {},
      // 点击搜索
      handleQuery() {
        this.queryParams.pageNum = 1
        this.loadTaskList()
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.selectedRows = selection.map(item => item)
        this.multiple = !selection.length
      },
      toggleAllCheckedRows() {
        this.selectedRows.forEach(row => {
          this.$refs.dataList.toggleRowSelection(row, false)
        })
        this.selectedRows = []
      },
    },
  }
</script>

<style lang="scss">
  .cms-publish {
    color: #6a6a6a;
  }
</style>
