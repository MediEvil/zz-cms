<template>
  <el-dialog
    title="选择录入人"
    :visible.sync="visible"
    width="40%"
    :close-on-click-modal="false"
    :before-close="handleClose"
    append-to-body
  >
    <el-form
      v-show="showSearch"
      :model="queryParams"
      ref="queryForm"
      size="small"
      class="el-form-search"
      style="text-align: left"
      :inline="true"
      label-width="80px"
    >
      <div class="mb12">
        <el-form-item prop="title" label="关键字">
          <el-input
            v-model="queryParams.keyWord"
            :placeholder="$t('CMS.Content.Placeholder.Title')"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item prop="contentType" label="检索范围">
          <el-select v-model="queryParams.type" style="width: 125px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
      </div>

      <div class="mb12">
        <el-form-item label="所属机构">
          <el-input
            v-model="queryParams.deptName"
            placeholder="选择所属机构"
            @focus="handleFocus()"
            clearable
            @clear="handleClear()"
          >
            <el-button slot="append" icon="el-icon-document-checked"> </el-button>
          </el-input>
        </el-form-item>
      </div>

      <organization-dialog
        id="organization-dialog"
        ref="organizationDialog"
        :openOrganization.sync="openOrganizationDialog"
        @ok="handleOk"
        style="margin-top: -30px"
      />

      <div class="mb12">
        <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
        <el-button icon="el-icon-back" size="mini" class="ml10" @click="showSearch = !showSearch">返回</el-button>
      </div>
    </el-form>

    <div v-show="!showSearch" class="mb12">
      <el-input
        v-model="queryParams.keyWord"
        size="mini"
        placeholder="输入关键字"
        clearable
        style="width: 200px"
        class="mr10"
      />
      <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
      <el-button icon="el-icon-plus" size="mini" class="ml10" @click="showSearch = !showSearch">高级搜索</el-button>
    </div>

    <el-button class="mb12" size="mini" icon="el-icon-check" @click="handleSubmit">选择</el-button>

    <el-table v-loading="loading" size="small" ref="selectList" :data="userList" @selection-change="selectedChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="姓名" :show-overflow-tooltip="true" width="140px" prop="nickName" />
      <el-table-column label="登录名" :show-overflow-tooltip="true" width="140px" prop="userName" />
      <el-table-column label="所属机构" :show-overflow-tooltip="true" prop="deptName" />
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="loadUserList"
    />
  </el-dialog>
</template>

<script>
  import organizationDialog from '@/views/cms/contentcore/organizationDialog'
  import { getUserList } from '@/api/contentcore/content'

  export default {
    name: 'editorDialog',
    components: {
      organizationDialog,
    },
    props: {
      open: {
        type: Boolean,
        default: false,
      },
    },
    data() {
      return {
        showSearch: false,
        loading: false,
        userList: null,
        selectList: [],
        openOrganizationDialog: false,
        // 总条数
        total: 0,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          keyWord: undefined,
          type: 'all',
        },
        visible: this.open,
        typeOptions: [
          {
            value: 'all',
            label: '全部',
          },
          {
            value: 'nickName',
            label: '姓名',
          },
          {
            value: 'userName',
            label: '登录名',
          },
        ],
      }
    },
    watch: {
      open() {
        this.visible = this.open
        this.loadUserList()
      },
    },
    methods: {
      handleFocus() {
        this.openOrganizationDialog = true
        this.$nextTick(() => {
          this.$refs['organizationDialog'].init()
        })
      },
      handleClear() {
        this.$set(this.queryParams, this.queryParams.organization, undefined)
        delete this.queryParams.organizatioId
      },
      loadUserList() {
        this.loading = true
        getUserList(this.queryParams).then(response => {
          this.userList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      selectedChange(selection) {
        this.selectList = []
        if (selection.length > 1) {
          this.$refs.selectList.clearSelection()
          this.$refs.selectList.toggleRowSelection(selection[selection.length - 1])
        }
        this.selectList = [selection[selection.length - 1]]
      },
      handleQuery() {
        this.queryParams.pageNum = 1
        this.loadUserList()
      },
      handleSubmit() {
        if (this.selectList.length > 0) {
          this.$emit('ok', this.selectList)
        }
      },
      handleClose(done) {
        this.visible = false
        this.$emit('close')
        done()
      },
      handleOk(data) {
        this.openOrganizationDialog = false
        this.queryParams.deptName = data.label
        this.queryParams.deptId = data.id
      },
    },
  }
</script>

<style scoped lang="scss">
  ::v-deep .el-table .el-table__header-wrapper .el-checkbox {
    display: none;
  }
</style>
