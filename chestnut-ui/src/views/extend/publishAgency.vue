<template>
  <div class="app-container">
    <div style="display: flex; align-items: center; justify-content: space-between">
      <div>
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="small"
          v-hasPermi="['information:publishAgency:add']"
          style="float: left; margin-right: 16px"
          @click="handleAdd"
          >新增</el-button
        >
        <el-button type="info" plain icon="el-icon-sort" size="small" @click="toggleExpandAll">展开 / 折叠</el-button>
      </div>
      <div>
        <el-input
          v-model="queryParams.keyword"
          placeholder="请输入名称关键字"
          clearable
          style="width: 170px; margin-right: 10px"
          @keyup.enter.native="handleQuery"
        />
        <el-button type="primary" icon="el-icon-search" @click="handleQuery" size="small">检索</el-button>
      </div>
    </div>

    <el-table
      v-if="refreshTable"
      v-loading="loading"
      :data="agencyList"
      row-key="id"
      style="margin-top: 20px"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column prop="agencyName" label="机构名称"></el-table-column>
      <el-table-column prop="agencyAbbreviation" label="机构简称" align="center" width="200"></el-table-column>
      <el-table-column prop="agencyCode" label="机构代码" align="center" width="200"></el-table-column>
      <el-table-column :label="$t('Common.Operation')" width="300" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="small"
            type="text"
            icon="el-icon-edit"
            v-hasPermi="['information:publishAgency:add']"
            @click="handleUpdate(scope.row)"
            >编辑</el-button
          >
          <el-button
            size="small"
            type="text"
            icon="el-icon-plus"
            v-hasPermi="['information:publishAgency:add']"
            @click="handleAdd(scope.row)"
            >新增</el-button
          >
          <el-button
            v-if="scope.row.parentId != 0"
            size="small"
            type="text"
            icon="el-icon-delete"
            v-hasPermi="['information:publishAgency:add']"
            @click="handleDelete(scope.row)"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑 Dialog -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body :close="cancel">
      <el-form ref="form" :model="form" :rules="rules" label-width="160px">
        <el-row v-if="form.id && form.id > 0">
          <el-form-item v-if="form.parentId > 0" label="上级机构名称" prop="parentId">
            <el-tag>{{ form.parentName }}</el-tag>
          </el-form-item>
        </el-row>
        <el-row v-else>
          <el-form-item label="上级机构名称" prop="parentId">
            <treeselect
              v-model="form.parentId"
              :options="agencyOptions"
              :normalizer="normalizer"
              placeholder="请选择上级机构名称"
            />
          </el-form-item>
        </el-row>
        <el-form-item label="机构名称" prop="agencyName">
          <el-input v-model="form.agencyName"></el-input>
        </el-form-item>
        <el-form-item label="机构简称" prop="agencyAbbreviation">
          <el-input v-model="form.agencyAbbreviation"></el-input>
        </el-form-item>
        <el-form-item label="机构代码(机构描述)" prop="agencyCode">
          <el-input v-model="form.agencyCode"></el-input>
        </el-form-item>
        <el-form-item label="组织机构代码" prop="organizationAgencyCode">
          <el-input v-model="form.organizationAgencyCode" :disabled="disabled"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="cancel">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    getPublishAgencyList,
    addPublishAgencyList,
    editPublishAgencyList,
    deletePublishAgencyList,
    publishAgencyListDetail,
  } from '@/api/extend/publishAgency'

  import Treeselect from '@riophae/vue-treeselect'
  import '@riophae/vue-treeselect/dist/vue-treeselect.css'

  export default {
    name: 'publishAgency',
    components: { Treeselect },
    data() {
      return {
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: true,
        // 表格树数据
        agencyList: [],
        // 部门树选项
        agencyOptions: [],
        // 弹出层标题
        title: '',
        // 是否显示弹出层
        open: false,
        // 是否展开，默认全部展开
        isExpandAll: true,
        // 重新渲染表格状态
        refreshTable: true,
        // 查询参数
        queryParams: {
          keyword: undefined,
        },
        // 表单参数
        form: {
          agencyName: undefined,
          agencyAbbreviation: undefined,
          agencyCode: undefined,
          organizationAgencyCode: undefined,
        },
        // 表单校验
        rules: {
          agencyName: [{ required: true, message: '请输入机构名称', trigger: 'blur' }],
          agencyAbbreviation: [{ required: true, message: '请输入机构简称', trigger: 'blur' }],
          agencyCode: [{ required: true, message: '请输入机构代码', trigger: 'blur' }],
          organizationAgencyCode: [
            { required: true, message: '请输入组织机构代码', trigger: 'blur' },
            {
              pattern: /^[a-zA-Z0-9_-]{3,16}$/,
              message: '请输入至少三位的英文及数字的编码',
            },
          ],
        },
        disabled: false,
      }
    },
    created() {
      this.getList()
    },
    methods: {
      /** 查询部门列表 */
      getList() {
        this.loading = true
        getPublishAgencyList(this.queryParams).then(response => {
          this.agencyList = this.handleTree(response.data.rows, '0', 'id')
          this.loading = false
        })
      },
      /** 转换数据结构 */
      normalizer(node) {
        if (node.children && !node.children.length) {
          delete node.children
        }
        return {
          id: node.id,
          label: node.agencyName,
          children: node.children,
        }
      },
      // 取消按钮
      cancel() {
        this.open = false
        this.disabled = false
        this.reset()
      },
      // 表单重置
      reset() {
        this.form = {
          agencyName: undefined,
          agencyAbbreviation: undefined,
          agencyCode: undefined,
          organizationAgencyCode: undefined,
        }
        this.resetForm('form')
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.getList()
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm('queryForm')
        this.handleQuery()
      },
      /** 新增按钮操作 */
      handleAdd(row) {
        this.reset()
        if (row.id != undefined) {
          this.form.parentId = row.id ? row.id : 0
        }
        this.open = true
        this.title = '新增发布机构'
        getPublishAgencyList().then(response => {
          this.agencyOptions = this.handleTree(response.data.rows, '0', 'id')
        })
      },
      /** 展开/折叠操作 */
      toggleExpandAll() {
        this.refreshTable = false
        this.isExpandAll = !this.isExpandAll
        this.$nextTick(() => {
          this.refreshTable = true
        })
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset()
        publishAgencyListDetail(row.id).then(response => {
          this.form = response.data
          this.open = true
          this.title = '编辑发布机构'
        })
        this.disabled = true
      },
      /** 提交按钮 */
      submitForm: function () {
        this.$refs['form'].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editPublishAgencyList(this.form).then(response => {
                this.$modal.msgSuccess(this.$t('Common.Success'))
                this.open = false
                this.reset()
                this.getList()
              })
            } else {
              let params = this.form
              params.parentId = this.form.parentId ? this.form.parentId : 0
              addPublishAgencyList(params).then(response => {
                this.$modal.msgSuccess(this.$t('Common.Success'))
                this.open = false
                this.reset()
                this.getList()
              })
            }
          }
        })
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        this.$modal
          .confirm(this.$t('System.Dept.ConfirmDelete', [row.agencyName]))
          .then(function () {
            return deletePublishAgencyList(row.id)
          })
          .then(() => {
            this.getList()
            this.$modal.msgSuccess(this.$t('Common.Success'))
          })
          .catch(() => {})
      },
    },
  }
</script>
