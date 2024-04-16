<template>
  <div class="app-container">
    <el-form :model="queryParams" v-show="showSearch" ref="queryForm" size="small" :inline="true">
      <el-form-item label="关键字:">
        <el-input v-model="queryParams.keyWord" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="范围:">
        <el-select v-model="queryParams.searchArea" class="ipt-width">
          <el-option v-for="item in rangeOptions" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">检索</el-button>
        <el-button icon="el-icon-back" @click="showSearch = false">返回</el-button>
      </el-form-item>
    </el-form>

    <div style="display: flex; align-items: center; justify-content: space-between">
      <div>
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="small"
          @click="handleAdd"
          v-hasPermi="['information:groupClassification:add']"
          style="float: left; margin-right: 16px"
          >新增</el-button
        >
        <el-button plain icon="el-icon-sort" size="small" @click="toggleExpandAll">展开 / 折叠</el-button>
      </div>

      <div v-show="!showSearch">
        <el-input
          v-model="queryParams.keyWord"
          placeholder="请输入名称关键字"
          clearable
          style="width: 170px; margin-right: 10px"
          @keyup.enter.native="handleQuery"
        />
        <el-button type="primary" icon="el-icon-search" @click="handleQuery" size="small">检索</el-button>
        <el-button type="primary" icon="el-icon-search" @click="showSearch = true" size="small">高级检索</el-button>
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
      <el-table-column prop="classifyName" label="组配分类名称"></el-table-column>
      <el-table-column prop="classifyCode" label="组配分类编码" align="center" width="200"></el-table-column>
      <el-table-column prop="fileType" label="文件类型" align="center" width="200">
        <template slot-scope="scope">
          <span>{{ scope.row.fileType == 'N' ? '否' : '是' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="sourceClassifyCode" label="源分类编码" align="center" width="200"></el-table-column>
      <el-table-column :label="$t('Common.Operation')" width="300" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="small"
            type="text"
            icon="el-icon-edit"
            v-hasPermi="['information:groupClassification:edit']"
            @click="handleUpdate(scope.row)"
            >编辑</el-button
          >
          <el-button
            size="small"
            type="text"
            icon="el-icon-plus"
            v-hasPermi="['information:groupClassification:add']"
            @click="handleAdd(scope.row)"
            >新增</el-button
          >
          <el-button
            v-if="scope.row.parentId != 0"
            size="small"
            type="text"
            icon="el-icon-delete"
            v-hasPermi="['information:groupClassification:delete']"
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
          <el-form-item v-if="form.parentId > 0" label="上级组配名称" prop="parentId">
            <el-tag>{{ form.parentName }}</el-tag>
          </el-form-item>
        </el-row>
        <el-row v-else>
          <el-form-item label="上级组配名称" prop="parentId">
            <treeselect
              v-model="form.parentId"
              :options="groupOptions"
              :normalizer="normalizer"
              placeholder="请选择上级组配名称"
            />
          </el-form-item>
        </el-row>
        <el-form-item label="组配分类名称" prop="classifyName">
          <el-input v-model="form.classifyName" />
        </el-form-item>
        <el-form-item label="组配分类编码" prop="classifyCode">
          <el-input v-model="form.classifyCode" :disabled="disabled" />
        </el-form-item>
        <el-form-item label="文件类型">
          <el-switch v-model="form.fileType" active-value="Y" inactive-value="N" active-color="#13ce66" />
        </el-form-item>
        <el-form-item label="源分类编码" prop="sourceClassifyCode">
          <el-input v-model="form.sourceClassifyCode" />
        </el-form-item>
        <el-form-item label="该组配排序方式">
          <el-select v-model="form.classifySortOrder">
            <el-option v-for="item in sortOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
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
    getGroupList,
    addGroupList,
    editGroupList,
    deleteGroupList,
    groupListDetail,
  } from '@/api/extend/groupClassification'

  import Treeselect from '@riophae/vue-treeselect'
  import '@riophae/vue-treeselect/dist/vue-treeselect.css'

  export default {
    name: 'groupClassification',
    components: { Treeselect },
    data() {
      return {
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: false,
        // 表格树数据
        nodesLsit: [],
        // 部门树选项
        groupOptions: [],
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
          searchArea: undefined,
        },
        rangeOptions: [
          {
            value: 0,
            label: '全部',
          },
          {
            value: 1,
            label: '组配分类名称',
          },
          {
            value: 2,
            label: '组配分类编码',
          },
          {
            value: 3,
            label: '文件类型',
          },
          {
            value: 4,
            label: '组配源分类编码',
          },
        ],
        sortOptions: [
          {
            value: 0,
            label: '索引库默认',
          },
          {
            value: 1,
            label: '成文日期',
          },
          {
            value: 2,
            label: '显示时间',
          },
          {
            value: 3,
            label: '信息顺序号',
          },
        ],
        // 表单参数
        form: {
          classifyName: undefined,
          classifyCode: undefined,
          fileType: 'N',
          sourceClassifyCode: undefined,
          classifySortOrder: 0,
        },
        // 表单校验
        rules: {
          classifyName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
          classifyCode: [
            { required: true, message: '请输入组配编码', trigger: 'blur' },
            { pattern: /^[a-zA-Z0-9_-]{3,16}$/, message: '请输入至少三位的英文及数字的编码' },
          ],
          sourceClassifyCode: [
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
        getGroupList(this.queryParams).then(response => {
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
          label: node.classifyName,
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
          classifyName: undefined,
          classifyCode: undefined,
          fileType: 'N',
          sourceClassifyCode: undefined,
          classifySortOrder: 0,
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
        this.title = '新增组配分类'
        getGroupList().then(response => {
          this.groupOptions = this.handleTree(response.data.rows, '0', 'id')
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
        groupListDetail(row.id).then(response => {
          this.form = response.data
          this.open = true
          this.title = '编辑组配分类'
        })
        this.disabled = true
      },
      /** 提交按钮 */
      submitForm: function () {
        this.$refs['form'].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editGroupList(this.form).then(response => {
                this.$modal.msgSuccess(this.$t('Common.Success'))
                this.open = false
                this.reset()
                this.getList()
              })
            } else {
              let params = this.form
              params.parentId = this.form.parentId ? this.form.parentId : 0
              addGroupList(params).then(response => {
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
          .confirm(this.$t('System.Dept.ConfirmDelete', [row.classifyName]))
          .then(function () {
            return deleteGroupList(row.id)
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
