<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="88px">
        <el-form-item label="内容标题" prop="contentName">
          <el-input
            v-model="queryParams.contentName"
            placeholder="内容标题"
            clearable
            size="small"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-form>

    <el-table v-loading="loading" :data="leaveList">
      <el-table-column label="流程ID" align="center" prop="id" />
      <el-table-column label="流程层级" align="center" prop="approveLevel" />
      <el-table-column label="流程名称" align="center" prop="approveName" />
      <el-table-column label="内容标题" align="center" prop="contentName" />
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span v-if="scope.row.status == 0" style="color: blue">待审批</span>
          <span v-if="scope.row.status == 1" style="color: green">审批通过</span>
          <span v-if="scope.row.status == 2" style="color: red">审批驳回</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="historyDeatil(scope.row)">审批详情 </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 查看详细信息话框 -->
    <el-dialog title="审批详情" :visible.sync="open" width="35%" append-to-body style="margin-top: 20vh">
      <el-table :data="historyList">
        <el-table-column label="流程层级" align="center" prop="approveLevel" />

        <el-table-column label="操作人" align="center" prop="userName" />

        <el-table-column label="操作时间" align="center" prop="createTime" />

        <el-table-column label="审核状态" align="center" prop="ope">
          <template slot-scope="scope">
            <span v-if="scope.row.ope == 1" style="color: green">审核通过</span>
            <span v-else="scope.row.ope == 2" style="color: red">审核失败</span>
          </template>
        </el-table-column>

        <el-table-column label="拒绝原因" align="center" prop="remark" />
      </el-table>

      <div slot="footer" class="dialog-footer">
        <el-button @click="open = !open">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { list } from '@/api/process/waitForApprove'

  export default {
    name: 'WaitForApprove',
    data() {
      return {
        businessKey: '',
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 请假表格数据
        leaveList: [],
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          type: null,
          title: null,
          reason: null,
          leaveStartTime: null,
          leaveEndTime: null,
          instanceId: null,
          state: null,
          createBy: null,
        },
        // 详情列表
        historyList: {},
      }
    },
    created() {
      this.getList()
    },
    methods: {
      /** 查询列表 */
      getList() {
        this.loading = true
        list(this.queryParams).then(response => {
          this.leaveList = response.data.rows
          this.total = Number(response.data.total)
          this.loading = false
        })
      },
      // 取消按钮
      cancel() {
        this.open = false
        this.reset()
      },
      // 表单重置
      reset() {
        this.resetForm('form')
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1
        this.getList()
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm('queryForm')
        this.handleQuery()
      },
      /** 审批详情 */
      historyDeatil(row) {
        this.historyList = row.historyList
        this.open = true
      },
    },
  }
</script>
