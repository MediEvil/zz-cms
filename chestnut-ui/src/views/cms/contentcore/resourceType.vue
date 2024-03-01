<template>
  <!-- 操作及搜索 -->
  <el-container>
    <el-header style="height: 40px">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-row :gutter="10">
            <el-col :span="1.5">
              <el-button plain type="info" icon="el-icon-circle-plus" size="mini" @click="handleAdd">新增</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button plain type="info" icon="el-icon-remove" size="mini" :disabled="multiple" @click="handleDelate"
                >删除</el-button
              >
            </el-col>
          </el-row>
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
              <el-input v-model="queryParams.sourceName" placeholder="请输入类别名称"></el-input>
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
        ref="resourceTypeList"
        :data="resourceTypeList"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        size="mini"
      >
        <el-table-column type="selection" width="50" align="center" />

        <el-table-column label="类别名称" prop="className" align="left" />

        <el-table-column label="说明" width="300" prop="illustrate" align="left" />

        <el-table-column label="作者" width="180" prop="createBy" align="center" />

        <el-table-column label="创建时间" width="280" prop="createTime" align="center" />

        <el-table-column label="编辑" width="100" align="center">
          <template slot-scope="scope">
            <div class="svg-style" @click="handleRowEdit(scope.row)">
              <img src="../../../assets/images/editor.png" alt="" />
            </div>
          </template>
        </el-table-column>

        <el-table-column label="共享" width="100" align="center">
          <template slot-scope="scope">
            <div class="svg-style" @click="handleRowShare(scope.row)">
              <img src="../../../assets/images/addFile.png" alt="" />
            </div>
          </template>
        </el-table-column>
      </el-table>
      <pagination
        v-show="total > 0"
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="loadresourceTypeList"
      />
    </el-main>

    <!-- 新增和修改的dialog -->
    <el-dialog :title="title" :visible.sync="openAddDialog" width="500px" append-to-body @close="handleCloseDialog">
      <el-form ref="addForm" :model="addForm" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="className">
          <el-input v-model="addForm.className" size="medium" />
        </el-form-item>
        <el-form-item label="说明" prop="illustrate">
          <el-input type="textarea" v-model="addForm.illustrate" size="medium" :rows="8" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">{{ $t('Common.Confirm') }}</el-button>
        <el-button @click="handleDialogClose">{{ $t('Common.Cancel') }}</el-button>
      </div>
    </el-dialog>
  </el-container>
</template>
<script>
  import { getResourceTypeList, addResourceOrClass, editFile, deleteType } from '@/api/contentcore/resourceClass'

  export default {
    name: 'resourceType',
    data() {
      return {
        // 遮罩层
        loading: false,
        // 查询参数
        total: 0,
        multiple: true,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          sourceName: undefined,
          parentId: 0,
        },
        // 资源类别列表
        resourceTypeList: [],
        // 搜索资源名
        resourceTypeName: '',
        // 选中的内容
        selectedRows: [],
        // 新建文件/目录弹窗
        openAddDialog: false,
        title: undefined,
        // 新增数据
        addForm: {
          parentId: undefined,
          className: undefined,
          illustrate: undefined,
        },
        rules: {
          className: [
            { required: true, message: '请输入名称', trigger: 'blur' },
            { min: 3, message: '长度最少 2 个字符', trigger: 'blur' },
          ],
        },
      }
    },
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (JSON.stringify(newVal) !== '{}') {
            // 树状图最上级点击 不需要跳转页面
            if (!newVal.isRoot) {
              if (newVal.children) {
                this.queryParams.parentId = newVal.id
                this.addForm.parentId = newVal.id
                this.loadresourceTypeList()
              }
            }
          }
        },
        immediate: true,
      },
    },
    methods: {
      // 列表初始化
      loadresourceTypeList() {
        this.loading = true
        getResourceTypeList(this.queryParams).then(response => {
          this.loading = false
          this.resourceTypeList = response.data.rows
          this.total = parseInt(response.data.total)
        })
      },
      // 点击搜索
      handleQuery() {
        this.queryParams.pageNum = 1
        this.loadresourceTypeList()
      },
      // 点击新增
      handleAdd() {
        this.title = '新增'
        this.openAddDialog = true
      },
      // 点击修改
      handleRowEdit(row) {
        this.title = '修改'
        this.addForm.sort = row.sort
        this.addForm.id = row.id
        this.addForm.className = row.className
        this.addForm.illustrate = row.illustrate
        this.openAddDialog = true
      },
      // 点击分享
      handleRowShare(row) {},
      // 删除
      handleDelate() {
        let params = []
        this.selectedRows.forEach(item => {
          params.push({ id: item.id })
        })
        this.delete(params)
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.selectedRows = selection.map(item => item)
        this.single = selection.length != 1
        this.multiple = !selection.length
      },
      toggleAllCheckedRows() {
        this.selectedRows.forEach(row => {
          this.$refs.resourceTypeList.toggleRowSelection(row, false)
        })
        this.selectedRows = []
      },
      // 关闭dialog
      handleDialogClose() {
        this.openAddDialog = false
        this.resetAddForm()
      },
      // 监听dialog关闭
      handleCloseDialog() {
        this.openAddDialog = false
        this.resetAddForm()
      },
      // 提交修改或新增
      submitForm() {
        this.$refs['addForm'].validate(valid => {
          if (valid) {
            if (this.title == '新增') {
              let format = new FormData()
              let parmas = {
                parentId: this.addForm.parentId,
                className: this.addForm.className,
                illustrate: this.addForm.illustrate == undefined ? '' : this.addForm.illustrate,
              }
              for (let key in parmas) {
                format.append(key, parmas[key])
              }
              addResourceOrClass(format).then(response => {
                this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
                this.openAddDialog = false
                this.resetAddForm()
                this.loadresourceTypeList()
              })
            } else {
              let params = {
                id: this.addForm.id,
                className: this.addForm.className,
                illustrate: this.addForm.illustrate == undefined ? '' : this.addForm.illustrate,
                sort: this.addForm.sort,
              }
              editFile(params).then(response => {
                this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
                this.openAddDialog = false
                this.resetAddForm()
                this.loadresourceTypeList()
              })
            }
          }
        })
      },
      // 重置表单数据
      resetAddForm() {
        this.addForm.className = undefined
        this.addForm.illustrate = undefined
        this.addForm.id = undefined
        this.addForm.sort = undefined
        this.$store.dispatch('GenerateRoutes').then(accessRoutes => {
          // 根据roles权限生成可访问的路由表
        })
      },
      // 提交删除
      delete(params) {
        this.$modal
          .confirm(this.$t('Common.ConfirmDelete'))
          .then(function () {
            return deleteType(params)
          })
          .then(() => {
            this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'))
            this.resetAddForm()
            this.loadresourceTypeList()
          })
      },
    },
  }
</script>
<style>
  .svg-style {
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
  }
</style>
