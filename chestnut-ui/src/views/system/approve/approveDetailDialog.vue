<template>
  <el-dialog
    :close-on-click-modal="false"
    :title="title"
    :visible.sync="visible"
    width="500px"
    @closed="$refs.form.resetFields()"
  >
    <el-form ref="form" :model="form" :rules="rules" class="el-form-dialog" label-width="100px">
      <el-form-item v-show="false" prop="id" />
      <el-form-item label="流程名称" prop="approveName">
        <el-input v-model="form.approveName" />
      </el-form-item>
      <el-form-item label="启用状态" prop="status">
        <enable-or-disable-switch v-if="form.id" v-model="form.status" v-bind="$attrs" />
        <span v-else class="status-info">新建流程时默认是禁用，禁用的流程不能申请</span>
      </el-form-item>
      <el-form-item label="流程说明" prop="remark">
        <el-input v-model="form.remark" placeholder="请输入内容" type="textarea"> </el-input>
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="submitForm">保存</el-button>
      <el-button @click="visible = false">取消</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { getApprove, addApprove, editApprove } from '@/api/approve/approve'
  import EnableOrDisableSwitch from '@/components/EnableOrDisableSwitch'

  export default {
    name: 'approveDetailDialog',
    components: {
      EnableOrDisableSwitch,
    },
    computed: {
      title() {
        return this.form.id ? '流程编辑' : '流程新增'
      },
    },
    data() {
      return {
        visible: false,
        rules: {
          approveName: [
            {
              required: true,
              message: '流程名称不能为空！',
              trigger: 'blur',
            },
          ],
        },
        form: {},
      }
    },
    methods: {
      show(row) {
        if (row) {
          getApprove(row.id).then(res => {
            this.form = res.data
            this.visible = true
          })
        } else {
          this.visible = true
        }
      },

      // 保存流程
      submitForm() {
        this.$refs.form.validate(async valid => {
          if (!valid) {
            return
          }
          if (this.form.id) {
            await editApprove(this.form)
            this.$modal.msgSuccess('编辑流程成功！')
          } else {
            await addApprove(this.form)
            this.$modal.msgSuccess('新增流程成功！')
          }
          this.visible = false
          this.$emit('ok')
        })
      },
    },
  }
</script>

<style scoped>
  .status-info {
    font-size: 14px;
    color: #2289ed;
  }
</style>
