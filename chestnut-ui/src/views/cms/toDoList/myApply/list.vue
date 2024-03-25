<template>
  <div class="app-container">
    <el-row v-show="moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini">
        <el-row>
          <el-form-item label="申请名称" prop="contentName">
            <el-input v-model="queryParams.contentName"></el-input>
          </el-form-item>
          <el-form-item label="处理状态" prop="processStatus">
            <el-select v-model="queryParams.processStatus" clearable style="width: 120px">
              <el-option
                v-for="dict in dict.type.processStatus"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="申请时间" prop="applyTime">
            <el-date-picker v-model="queryParams.begin" type="date" value-format="yyyy-MM-dd" placeholder="选择日期">
            </el-date-picker>
            -
            <el-date-picker v-model="queryParams.end" type="date" value-format="yyyy-MM-dd" placeholder="选择日期">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" @click="handleQuery">检索</el-button>
              <el-button @click="goBack()">返回</el-button>
            </el-button-group>
          </el-form-item>
        </el-row>
      </el-form>
    </el-row>
    <el-row :gutter="24">
      <el-col :span="12" class="mb12">
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button size="mini" @click="openApplyRetuenPage">申请退回</el-button>
          </el-col>
        </el-row>
      </el-col>
      <el-col :span="12" v-show="!moreQueryVisible">
        <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini" class="el-form-search">
          <el-form-item prop="contentName">
            <el-input v-model="queryParams.contentName" placeholder="请输入关键字"> </el-input>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" @click="handleQuery">检索</el-button>
              <el-button type="default" @click="moreQueryVisible = true">高级检索</el-button>
            </el-button-group>
          </el-form-item>
        </el-form>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="contentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="60" align="center"></el-table-column>
      <el-table-column label="申请名称" prop="title" align="center">
        <template slot-scope="scope">
          <el-link @click="handleEdit(scope.row)" :title="scope.row.title" class="link-type">
            {{ scope.row.title }}({{ scope.row.siteName }},{{ scope.row.catalogName }})
          </el-link>
        </template>
      </el-table-column>
      <el-table-column label="流程名称" width="180" align="center" prop="approveName" />
      <el-table-column label="申请时间" width="180" align="center" prop="applyTime" />
      <el-table-column label="处理状态" width="180" align="center" prop="processStatus">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.processStatus" :value="scope.row.processStatus" />
        </template>
      </el-table-column>
      <el-table-column label="处理结果" width="180" align="center" prop="processResult">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.processResult" :value="scope.row.processResult" />
        </template>
      </el-table-column>
      <el-table-column label="当前环节" align="center" width="180" prop="nodeName">
        <template slot-scope="scope">
          <el-link @click="processTrack(scope.row)" class="link-type">
            {{ scope.row.nodeName }}
          </el-link>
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
    <!-- 不通过理由-->
    <el-dialog title="申请退回" :visible.sync="open" width="500px" append-to-body style="margin-top: 30vh">
      <el-form :inline="true" size="mini">
        <el-form-item label="申请退回理由" prop="returnReson">
          <el-input type="textarea" rows="6" v-model="returnReson" style="width: 300px"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="applyForReturn">提交</el-button>
        <el-button @click="open = false">取消</el-button>
      </div>
    </el-dialog>
    <!--    流程跟踪-->
    <process-track ref="processTrack"></process-track>
    <!-- 内容编辑 -->
    <el-dialog title="" :visible="editorDialogShow" :fullscreen="true" :showClose="false">
      <cms-content-editor
        ref="editor"
        :editorParams="editorParams"
        @close="editorDialogClose"
        style="margin-top: -30px"
      ></cms-content-editor>
    </el-dialog>
  </div>
</template>
<script>
  import * as toDoApi from '@/api/toDo/toDo'
  import CMSContentEditor from '@/views/cms/contentcore/contentEditor'
  import processTrack from '@/views/cms/toDoList/components/processTrack'

  export default {
    dicts: ['processStatus', 'processResult'],
    name: 'list',
    components: {
      'cms-content-editor': CMSContentEditor,
      processTrack: processTrack,
    },
    data() {
      return {
        editorParams: {},
        editorDialogShow: false,
        contentList: [],
        moreQueryVisible: false,
        // 遮罩层
        loading: true,
        // 总条数
        total: 0,
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          contentName: '',
          beginTime: '',
          endTime: '',
          processStatus: '',
          pageNum: 1,
          pageSize: 10,
        },
        returnReson: '',
        dialogForm: {},
        multipleSelection: [],
      }
    },
    created() {
      this.getList()
    },
    methods: {
      goBack() {
        this.moreQueryVisible = false
        this.resetForm('queryForm')
        this.queryParams.processStatus = undefined
        this.queryParams.begin = undefined
        this.queryParams.end = undefined
      },
      handleEdit(row) {
        this.openEditor(
          row.catalogId,
          row.contentId,
          row.contentType,
          row.approveId,
          row.copyType,
          row.siteName,
          row.contentApproveId,
        )
      },
      openEditor(
        catalogId,
        contentId,
        contentType = 'article',
        approveId = 0,
        copyType = 0,
        siteName,
        contentApproveId,
      ) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType,
        }
        this.$nextTick(() => {
          this.$refs.editor.showMyApplyButton(contentApproveId, siteName)
        })
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.getList()
      },
      getList() {
        this.loading = true
        toDoApi.myApplicationList(this.queryParams).then(response => {
          this.contentList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleQuery() {
        this.queryParams.beginTime = this.queryParams.begin ? this.queryParams.begin + ' 00:00:00' : undefined
        this.queryParams.endTime = this.queryParams.end ? this.queryParams.end + ' 23:59:59' : undefined
        this.queryParams.pageNum = 1
        this.getList()
      },
      openApplyRetuenPage() {
        if (this.multipleSelection.length > 0) {
          this.open = true
        } else {
          this.$message.warning('请选择要退回的申请。')
        }
      },
      // 申请退回
      applyForReturn() {
        this.multipleSelection.forEach(item => {
          item.remark = this.returnReson
        })
        toDoApi.applyReturn(this.multipleSelection).then(res => {
          this.getList()
          this.open = false
          this.$alert(
            '您有' + res.data + '条信息已经提交申请退回（处理完毕，暂停，初始节点的信息不能申请退回）!',
            '消息',
            {
              confirmButtonText: '确定',
            },
          )
        })
      },
      handleSelectionChange(val) {
        this.multipleSelection = val
      },
      processTrack(row) {
        this.$refs.processTrack.show(row.contentApproveId)
      },
    },
  }
</script>
<style scoped>
  .cursor-pointer {
    cursor: pointer;
  }
</style>
