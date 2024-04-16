<template>
  <div class="app-container">
    <div style="display: flex; align-items: center; justify-content: space-between">
      <div>
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="small"
          @click="handleAdd"
          v-hasPermi="['information:node:add']"
          style="float: left; margin-right: 16px"
          >新增</el-button
        >
        <el-button type="info" plain icon="el-icon-sort" size="small" @click="toggleExpandAll">展开 / 折叠</el-button>
      </div>
      <div>
        <el-input
          v-model="queryParams.keyWord"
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
      :data="nodesLsit"
      row-key="id"
      style="margin-top: 20px"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column prop="nodeName" label="节点名称"></el-table-column>
      <el-table-column prop="areaCode" label="地区编码" align="center" width="200"></el-table-column>
      <el-table-column prop="sourceAreaCode" label="源地区编码" align="center" width="200"></el-table-column>
      <el-table-column :label="$t('Common.Operation')" width="300" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="small"
            type="text"
            icon="el-icon-edit"
            v-hasPermi="['information:node:edit']"
            @click="handleUpdate(scope.row)"
            >编辑</el-button
          >
          <el-button
            size="small"
            type="text"
            icon="el-icon-plus"
            v-hasPermi="['information:node:add']"
            @click="handleAdd(scope.row)"
            >新增</el-button
          >
          <el-button
            v-if="scope.row.parentId != 0"
            size="small"
            type="text"
            icon="el-icon-delete"
            v-hasPermi="['information:node:delete']"
            @click="handleDelete(scope.row)"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑 Dialog -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body :close="cancel">
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-row v-if="form.id && form.id > 0">
          <el-form-item v-if="form.parentId > 0" label="上级节点" prop="parentId">
            <el-tag>{{ form.parentName }}</el-tag>
          </el-form-item>
        </el-row>
        <el-row v-else>
          <el-form-item label="上级组配名称">
            <treeselect
              v-model="form.parentId"
              :options="nodeOptions"
              :normalizer="normalizer"
              placeholder="请选择上级组配名称"
            />
          </el-form-item>
        </el-row>
        <el-form-item label="节点名称" prop="nodeName">
          <el-input v-model="form.nodeName"></el-input>
        </el-form-item>
        <el-form-item label="地区编码" prop="areaCode">
          <el-input v-model="form.areaCode" :disabled="disabled"></el-input>
        </el-form-item>
        <el-form-item label="源地区编码" prop="sourceAreaCode">
          <el-input v-model="form.sourceAreaCode"></el-input>
        </el-form-item>
        <el-form-item label="机构简称">
          <el-input v-model="form.agencyShortName"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address"></el-input>
        </el-form-item>
        <el-form-item label="邮编">
          <el-input v-model="form.zipCode"></el-input>
        </el-form-item>
        <el-form-item label="联系号码" prop="telephone">
          <el-input v-model="form.telephone"></el-input>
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
  import { getNodesList, addNodesList, editNodesList, deleteNodesList, nodesListDetail } from '@/api/extend/nodes'

  import Treeselect from '@riophae/vue-treeselect'
  import '@riophae/vue-treeselect/dist/vue-treeselect.css'

  export default {
    name: 'nodes',
    components: { Treeselect },
    data() {
      return {
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: true,
        // 表格树数据
        nodesLsit: [],
        // 部门树选项
        nodeOptions: [],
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
          keyWord: undefined,
        },
        // 表单参数
        form: {
          nodeName: undefined,
          areaCode: undefined,
          sourceAreaCode: undefined,
          agencyShortName: undefined,
          address: undefined,
          zipCode: undefined,
          telephone: undefined,
        },
        // 表单校验
        rules: {
          nodeName: [{ required: true, message: '请输入节点名称', trigger: 'blur' }],
          areaCode: [
            { required: true, message: '请输入地区编码', trigger: 'blur' },
            {
              pattern: /^[a-zA-Z0-9_-]{3,16}$/,
              message: '请输入至少三位的英文及数字的编码',
            },
          ],
          sourceAreaCode: [
            {
              pattern: /^[a-zA-Z0-9_-]{3,16}$/,
              message: '请输入至少三位的英文及数字的编码',
            },
          ],
          telephone: [
            {
              pattern: /^(13[0-9]|14[5-9]|15[0-35-9]|166|17[2-8]|18[0-9]|19)\d{8}$/,
              message: '请输入正确的手机号码',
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
        getNodesList(this.queryParams).then(response => {
          this.nodesLsit = this.handleTree(response.data.rows, '0', 'id')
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
          label: node.nodeName,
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
          nodeName: undefined,
          areaCode: undefined,
          sourceAreaCode: undefined,
          agencyShortName: undefined,
          address: undefined,
          zipCode: undefined,
          telephone: undefined,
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
        this.title = '新建节点'
        getNodesList().then(response => {
          this.nodeOptions = this.handleTree(response.data.rows, '0', 'id')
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
        nodesListDetail(row.id).then(response => {
          this.form = response.data
          this.open = true
          this.title = '编辑节点'
        })
        this.disabled = true
      },
      /** 提交按钮 */
      submitForm: function () {
        this.$refs['form'].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editNodesList(this.form).then(response => {
                this.$modal.msgSuccess(this.$t('Common.Success'))
                this.open = false
                this.getList()
              })
            } else {
              let params = this.form
              params.parentId = this.form.parentId ? this.form.parentId : 0
              addNodesList(params).then(response => {
                this.$modal.msgSuccess(this.$t('Common.Success'))
                this.open = false
                this.getList()
              })
            }
          }
        })
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        this.$modal
          .confirm(this.$t('System.Dept.ConfirmDelete', [row.nodeName]))
          .then(function () {
            return deleteNodesList(row.id)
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
