<template>
  <div class="app-container">
    <!-- 搜索 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="流程层级" prop="approveLevel">
        <el-input
          v-model="queryParams.approveLevel"
          placeholder="流程层级"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="流程名称" prop="approveName">
        <el-input
          v-model="queryParams.approveName"
          placeholder="流程名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="流程状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in stateOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
      </el-form-item>
    </el-form>

    <!-- 新增 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd()"
          v-hasPermi="['approve:define:add']"
          >新增
        </el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="listData">
      <el-table-column label="流程ID" align="center" prop="id" />
      <el-table-column label="流程层级" align="center" prop="approveLevel" />
      <el-table-column label="流程名称" align="center" prop="approveName" />
      <el-table-column label="创建时间" align="center" prop="createTime" />

      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status != 0 ? '冻结' : '启用' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="类型" align="center" prop="type">
        <template slot-scope="scope">
          <span>{{ scope.row.type == 0 ? '审批完成后发布' : '审批完成后待发布' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleChange(scope.row)"
            v-hasPermi="['approve:define:edit']"
            >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleFreeze(scope.row)"
            v-hasPermi="['approve:define:freeze']"
            >{{ scope.row.status == 0 ? '冻结' : '启用' }}
          </el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['approve:define:delete']"
            >删除
          </el-button>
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

    <!-- 新增弹出框 -->
    <el-dialog :title="title" :visible.sync="open" width="70%" append-to-body style="margin-top: 10vh">
      <view-list ref="viewList"></view-list>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">确 定</el-button>
        <el-button @click="open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { list, addList, editList, freezeList, deleteList } from '@/api/process/definition'
  import viewList from './viewList.vue'

  export default {
    name: 'Definition',
    components: {
      viewList,
    },
    data() {
      return {
        modelVisible: false,
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // VIEW表格数据
        listData: [],
        // 弹出层标题
        title: '',
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          approveLevel: null,
          approveName: null,
          status: null,
        },
        stateOptions: [
          {
            dictLabel: '冻结',
            dictValue: 1,
          },
          {
            dictLabel: '启用',
            dictValue: 0,
          },
        ],
      }
    },
    created() {
      this.getList()
    },
    methods: {
      /** 查询Definition列表 */
      getList() {
        this.loading = true
        list(this.queryParams).then(response => {
          this.listData = response.data.rows
          this.total = Number(response.data.total)
          this.loading = false
        })
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1
        this.getList()
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm('queryForm')
      },
      // 点击新增
      handleAdd() {
        this.open = true
        this.title = '新增流程'
        this.$nextTick(() => {
          this.$refs['viewList'].init(null)
        })
      },
      // 点击修改
      handleChange(row) {
        this.open = true
        this.title = '修改流程'
        this.$nextTick(() => {
          this.$refs['viewList'].init(row.id)
        })
      },

      // 提交
      submitFileForm() {
        let inputData = this.$refs['viewList'].checkInput()
        if (inputData.flag) {
          if (inputData.approveId == null) {
            this.open = false
            addList(inputData.form).then(res => {
              if (res.code == 200) {
                this.$modal.msgSuccess('新增成功')
                this.getList()
              } else {
                this.$modal.msgSuccess('新增失败')
              }
            })
          } else {
            this.open = false
            editList(inputData.form).then(res => {
              if (res.code == 200) {
                this.$modal.msgSuccess('修改成功')
                this.getList()
              } else {
                this.$modal.msgSuccess('修改失败')
              }
            })
          }
        }
      },
      /** 删除 */
      handleDelete(row) {
        let text = row.approveName
        this.$confirm('是否确认删除流程名称为"' + text + '"的数据项?', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        })
          .then(function () {
            return deleteList(row.id)
          })
          .then(() => {
            this.$modal.msgSuccess('删除成功')
            this.getList()
          })
      },

      // 启动和冻结
      handleFreeze(row) {
        let text = row.status == '1' ? '启动' : '冻结'
        this.$confirm('确认要' + text + '流程定义吗?', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        })
          .then(function () {
            if (row.status == 0) {
              var data = { id: row.id, status: 1 }
              return freezeList(data)
            } else {
              var data = { id: row.id, status: 0 }
              return freezeList(data)
            }
          })
          .then(() => {
            this.$modal.msgSuccess('转换成功')
            this.getList()
          })
      },
    },
  }
</script>
