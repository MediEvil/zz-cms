<template>
  <el-dialog :visible.sync="visible" append-to-body title="文件上传" width="600px" @close="handleClose">
    <div class="resource_upload_file">
      <div style="color: #000" class="mb12">
        <div>{{ file_type }}</div>
        <div>{{ file_size }}</div>
      </div>

      <el-scrollbar class="mb12">
        <!-- 新增和修改的dialog -->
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
          :list-type="listType"
          :auto-upload="false"
          ref="upload"
          :limit="upload.limit"
        >
          <div v-if="fileList.length == 0" class="el-upload__text">将文件拖到此处</div>
        </el-upload>
      </el-scrollbar>
      <div class="addFile">
        <el-button type="info" icon="el-icon-circle-plus" plain size="mini" @click="handleReport">添加文件</el-button>
        <el-button type="info" icon="el-icon-upload2" plain size="mini" @click="submitUpload" :loading="loading"
          >开始上传</el-button
        >
      </div>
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
      resourceClassId: {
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
          accept: '.gif,.jpg,.png,.jpeg', // 文件类型限制
          // 设置上传的请求头部
          headers: {
            Authorization: 'Bearer ' + getToken(),
            CurrentSite: this.$cache.local.get('CurrentSite'),
          },
          // 上传的地址
          url: process.env.VUE_APP_BASE_API + '/cms/resource',
          // 上传的文件列表
          resourceList: [],
          limit: 99,
        },
        listType: 'picture',
        fileList: [],
        fileData: null,
        uploadFilesList: [],
        results: [],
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
          if (newVal == 'image') {
            this.file_size = '请限制单个文件大小在10MB以内'
            this.file_type = '图片文件(gif,jpg,png,jpeg)'
            this.upload.accept = '.gif,.jpg,.png,.jpeg'
            this.listType = 'picture'
          } else {
            this.file_size = '附件文件(docx,doc,xlsx,xls,ppbx,ppt,pdf,txt,zip,rar,apk,htm,html,xml)'
            this.file_type = '请限制单个文件大小在100MB以内'
            this.upload.accept = '.docx,.doc,.xlsx,.xls,.ppbx,.ppt,.pdf,.txt,.zip,.rar,.apk,.htm,.html,.xml'
            this.listType = 'text'
          }
        },
        immediate: true,
      },
      limit: {
        handler(newVal) {
          this.upload.limit = newVal == true ? 99 : 1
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
      //  ！！内容编辑器单独使用此组件 避免和栏目管理冲突 由父组件单独控制状态
      resetResourceClassificationId(resourceClassificationId) {
        this.resourceClassificationId = resourceClassificationId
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
        this.fileData = new FormData() //  用FormData存放上传文件
        this.$refs.upload.submit()
        this.fileData.append('resourceClassificationId', this.resourceClassificationId)
        addFile(this.fileData).then(res => {
          this.msgSuccess(res)
        })
      },
      msgSuccess(res) {
        this.results = []
        if (res.code == 200) {
          res.data.map(item => {
            this.results.push({
              path: item.internalUrl,
              name: item.name,
              src: item.src,
              downloadSrc: item.downloadSrc,
              width: item.width,
              height: item.height,
              fileSize: item.fileSize,
              fileSizeName: item.fileSizeName,
              resourceType: item.resourceType,
              resourceId: item.resourceId,
            })
          })
          this.loading = false
          this.fileList = []
          this.fileData = null
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
          this.$emit('ok', this.results)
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
        this.fileList = fileList
        if (this.uploadType == 'file') {
          if (file.size / 1024 / 1024 > 100) {
            this.$message.error({
              message: '上传文件大小不能超过100M',
            })
            this.fileList.splice(-1, 1)
          }
        }
        if (this.uploadType == 'image') {
          if (file.size / 1024 / 1024 > 10) {
            this.$message.error({
              message: '上传文件大小不能超过10M',
            })
            this.fileList.splice(-1, 1)
          }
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
  .resource_upload_file {
    margin-top: -30px;

    .el-scrollbar__wrap {
      height: 500px;
      width: 100%;
      background: #eee;
    }

    .upload-demo {
      width: 100%;
      text-align: center;
    }

    .el-upload-list {
      margin-top: -20px;
    }

    .el-upload__text {
      margin-top: 50%;
    }

    .el-upload-dragger {
      background-color: transparent;
      position: absolute !important;
      left: 10%;
      width: 80%;
      height: 100%;
      z-index: 9999;
      border: 0;
    }

    .el-upload-list__item {
      width: 100%;
      padding: 4px;
    }

    .el-upload-list__item-thumbnail {
      margin-top: 3px;
      margin-left: 0;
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
