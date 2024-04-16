<template>
  <div>
    <el-form-item label="取首张图片为信息图片" label-width="200px">
      <el-switch v-model="firstImage" active-value="Y" inactive-value="N" @change="switchChange"></el-switch>
    </el-form-item>
    <el-form-item label="录入人" prop="editor">
      <el-input v-model="form.editor" placeholder="请选择录入人" style="width: 80%">
        <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('editor')"> </el-button>
      </el-input>
    </el-form-item>
    <el-form-item label="来源" prop="source">
      <el-input v-model="form.source" placeholder="输入或选择来源" style="width: 80%">
        <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('source')"> </el-button>
      </el-input>
    </el-form-item>
    <el-form-item label="作者" prop="author">
      <el-input v-model="form.author" placeholder="输入或选择作者" style="width: 80%">
        <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('author')"> </el-button>
      </el-input>
    </el-form-item>
    <el-divider content-position="left"></el-divider>
    <el-form-item label="图片" prop="logo">
      <el-input v-model="form.logo" placeholder="图片" readonly style="width: 80%">
        <el-button slot="append" icon="el-icon-document-checked" @click="handleEdit('image')"> </el-button>
      </el-input>
      <img src="@/assets/images/preview.png" class="behind-img" @click="handlePreviewByAuthor(form.logo)" />
      <i class="el-icon-upload behind-img fontsize" @click="handleAdd('image')"></i>
    </el-form-item>
    <el-form-item label="附件" prop="file">
      <el-input v-model="form.file" placeholder="附件" readonly style="width: 80%">
        <el-button slot="append" icon="el-icon-document-checked" @click="handleEdit('file')"> </el-button>
      </el-input>
      <img src="@/assets/images/download.png" class="behind-img" @click="handleDownload" />
      <i class="el-icon-upload behind-img fontsize" @click="handleAdd('file')"></i>
    </el-form-item>
    <el-form-item label="视频" prop="audio">
      <el-input v-model="form.audio" placeholder="视频" readonly style="width: 80%">
        <el-button slot="append" icon="el-icon-document-checked" @click="handleEdit('video')"> </el-button>
      </el-input>
      <img src="@/assets/images/preview.png" class="behind-img" @click="handlePreviewByAuthor(form.audio)" />
    </el-form-item>

    <!-- 下载dialog -->
    <el-dialog
      title="附件列表"
      :visible.sync="openDownlaodDialog"
      width="500px"
      append-to-body
      @close="openDownlaodDialog = false"
    >
      <div v-for="item in downloadFileGroup" :key="item.id">
        <div class="download-list">
          <div>{{ item.name }}</div>
          <el-button type="primary" size="small" @click="downloadFile(item)">下载</el-button>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="openDownlaodDialog = false">{{ $t('Common.Cancel') }}</el-button>
      </div>
    </el-dialog>

    <!-- 选择录入人员-->
    <editor-dialog :open.sync="editorDialogVisible" @ok="handleEditorOk" @close="handleEditorClose"></editor-dialog>
    <!-- 来源的dialog -->
    <source-dialog :open.sync="sourceDialogVisible" @ok="handleSourceOk" @close="handleSourceClose"></source-dialog>
    <!-- 作者的dialog -->
    <author-dialog :open.sync="authorDialogVisible" @ok="handleAuthorOk" @close="handleAuthorClose"></author-dialog>
    <!-- 选取素材 -->
    <resources-dialog
      :open.sync="openResourceDialog"
      @ok="handleResourceOk"
      :uploadType="uploadType"
      :singleChoose="singleChoose"
      :sizeType="sizeType"
      ref="uploadImages"
    ></resources-dialog>
    <!-- 新增图片和文件类型 dialog  -->
    <resource-upload-file
      @ok="uploadOk"
      :open.sync="openFileDialog"
      :uploadType="uploadType"
      :limit="true"
      ref="uploadFile"
    ></resource-upload-file>
  </div>
</template>

