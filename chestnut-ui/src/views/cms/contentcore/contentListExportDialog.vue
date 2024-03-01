<template>
  <!-- 导出对话框 -->
  <el-dialog :visible.sync="exportDialogVisible" append-to-body title="信息导出" width="700px">
    <el-form :model="exportForm" label-width="80px">
      <el-form-item label="文件格式">
        <el-radio-group v-model="exportForm.fileType">
          <el-radio :label="1" disabled>xml (支持xxgk)</el-radio>
          <el-radio :label="2" disabled>txt</el-radio>
          <el-radio :label="3">excel (支持xxgk)</el-radio>
          <el-radio :label="4" disabled>word (支持xxgk)</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="信息范围" v-if="showInformationRange">
        <el-input-number
          v-model="exportForm.pageSizeBegin"
          controls-position="right"
          :min="1"
          :max="9999"
          style="width: 110px"
        />
        至
        <el-input-number
          v-model="exportForm.pageSizeEnd"
          controls-position="right"
          :min="2"
          :max="10000"
          style="width: 110px"
        />
        条
      </el-form-item>
    </el-form>
    <p style="color: red; padding: 0 60px 0 12px; line-height: 30px">
      注意: 导出excel表格由于单元格有字符限制，故超过32003个字符先去除html标签，依然超出即截取内容
    </p>
    <div slot="footer" class="dialog-footer" style="text-align: right">
      <el-button type="primary" @click="submitExport">导出</el-button>
      <el-button @click="close">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { download } from '@/api/contentcore/content'
  import { saveAs } from 'file-saver'
  import { blobValidate } from '@/utils/chestnut'

  export default {
    name: 'contentListExportDialog',
    props: {
      selectedContents: {
        type: Array,
        default: [],
        required: false,
      },
      title: {
        type: String,
        default: '',
        required: false,
      },
      catalogId: {
        type: [String, Number],
        required: true,
      },
      queryParams: {
        type: Object,
        require: true,
      },
      showSearch: {
        type: Boolean,
      },
    },
    data() {
      return {
        exportDialogVisible: false,
        exportShow: false,
        exportForm: {
          fileType: 3,
          pageSizeBegin: 1,
          pageSizeEnd: 10,
        },
        exportNumbers: true,
      }
    },
    computed: {
      showInformationRange() {
        // 如果打开了高级搜索，并且有搜索条件，就不显示
        if (this.showSearch && this.checkedSearch()) {
          return true
        }
        // 如果没打开高级搜索，但是选择了具体内容，也不显示
        if (!this.showSearch && this.selectedContents.length == 0) {
          return true
        }
        return false
      },
    },
    methods: {
      //校验是否打开了高级搜索
      checkedSearch() {
        if (this.queryParams.beginTime == undefined) return false
        if (this.queryParams.endTime == undefined) return false
        if (this.queryParams.title == undefined) return false
        if (this.queryParams.approveStatus == undefined) return false
        if (this.queryParams.fieldOfSearch == undefined) return false
        return true
      },
      open() {
        this.exportDialogVisible = true
      },
      close() {
        this.exportDialogVisible = false
      },
      //提交导出
      submitExport() {
        let params = {
          contentIds: [],
          pageSizeBegin: this.exportForm.pageSizeBegin,
          pageSizeEnd: this.exportForm.pageSizeEnd,
          title: this.title,
          catalogId: this.catalogId,
        }
        if (this.selectedContents.length === 0) {
          params.contentIds = []
          // 带上高级搜索的参数
          params.searchRange = this.queryParams.searchRange
          params.status = this.queryParams.status
          params.approveStatus = this.queryParams.approveStatus
          params.beginTime = this.queryParams.beginTime
          params.endTime = this.queryParams.endTime
          this.downloadExport(params)
        } else {
          params.contentIds = this.selectedContents.map(row => row.contentId)
          params.pageSizeBegin = 0
          params.pageSizeEnd = 0
          params.title = ''
          this.downloadExport(params)
        }
      },
      //下载excel处理
      downloadExport(params) {
        download(params).then(async data => {
          const isLogin = await blobValidate(data)
          if (isLogin) {
            saveAs(new Blob([data]), `信息导出_${new Date().getTime()}.xlsx`)
          } else {
            const resText = await data.text()
            const rspObj = JSON.parse(resText)
            const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default']
            Message.error(errMsg)
          }
          this.exportDialogVisible = false
        })
      },
    },
  }
</script>
