<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="内容标题" prop="contentName">
        <el-input
          v-model="queryParams.contentName"
          placeholder="内容标题"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tastList">
      <el-table-column label="内容审批ID" align="center" prop="contentApproveId" />

      <el-table-column label="内容标题" align="center" prop="contentName" />

      <el-table-column label="当前审批阶段" align="center" prop="approveStep">
        <template slot-scope="scope">
          <span v-if="scope.row.approveStep == 0">待审批</span>
          <span v-if="scope.row.approveStep == 1">待二审</span>
          <span v-if="scope.row.approveStep == 2">待三审</span>
          <span v-if="scope.row.approveStep == 3">待四审</span>
          <span v-if="scope.row.approveStep == 4">待五审</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="agree(scope.row)"
            v-hasPermi="['approve:waitFromApprove:doApprove']"
            >审批通过
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="refuse(scope.row)"
            v-hasPermi="['approve:waitFromApprove:doApprove']"
            >审批驳回
          </el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handlePreview(scope.row)"
            v-hasPermi="['approve:waitFromApprove:doApprove']"
            >预览
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 审批对话框 -->
    <el-dialog title="审核拒绝" :visible.sync="open" v-if="open" width="35%" style="margin-top: 20vh">
      <el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px" class="demo-dynamic">
        <el-form-item label="原因:" prop="reason">
          <el-input type="textarea" v-model.trim="form.reason" rows="6" maxlength="100"></el-input>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm('ruleForm')">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { list, doApprove } from '@/api/process/task'

  export default {
    name: 'Task',
    data() {
      return {
        id: '',
        definitionKey: '',
        businessKey: '',
        // 遮罩层
        loading: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 请假表格数据
        tastList: [],
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          contentName: null,
        },
        // 表单参数
        form: {
          reason: '',
        },
        // 表单校验
        rules: {
          reason: [
            { required: true, message: '请填写拒绝原因', trigger: 'blur' },
            { min: 3, max: 100, message: '长度在 3 到 100 个字符', trigger: 'blur' },
          ],
        },
        refuseReason: {
          contentApproveId: 4,
          ope: 2,
          approveLevel: 1,
          remark: null,
        },
      }
    },
    created() {
      this.getList()
    },
    methods: {
      /** 查询列表 */
      getList() {
        this.loading = true
        list(this.queryParams).then(response => {
          this.tastList = response.data.rows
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
        this.handleQuery()
      },
      // 取消按钮
      cancel() {
        this.open = false
        this.reset()
      },
      // 表单重置
      reset() {
        ;(this.definitionKey = ''),
          (this.businessKey = ''),
          (this.form = {
            formData: [],
          })
        this.resetForm('form')
      },
      /** 审批通过 */
      agree(row) {
        let params = {
          contentApproveId: row.contentApproveId,
          ope: 1,
          approveLevel: row.approveStep + 1,
          remark: null,
        }
        this.$modal
          .confirm('是否审核通过?')
          .then(function () {
            return doApprove(params)
          })
          .then(() => {
            this.getList()
            this.$modal.msgSuccess('审核通过')
          })
          .catch(() => {})
      },
      /** 审批驳回 */
      refuse(row) {
        this.open = true
        this.refuseReason = {
          contentApproveId: row.contentApproveId,
          ope: 2,
          approveLevel: row.approveStep + 1,
          remark: null,
        }
      },
      /** 提交驳回 */
      submitForm(formName) {
        this.$refs[formName].validate(valid => {
          if (valid) {
            this.refuseReason.remark = this.form.reason
            doApprove(this.refuseReason).then(response => {
              this.$modal.msgSuccess(response.msg)
              this.open = false
              this.form.reason = ''
              this.getList()
            })
          }
        })
      },
      handlePreview(row) {
        let contentId = undefined
        if (row) {
          contentId = row.contentId
        } else {
          this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'))
          return
        }
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: contentId },
        })
        window.open(routeData.href, '_blank')
      },
    },
  }
</script>
