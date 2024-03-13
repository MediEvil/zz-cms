<template>
  <!-- 置顶时间设置弹窗 -->
  <el-dialog
    :close-on-click-modal="false"
    title="信息置顶设置"
    :visible.sync="topDialogVisible"
    @close="close"
    append-to-body
    width="450px"
  >
    <el-form ref="top_form" :model="topForm" label-width="100px" style="height: 150px">
      <el-form-item label="文章置顶">
        <el-switch v-model="timeShow" active-color="#13ce66"> </el-switch>
      </el-form-item>
      <el-form-item label="截止时间" v-if="timeShow">
        <el-date-picker
          v-model="topForm.topEndTime"
          type="datetime"
          :picker-options="pickerOptions"
          value-format="yyyy-MM-dd HH:mm:ss"
        >
        </el-date-picker>
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handleTopDialogOk">
        {{ $t('Common.Confirm') }}
      </el-button>
      <el-button @click="close">{{ $t('Common.Cancel') }} </el-button>
    </div>
  </el-dialog>
</template>
<script>
  import { setTopContent, cancelTopContent } from '@/api/contentcore/content'
  export default {
    name: 'contentTopDialog',
    data() {
      return {
        topDialogVisible: false,
        timeShow: false,
        topForm: {
          topEndTime: undefined,
        },
        selectedRows: undefined,
        pickerOptions: {
          disabledDate(time) {
            return time.getTime() < Date.now() - 8.64e7 //如果没有后面的-8.64e7就是不可以选择今天的
          },
        },
      }
    },
    methods: {
      open(row) {
        if (row.topFlag == '0') {
          this.timeShow = false
          this.topForm.topEndTime = undefined
        } else {
          this.timeShow = true
          this.topForm.topEndTime = row.topDate
        }
        this.selectedRows = row
        this.topDialogVisible = true
      },
      close() {
        this.timeShow = false
        this.topDialogVisible = false
        this.topForm.topEndTime = undefined
      },
      handleTopDialogOk() {
        if (this.timeShow) {
          setTopContent({
            contentIds: [this.selectedRows.contentId],
            topEndTime: this.topForm.topEndTime,
          }).then(response => {
            this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
            this.topDialogVisible = false
            this.topForm.topEndTime = undefined
            this.$emit('ok')
          })
        } else {
          cancelTopContent([this.selectedRows.contentId]).then(res => {
            this.topDialogVisible = false
            this.topForm.topEndTime = undefined
            this.$emit('ok')
          })
        }
      },
    },
  }
</script>
<style scoped></style>
