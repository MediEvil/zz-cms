<template>
  <!-- 置顶时间设置弹窗 -->
  <el-dialog
    :close-on-click-modal="false"
    :title="$t('CMS.Content.SetTop')"
    :visible.sync="topDialogVisible"
    append-to-body
    width="400px"
  >
    <el-form ref="top_form" :model="topForm" label-width="100px">
      <el-form-item :label="$t('CMS.Content.TopEndTime')" prop="topEndTime">
        <el-date-picker
          v-model="topForm.topEndTime"
          :picker-options="topEndTimePickerOptions"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
        >
        </el-date-picker>
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handleTopDialogOk">
        {{ $t('Common.Confirm') }}
      </el-button>
      <el-button @click="topDialogVisible = false">{{ $t('Common.Cancel') }} </el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { setTopContent } from '@/api/contentcore/content'

  export default {
    name: 'contentTopDialog',
    data() {
      return {
        topDialogVisible: false,
        topForm: {
          topEndTime: undefined,
        },
        topEndTimePickerOptions: {
          disabledDate(time) {
            return time.getTime() < Date.now() - 8.64e7 //如果没有后面的-8.64e7就是不可以选择今天的
          },
        },
      }
    },
    methods: {
      open(row) {
        this.topDialogVisible = true
      },
      handleTopDialogOk() {
        const contentIds = this.selectedRows.map(item => item.contentId)
        if (contentIds.length == 0) {
          this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'))
          return
        }
        this.$refs['top_form'].validate(valid => {
          if (valid) {
            setTopContent({
              contentIds: contentIds,
              topEndTime: this.topForm.topEndTime,
            }).then(response => {
              this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
              this.topDialogVisible = false
              this.topForm.topEndTime = undefined
              this.loadContentList()
            })
          }
        })
      },
    },
  }
</script>

<style scoped></style>