<script>
  import editorDialog from '@/views/cms/contentcore/editorDialog'
  import sourceDialog from '@/views/cms/contentcore/sourceDialog'
  import authorDialog from '@/views/cms/contentcore/authorDialog'
  import resourcesDialog from '@/views/cms/contentcore/contentEditorResourcesDialog'
  import resourceUploadFile from '@/views/cms/contentcore/resourceUploadFile'

  import { getResourceClassId, downLoad } from '@/api/contentcore/resourceClass'

  import { saveAs } from 'file-saver'
  import { blobValidate } from '@/utils/chestnut'

  export default {
    name: 'contentEditorAttachmentTab',
    components: {
      editorDialog,
      sourceDialog,
      authorDialog,
      resourcesDialog,
      resourceUploadFile,
    },
    props: {
      form: {
        type: Object,
        default: () => {},
      },
    },
    data() {
      return {
        firstImage: 'Y',
        uploadType: 'image',
        openResourceDialog: false,
        editorDialogVisible: false,
        sourceDialogVisible: false,
        authorDialogVisible: false,
        openFileDialog: false,
        singleChoose: false, // 只有选择附件 可以多选择
        downloadFileGroup: [],
        openDownlaodDialog: false,
        sizeType: 0,
      }
    },
    watch: {
      form(newVal) {
        this.firstImage = newVal.firstImage
      },
    },
    methods: {
      // 预览方法
      handlePreviewByAuthor(previewPath) {
        window.open(previewPath, '_blank')
      },
      switchChange(val) {
        this.form.firstImage = val
      },
      handleEdit(type) {
        this.singleChoose = type == 'file' ? false : true
        this.sizeType = type == 'image' ? 2 : 0
        this.uploadType = type
        this.openResourceDialog = true
      },
      // 点击新增
      handleAdd(type) {
        this.uploadType = type
        getResourceClassId({
          resourceType: type,
        }).then(response => {
          this.openFileDialog = true
          this.$nextTick(() => {
            this.$refs.uploadFile.resetResourceClassificationId(response.data.id)
          })
        })
      },
      // 弹出层控制
      openDialog(type) {
        if (type == 'editor') {
          this.editorDialogVisible = true
        }
        if (type == 'source') {
          this.sourceDialogVisible = true
        }
        if (type == 'author') {
          this.authorDialogVisible = true
        }
      },
      // 录入人选择完毕
      handleEditorOk(selectedStaff) {
        this.form.editor = selectedStaff[0].nickName
        this.form.editorId = selectedStaff[0].userId
        this.editorDialogVisible = false
      },
      // 关闭录入人弹窗
      handleEditorClose() {
        this.editorDialogVisible = false
      },
      // 来源选择完毕
      handleSourceOk(selectedSource) {
        this.form.source = selectedSource[0].dictValue
        this.sourceDialogVisible = false
      },
      // 关闭来源弹窗
      handleSourceClose() {
        this.sourceDialogVisible = false
      },
      // 作者选择完毕
      handleAuthorOk(selectedAuthor) {
        this.form.author = selectedAuthor[0].dictValue
        this.authorDialogVisible = false
      },
      // 关闭作者弹窗
      handleAuthorClose() {
        this.authorDialogVisible = false
      },
      //上传成功
      handleResourceOk(results) {
        if (results[0].resourceType == 'image') {
          this.form.logo = results[0].src
        }
        if (results[0].resourceType == 'file') {
          this.downloadFileGroup = results
          let arr = []
          results.map(item => {
            arr.push(item.src)
          })
          this.form.file = arr.join('|')
        }
        if (results[0].resourceType == 'audio') {
          this.form.audio = results[0].src
        }
        this.openResourceDialog = false
      },
      // 新增成功
      uploadOk() {
        this.openFileDialog = false
      },
      handleDownload() {
        this.openDownlaodDialog = true
      },
      downloadFile(item) {
        let params = {
          resourceId: item.resourceId,
        }
        downLoad(params).then(async data => {
          //下载处理
          const isLogin = await blobValidate(data)
          if (isLogin) {
            saveAs(new Blob([data]), item.name)
          } else {
            const resText = await data.text()
            const rspObj = JSON.parse(resText)
            const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default']
            Message.error(errMsg)
          }
        })
      },
    },
  }
</script>
<style scoped>
  .behind-img {
    width: 24px;
    height: 24px;
    margin-left: 10px;
    margin-top: 6px;
  }

  .fontsize {
    font-size: 28px;
  }

  .download-list {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 32px;
    width: 100%;
    margin-bottom: 8px;
    border: 1px solid #ccc;
    padding: 10px 0;
    border-radius: 6px;
    text-indent: 1em;
  }
</style>
