<template>
  <el-dialog :visible.sync="importDialogVisible" append-to-body title="信息导入" width="700px">
    <div class="importDialog">
      <!-- 用户导入对话框 -->
      <div style="padding: 0 80px">
        <!--        <div class="mb20">导入文件必须为UTF-8编码的信息文件(文件名后缀:.xml;.txt;”xls;”.xlsx)</div>-->
        <div class="mb20">导入文件必须为UTF-8编码的信息文件(文件名后缀:.xls;.xlsx)</div>
        <div style="display: flex">
          <div class="mb20">
            导入信息样本:
            <span style="color: blue; text-decoration: underline; cursor: pointer" @click="importTemplate"
              >1.导入excel格式样本文件示例</span
            >
          </div>
          <!-- <div class="down-flex">
                      <p>1.导入XML格式样本文件示例</p>
                      <p>2.导入TXT格式样本文件示例</p>
                      <p>3.导入excel格式样本文件示例</p>
                  </div> -->
        </div>
        <div class="mb20">导入文件大小限制在20MB以内</div>
        <!--        <div class="mb20">文件格式 (xml .txt xls .xlsx)</div>-->
        <div class="mb20">文件格式 (xls .xlsx)</div>

        <el-upload
          ref="upload"
          :action="upload.url + '?catalogId=' + catalogId"
          :auto-upload="false"
          :disabled="upload.isUploading"
          :headers="upload.headers"
          :limit="1"
          :on-progress="handleFileUploadProgress"
          :on-success="handleFileSuccess"
          accept=".xlsx, .xls"
          class="mb20"
          drag
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">{{ $t('System.User.ImportTip1') }}</div>
          <div slot="tip" class="el-upload__tip text-center"></div>
        </el-upload>

        <el-checkbox-group v-model="checkList" :disabled="true">
          <el-checkbox :label="1" class="mb20" style="width: 130px">替换敏感词</el-checkbox>
          <el-checkbox :label="2" class="mb20" style="width: 130px">立即发布</el-checkbox>
          <el-checkbox :label="3" class="mb20" style="width: 130px">标题查重</el-checkbox>
          <el-checkbox :label="4" class="mb20" style="width: 130px">匹配文件中录入人</el-checkbox>
          <el-checkbox :label="5" class="mb20" style="width: 130px">关键词自动相关</el-checkbox>
          <el-checkbox :label="6" class="mb20" style="width: 130px">过滤word</el-checkbox>
          <el-checkbox :label="7" class="mb20" style="width: 130px">过滤hmi</el-checkbox>
          <el-checkbox :label="8" class="mb20" style="width: 130px">替换附件下载路径</el-checkbox>
        </el-checkbox-group>

        <el-radio-group v-model="radio" :disabled="true" class="mb20">
          <el-radio :label="1" style="width: 130px">导入后不做操作</el-radio>
          <el-radio :label="2" style="width: 130px">导入后申请审核</el-radio>
          <el-radio :label="3" style="width: 130px">导入后不审核</el-radio>
        </el-radio-group>

        <el-checkbox v-model="checkList2" :disabled="true" class="mb20" style="width: 130px">导入排序 </el-checkbox>
      </div>

      <div slot="footer" class="dialog-footer" style="text-align: right">
        <el-button type="primary" @click="submitFileForm">{{ $t('Common.Submit') }} </el-button>
        <el-button @click="close">关闭</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script>
  import { getToken } from '@/utils/auth'

  export default {
    name: 'importDialog',
    props: {
      catalogId: {
        type: [String, Number],
        required: true,
      },
    },
    data() {
      return {
        importDialogVisible: false,
        upload: {
          // 是否显示弹出层（用户导入）
          open: false,
          // 是否禁用上传
          isUploading: false,
          // 是否更新已经存在的用户数据
          updateSupport: 0,
          // 设置上传的请求头部
          headers: { Authorization: 'Bearer ' + getToken() },
          // 上传的地址
          url: process.env.VUE_APP_BASE_API + '/cms/content/importData',
        },
        radio: undefined,
        checkList: [],
        checkList2: true,
      }
    },
    watch: {},
    methods: {
      open() {
        this.importDialogVisible = true
      },
      // 提交上传文件
      submitFileForm() {
        this.$refs.upload.submit()
      },
      // 文件上传中处理
      handleFileUploadProgress(event, file, fileList) {
        this.upload.isUploading = true
      },
      // 文件上传成功处理
      handleFileSuccess(response, file, fileList) {
        this.upload.open = false
        this.upload.isUploading = false
        this.$refs.upload.clearFiles()
        this.close()
      },
      importTemplate() {
        this.download('cms/content/importTemplate', {}, `calalog_template_${new Date().getTime()}.xlsx`)
      },
      close() {
        this.importDialogVisible = false
        this.$emit('close')
      },
    },
  }
</script>
