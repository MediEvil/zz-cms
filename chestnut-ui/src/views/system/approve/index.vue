<template>
  <div class="app-container">
    <el-row v-show="moreQueryVisible">
      <el-form ref="queryForm" :inline="true" :model="queryParams" size="mini">
        <el-row>
          <el-form-item label="流程名称" prop="approveName">
            <el-input v-model="queryParams.approveName"></el-input>
          </el-form-item>
          <el-form-item label="启用状态" prop="status">
            <el-select v-model="queryParams.status" clearable placeholder="请选择" style="width: 120px">
              <el-option
                v-for="item in dict.type.EnableOrDisable"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </el-form-item>
        </el-row>
        <el-row>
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
        </el-row>
        <el-row>
          <el-form-item>
            <el-button-group>
              <el-button icon="el-icon-search" type="primary" @click="handleQuery">检索 </el-button>
              <el-button @click="moreQueryVisible = false">返回</el-button>
            </el-button-group>
          </el-form-item>
        </el-row>
      </el-form>
    </el-row>
    <el-row :gutter="24">
      <el-col :span="12" class="mb12">
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="el-icon-plus" size="small" @click="handleAdd">新增</el-button>
          </el-col>
        </el-row>
      </el-col>
      <el-col v-show="!moreQueryVisible" :span="12">
        <el-form ref="queryForm" :inline="true" :model="queryParams" class="el-form-search" size="mini">
          <el-form-item prop="approveName">
            <el-input v-model="queryParams.approveName" placeholder="请输入流程名称"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" icon="el-icon-search" @click="handleQuery">检索</el-button>
              <el-button @click="moreQueryVisible = true">高级检索</el-button>
            </el-button-group>
          </el-form-item>
        </el-form>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="approveList">
      <el-table-column align="center" label="流程编号" prop="id" width="180" />
      <el-table-column align="left" label="流程名称" prop="approveName" />
      <el-table-column align="center" label="启用状态" prop="status" width="180">
        <template slot-scope="scope">
          <enable-or-disable-switch
            v-model="scope.row.status"
            :enable-or-disable="dict.type.EnableOrDisable"
            @change="handleApproveStatusClick(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建人" prop="createBy" width="180" />
      <el-table-column align="center" label="创建时间" prop="createTime" width="180" />
      <el-table-column align="center" label="申请数量" prop="applyNum" width="180" />
      <el-table-column align="center" label="节点设置" width="180">
        <template slot-scope="scope">
          <i
            v-if="scope.row.status === dict.type.EnableOrDisable.find(dict => dict.label === '禁用').value"
            class="el-icon-s-tools cursor-pointer"
            @click="handleNodeSettingClick(scope.row)"
          ></i>
          <span v-else>禁用后才能设置</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180">
        <template v-if="scope.row.roleId !== 1" slot-scope="scope">
          <!-- todo: fix permi error-->
          <el-button
            v-hasPermi="['system:role:edit']"
            icon="el-icon-edit"
            size="small"
            type="text"
            @click="handleUpdate(scope.row)"
            >修改
          </el-button>
          <!--          todo: fix permi error-->
          <el-button
            v-hasPermi="['system:role:remove']"
            icon="el-icon-delete"
            size="small"
            type="text"
            @click="handleDelete(scope.row)"
            >删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="total > 0"
      :limit.sync="queryParams.pageSize"
      :page.sync="queryParams.pageNum"
      :total="total"
      @pagination="getList"
    />
    <!-- 新增流程对话框 -->
    <approve-detail-dialog ref="approveDetailDialog" :enable-or-disable="dict.type.EnableOrDisable" @ok="getList" />
    <!-- 设置流程节点对话框 -->
    <approve-nodes-dialog ref="approveNodesDialog" :yes-or-no="dict.type.YesOrNo" />
  </div>
</template>
<script>
  import { listApprove, approveStatusSwitch, deleteApprove } from '@/api/approve/approve'
  import ApproveDetailDialog from './approveDetailDialog'
  import ApproveNodesDialog from './approveNodesDialog'
  import EnableOrDisableSwitch from '@/components/EnableOrDisableSwitch'

  export default {
    name: 'Approve',
    components: {
      ApproveDetailDialog,
      ApproveNodesDialog,
      EnableOrDisableSwitch,
    },
    dicts: ['EnableOrDisable', 'YesOrNo'],
    data() {
      return {
        approveList: [],
        moreQueryVisible: false,
        // 遮罩层
        loading: true,
        // 总条数
        total: 0,
        // 查询参数
        queryParams: {},
      }
    },
    created() {
      this.getList()
    },
    methods: {
      getList() {
        this.loading = true
        listApprove(this.queryParams).then(response => {
          this.approveList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleQuery() {
        this.queryParams.pageNum = 1
        this.getList()
      },
      // 新增流程
      handleAdd() {
        this.$refs.approveDetailDialog.show()
      },
      // 修改流程
      handleUpdate(row) {
        this.$refs.approveDetailDialog.show(row)
      },
      handleApproveStatusClick(row) {
        approveStatusSwitch(row)
          .then(() => {
            this.getList()
          })
          .catch(() => {
            this.getList()
          })
      },
      // 设置流程
      handleNodeSettingClick(row) {
        this.$refs.approveNodesDialog.show(row)
      },
      handleDelete(row) {
        this.$modal
          .confirm('是否确认删除？')
          .then(() => {
            deleteApprove(row.id).then(() => {
              this.$modal.msgSuccess('删除成功！')
            })
          })
          .then(() => {
            this.getList()
          })
      },
    },
  }
</script>
<style scoped>
  .cursor-pointer {
    cursor: pointer;
  }
</style>
