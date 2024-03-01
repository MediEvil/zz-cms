<template>
  <el-dialog :visible.sync="visible" append-to-body title="修改" width="600px" @close="handleClose">
    <div class="resource_edit">
      <div class="edit-type">{{ editType }}</div>
      <el-upload
        class="upload"
        :http-request="uploadFile"
        :action="upload.url"
        :accept="upload.accept"
        :on-change="fileListChange"
        :headers="upload.headers"
        :file-list="fileList"
        :auto-upload="false"
        ref="upload"
        :limit="upload.limit"
      >
      </el-upload>
      <el-button size="small" type="success" @click="handleReport">浏览</el-button>
    </div>

    <div class="tip" v-if="uploadType !== 'image'">1.只能更新单个文件</div>
    <div class="tip">{{ tip }}</div>

    <div slot="footer">
      <el-button type="primary" size="mini" @click="handleSave">保存</el-button>
      <el-button size="mini" @click="handleClose">取消</el-button>
    </div>
  </el-dialog>
</template>
<script>
  import { getToken } from '@/utils/auth'
  import { editListFile } from '@/api/contentcore/resourceClass'

  export default {
    name: 'resourceEditDialog',
    props: {
      open: {
        type: Boolean,
        default: false,
      },
      uploadType: {
        type: String,
      },
      editId: {
        type: String,
      },
      resourceClassId: {
        type: String,
      },
    },
    data() {
      return {
        visible: false,
        editType: '视频类型',
        // 当前栏目ID
        resourceClassificationId: undefined,
        id: undefined,
        // 上传参数
        upload: {
          // 是否禁用上传
          isUploading: false,
          accept: '.gif,.jpg,.png,.jpeg', // 文件类型限制
          // 设置上传的请求头部
          headers: {
            Authorization: 'Bearer ' + getToken(),
            CurrentSite: this.$cache.local.get('CurrentSite'),
          },
          // 上传的地址
          url: process.env.VUE_APP_BASE_API + '/cms/resource',
          limit: 2,
        },
        fileList: [],
        fileData: null,
        results: [],
        tip: undefined,
      }
    },
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (!newVal.isRoot) {
            this.resourceClassificationId = newVal.id
          }
        },
        immediate: true,
      },
      uploadType: {
        handler(newVal) {
          if (newVal == 'image') {
            this.upload.accept = '.gif,.jpg,.png,.jpeg'
            this.editType = '图片文件'
            this.tip = ''
          }
          if (newVal == 'file') {
            this.upload.accept = '.docx,.doc,.xlsx,.xls,.ppbx,.ppt,.pdf,.txt,.zip,.rar,.apk,.htm,.html,.xml'
            this.editType = '附件文件'
            this.tip = '2..文件的大小请限制在100MB以内'
          }
          if (newVal == 'video') {
            this.upload.accept = '.mp4,.flv'
            this.editType = '视频文件'
            this.tip = '2.文件的大小请限制在200MB以内'
          }
          if (newVal == 'audio') {
            this.upload.accept = '.mp3'
            this.editType = '音频文件'
            this.tip = '2.文件的大小请限制在200MB以内'
          }
        },
        immediate: true,
      },
      editId: {
        handler(newVal) {
          this.id = newVal
        },
        immediate: true,
      },
      open() {
        this.visible = this.open
      },
    },
    methods: {
      handleReport() {
        this.$refs['upload'].$refs['upload-inner'].handleClick()
      },
      uploadFile(file) {
        this.fileData.append('file', file.file)
      },
      // 上传图片至服务器
      handleSave() {
        this.fileData = new FormData() //  用FormData存放上传文件
        this.$refs.upload.submit()
        this.fileData.append('resourceClassificationId', this.id)
        editListFile(this.fileData).then(res => {
          this.msgSuccess(res)
        })
      },
      msgSuccess(res) {
        if (res.code == 200) {
          this.fileList = []
          this.fileData = null
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
          this.$emit('ok', this.results)
        }
      },
      fileListRemove(file, fileList) {
        this.fileList = fileList
      },
      // 文件上传
      fileListChange(file, fileList) {
        if (this.uploadType == 'file') {
          if (file.size / 1024 / 1024 > 100) {
            this.$message.error({
              message: '上传文件大小不能超过100M',
            })
          }
          this.fileList.splice(-1, 1)
        }
        if (this.uploadType == 'image') {
          if (file.size / 1024 / 1024 > 10) {
            this.$message.error({
              message: '上传文件大小不能超过10M',
            })
          }
          this.fileList.splice(-1, 1)
        }
        if (this.uploadType == 'video' || this.uploadType == 'audio') {
          if (file.size / 1024 / 1024 > 200) {
            this.$message.error({
              message: '上传文件大小不能超过200M',
            })
          }
          this.fileList.splice(-1, 1)
        }

        if (fileList.length == 2) {
          this.fileList = [fileList[1]]
        } else {
          this.fileList = fileList
        }
      },
      handleClose() {
        this.fileList = []
        this.fileData = null
        this.visible = false
        this.$emit('update:open', false)
      },
    },
  }
</script>
<style lang="scss">
  .resource_edit {
    height: 50px;
    color: #000;
    display: flex;
    align-items: center;
    padding: 0 30px;
    margin-top: -30px;

    .edit-type {
      width: 140px;
    }

    .upload {
      margin: 0 20px;
      width: 100%;
      height: 40px;
      border: 1px solid #bbb;
      border-radius: 4px;

      .el-upload-list__item-name {
        margin-top: -17px;
      }
    }
  }

  .tip {
    margin-top: 20px;
    color: #000;
    padding: 0 30px;
  }
</style>
