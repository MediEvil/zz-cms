<template>
  <div class="app-container">
    <div>
      <el-button
        type="primary"
        plain
        icon="el-icon-plus"
        size="small"
        @click="handleAdd"
        style="float: left; margin-right: 16px"
        v-hasPermi="['information:themeClassification:add']"
        >新增</el-button
      >
      <el-button type="info" plain icon="el-icon-sort" size="small" @click="toggleExpandAll">展开 / 折叠</el-button>
    </div>

    <el-table
      v-if="refreshTable"
      v-loading="loading"
      :data="themeList"
      row-key="id"
      style="margin-top: 20px"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column prop="themeName" label="主题分类名称"></el-table-column>
      <el-table-column prop="themeCode" label="主题分类编码" align="center" width="200"></el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center" width="200"></el-table-column>
      <el-table-column :label="$t('Common.Operation')" width="300" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="small"
            type="text"
            icon="el-icon-edit"
            v-hasPermi="['information:themeClassification:edit']"
            @click="handleUpdate(scope.row)"
            >编辑</el-button
          >
          <el-button
            size="small"
            type="text"
            icon="el-icon-plus"
            v-hasPermi="['information:themeClassification:add']"
            @click="handleAdd(scope.row)"
            >新增</el-button
          >
          <el-button
            v-if="scope.row.parentId != 0"
            size="small"
            type="text"
            icon="el-icon-delete"
            v-hasPermi="['information:themeClassification:delete']"
            @click="handleDelete(scope.row)"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑 Dialog -->
    <el-dialog :title="title" :visible.sync="open" width="650px" append-to-body :close="cancel">
      <el-form ref="form" :model="form" :rules="rules" label-width="140px">
        <el-row v-if="form.id && form.id > 0">
          <el-form-item v-if="form.parentId > 0" :label="$t('System.Dept.ParentDept')" prop="parentId">
            <el-tag>{{ form.parentName }}</el-tag>
          </el-form-item>
        </el-row>
        <el-row v-else>
          <el-form-item label="上级组配名称">
            <treeselect
              v-model="form.parentId"
              :options="themeOptions"
              :normalizer="normalizer"
              placeholder="请选择上级组配名称"
            />
          </el-form-item>
        </el-row>
        <el-form-item label="主题分类名称" prop="themeName">
          <el-input v-model="form.themeName" />
        </el-form-item>
        <el-form-item label="主题分类编码" prop="themeCode">
          <el-input v-model="form.themeCode" :disabled="disabled" />
        </el-form-item>
        <el-form-item label="源分类编码" prop="sourceThemeCode">
          <el-input v-model="form.sourceThemeCode" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" :rows="7" v-model="form.remark" />
        </el-form-item>
        <el-form-item label="换成文时期排序">
          <el-select v-model="form.writtenDateSort" placeholder="请选择" class="ipt-width">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value">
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
    getThemeList,
    addThemeList,
    editThemeList,
    deleteThemeList,
    themeListDetail,
  } from '@/api/extend/themeClassification'

  import Treeselect from '@riophae/vue-treeselect'
  import '@riophae/vue-treeselect/dist/vue-treeselect.css'

  export default {
    name: 'themeClassification',
    components: { Treeselect },
    data() {
      return {
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: true,
        // 表格树数据
        themeList: [],
        // 部门树选项
        themeOptions: [],
        // 弹出层标题
        title: '',
        // 是否显示弹出层
        open: false,
        // 是否展开，默认全部展开
        isExpandAll: true,
        // 重新渲染表格状态
        refreshTable: true,
        // 表单参数
        form: {
          themeName: undefined,
          themeCode: undefined,
          sourceThemeCode: undefined,
          remark: undefined,
          writtenDateSort: 0,
        },
        // 表单校验
        rules: {
          themeName: [{ required: true, message: '请输入主题名称', trigger: 'blur' }],
          themeCode: [
            { required: true, message: '请输入主题编码', trigger: 'blur' },
            {
              pattern: /^[a-zA-Z0-9_-]{3,16}$/,
              message: '请输入至少三位的英文及数字的编码',
            },
          ],
          sourceThemeCode: [
            {
              pattern: /^[a-zA-Z0-9_-]{3,16}$/,
              message: '请输入至少三位的英文及数字的编码',
            },
          ],
        },
        orderOptions: [
          {
            value: 0,
            label: '倒序',
          },
          {
            value: 1,
            label: '正序',
          },
        ],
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
        getThemeList().then(response => {
          this.themeList = this.handleTree(response.data.rows, '0', 'id')
          this.loading = false
        })
      },
      normalizer(node) {
        if (node.children && !node.children.length) {
          delete node.children
        }
        return {
          id: node.id,
          label: node.themeName,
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
          themeName: undefined,
          themeCode: undefined,
          sourceThemeCode: undefined,
          remark: undefined,
          writtenDateSort: 0,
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
        this.title = '新建主题'
        getThemeList().then(response => {
          console.log(response)
          this.themeOptions = this.handleTree(response.data.rows, '0', 'id')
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
        themeListDetail(row.id).then(response => {
          this.form = response.data
          this.open = true
          this.title = '编辑主题'
        })
        this.disabled = true
      },
      /** 提交按钮 */
      submitForm: function () {
        this.$refs['form'].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editThemeList(this.form).then(response => {
                this.$modal.msgSuccess(this.$t('Common.Success'))
                this.open = false
                this.reset()
                this.getList()
              })
            } else {
              let params = this.form
              params.parentId = this.form.parentId ? this.form.parentId : 0
              addThemeList(params).then(response => {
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
          .confirm(this.$t('System.Dept.ConfirmDelete', [row.themeName]))
          .then(function () {
            return deleteThemeList(row.id)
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
