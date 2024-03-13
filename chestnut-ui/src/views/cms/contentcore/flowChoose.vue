<template>
  <el-dialog
    title="流程选择"
    :visible.sync="visible"
    width="35%"
    append-to-body
    style="margin-top: 20vh"
    :close-on-click-modal="false"
  >
    <el-row :gutter="24">
      <el-col :span="12" class="mb12">
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button icon="el-icon-notebook-2" size="mini" @click="chooseHandle">选择</el-button>
          </el-col>
        </el-row>
      </el-col>
      <el-col :span="12">
        <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini" class="el-form-search">
          <el-form-item prop="flowName">
            <el-input v-model="queryParams.flowName" placeholder="请输入流程名称"> </el-input>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" icon="el-icon-search" @click="handleQuery">检索</el-button>
            </el-button-group>
          </el-form-item>
        </el-form>
      </el-col>
    </el-row>
    <el-table :data="flowList" v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column label="流程编号" align="center" prop="approveLevel" />
      <el-table-column label="流程名称" align="center" prop="name" />
    </el-table>
    <pagination
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <div slot="footer" class="dialog-footer">
      <el-button @click="handleCancel">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  export default {
    name: 'flowChoose',
    props: {
      open: {
        type: Boolean,
        default: false,
      },
    },
    data() {
      return {
        flowList: [
          {
            date: '2016-05-03',
            name: '王小虎',
            address: '上海市普陀区金沙江路 1518 弄',
          },
          {
            date: '2016-05-02',
            name: '王小虎',
            address: '上海市普陀区金沙江路 1518 弄',
          },
        ],
        // 遮罩层
        loading: false,
        visible: this.open,
        total: 0,
        // 查询参数
        queryParams: {
          pageSize: 10,
        },
        multipleSelection: [],
      }
    },
    watch: {
      open() {
        this.visible = this.open
      },
      visible(newVal) {
        if (!newVal) {
          this.handleCancel()
        } else {
          this.getList()
        }
      },
    },
    created() {
      this.getList()
    },
    methods: {
      getList() {
        this.multipleSelection = []
      },
      // 取消按钮
      handleCancel() {
        this.$emit('close')
      },
      handleQuery() {
        this.getList()
      },
      handleSelectionChange(val) {
        this.multipleSelection = val
      },
      chooseHandle() {
        this.$emit('close', this.multipleSelection)
      },
    },
  }
</script>

<style scoped></style>
