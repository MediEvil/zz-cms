<template>
  <el-dialog :visible.sync="visible" append-to-body title="文件上传" width="800px" @close="handleClose">
    <div class="resource_upload_video">
      <div class="wrap">
        <el-upload
          class="upload-demo"
          :http-request="uploadFile"
          :action="upload.url"
          :on-remove="fileListRemove"
          :accept="upload.accept"
          :on-change="fileListChange"
          :headers="upload.headers"
          multiple
          drag
          :file-list="fileList"
          list-type="text"
          :auto-upload="false"
          ref="upload"
          :limit="upload.limit"
        >
          <div v-if="fileList.length == 0" class="el-upload__text">将文件拖到此处</div>
        </el-upload>
      </div>
      <ul class="tip">
        <li class="mb12">支持格式: {{ file_type }}</li>
        <li class="mb12">{{ file_size }}</li>
        <li>一次可上传10个文件</li>
      </ul>
    </div>

    <div class="addFile">
      <el-button type="success" icon="el-icon-upload" size="mini" @click="handleReport">添加文件</el-button>
      <el-button style="float: right" size="mini" @click="handleClose">取消</el-button>
      <el-button style="float: right" type="primary" size="mini" @click="submitUpload" :loading="loading"
        >确认</el-button
      >
    </div>
  </el-dialog>
</template>
<script>
  import { getToken } from '@/utils/auth'
  import { addFile, editFile } from '@/api/contentcore/resourceClass'

  export default {
    name: 'resourceUpload',
    props: {
      open: {
        type: Boolean,
        default: false,
      },
      uploadType: {
        type: String,
      },
      limit: {
        type: Boolean,
        default: false,
      },
    },
    data() {
      return {
        visible: false,
        file_type: '',
        file_size: '',
        // 非多个禁用
        multiple: true,
        // 当前栏目ID
        resourceClassificationId: undefined,
        openAddDialog: false,
        // 上传参数
        upload: {
          // 是否禁用上传
          isUploading: false,
          accept: '.mp4', // 文件类型限制
          // 设置上传的请求头部
          headers: {
            Authorization: 'Bearer ' + getToken(),
            CurrentSite: this.$cache.local.get('CurrentSite'),
          },
          // 上传的地址
          url: process.env.VUE_APP_BASE_API + '/cms/resource',
          // 上传的文件列表
          resourceList: [],
          limit: 10,
        },
        fileList: [],
        filedata: null,
        uploadFilesList: [],
        loading: false,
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
          if (newVal == 'video') {
            this.file_size = '请限制单个文件大小在200MB以内'
            this.file_type = 'flv,mp4'
            this.upload.accept = '.mp4,.flv'
          } else {
            this.file_size = '请限制单个文件大小在200MB以内'
            this.file_type = '.mp3'
            this.upload.accept = '.mp3'
          }
        },
        immediate: true,
      },

      limit: {
        handler(newVal) {
          this.upload.limit = newVal == true ? 10 : 1
        },
        immediate: true,
      },
      open() {
        this.visible = this.open
      },
    },
    methods: {
      // 从父组件传递覆盖，防止在监听的时候，覆盖或有缓存
      resetResourceClassificationId(resourceClassificationId) {
        this.resourceClassificationId = resourceClassificationId
      },
      handleReport() {
        this.$refs['upload'].$refs['upload-inner'].handleClick()
      },
      uploadFile(file) {
        this.filedata.append('file', file.file)
      },
      // 上传图片至服务器
      submitUpload() {
        if (this.fileList.length == 0) {
          this.$message.error({
            message: '请添加需要上传的文件',
          })
          return
        }
        this.loading = true
        this.filedata = new FormData() //  用FormData存放上传文件
        this.$refs.upload.submit()
        this.filedata.append('resourceClassificationId', this.resourceClassificationId)
        addFile(this.filedata)
          .then(res => {
            this.msgSuccess(res.code)
          })
          .catch(error => {
            this.loading = false
          })
      },
      msgSuccess(code) {
        if (code == 200) {
          this.loading = false
          this.fileList = []
          this.filedata = null
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
          this.$emit('ok')
        } else {
          this.loading = false
          this.$message.error({
            message: '上传失败',
          })
        }
      },
      fileListRemove(file, fileList) {
        this.fileList = fileList
      },
      // 文件上传
      fileListChange(file, fileList) {
        if (file.size / 1024 / 1024 > 200) {
          this.$message.error({
            message: '上传文件大小不能超过200M',
          })
          this.fileList.splice(-1, 1)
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
  .resource_upload_video {
    margin-top: -30px;
    width: 100%;
    height: 516px;
    display: flex;

    .wrap {
      width: 460px;
      background: #eee;
      position: relative;

      .el-upload-dragger {
        position: absolute;
        background-color: transparent;
        left: 0;
        top: 0;
        width: 100%;
        height: 100%;
        border: 0;
      }
    }

    .upload-demo {
      width: 100%;
      text-align: center;
    }

    .el-upload__text {
      margin-top: 50%;
    }

    .tip {
      li {
        list-style-type: disc !important;
        color: #000;
      }
    }

    .el-upload-list {
      margin-top: -20px;
    }

    .el-upload-list__item {
      width: 100%;
      padding: 4px;
      padding-bottom: 3px;
    }

    .el-upload-list__item-name {
      padding: 6px 10px;
      margin-right: 0;
      background: #fff;
      color: #6a6a6a;
      text-align: left;
      border-radius: 6px;
    }
  }
</style>
