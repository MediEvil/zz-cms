<template>
  <el-dialog :visible.sync="visible" append-to-body :title="title" width="50%" @close="handleClose">
    <div class="resource-container">
      <div class="left-list">
        <div class="mb12">
          <el-select v-model="queryParams.resourceClassificationId" placeholder="请选择" @change="handleSelectorChange">
            <el-option
              v-for="item in classOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
              :disabled="item.disabled"
            >
            </el-option>
          </el-select>
          <div style="float: right">
            <el-input
              v-model="queryParams.name"
              placeholder="请输入关键字"
              clearable
              style="width: 220px; margin-right: 12px"
            ></el-input>
            <el-button type="primary" size="medium" style="float: right" @click="loadResourceList">检索</el-button>
          </div>
        </div>
        <el-table
          v-loading="loading"
          ref="resourceTable"
          :data="resourceList"
          :row-key="row => row.resourceId"
          @selection-change="handleSelectionChange"
          @row-click="handleSinglePreview"
          size="mini"
        >
          <el-table-column type="selection" width="50" align="center" :reserve-selection="true" />

          <el-table-column label="名称" prop="name" align="left" />

          <el-table-column label="说明" width="100" align="center">
            <template slot-scope="scope">
              <div class="svg-style" @click="handleIndro(scope.row)">
                <i class="el-icon-view"></i>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="时间" width="180" prop="createTime" align="center" key="5" />

          <el-table-column label="下载" width="100" align="center" v-if="uploadType == 'file'">
            <template slot-scope="scope">
              <div class="svg-style" @click="handleDownload(scope.row)">
                <i class="el-icon-download"></i>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="预览" width="100" align="center" v-if="uploadType !== 'file'">
            <template slot-scope="scope">
              <div class="svg-style" @click="handlePreview(scope.row, scope.$index)">
                <i class="el-icon-search"></i>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <pagination
          v-show="total > 0"
          :total="total"
          :page.sync="queryParams.pageNum"
          :limit.sync="queryParams.pageSize"
          @pagination="loadResourceList"
          layout="total, prev, pager, next"
        />
      </div>

      <div class="right-preview" v-if="uploadType !== 'file'">
        <div class="images-preview">
          <el-image :src="imagePath" fit="contain" v-if="uploadType == 'image' && imagePath"></el-image>

          <video
            controls
            style="width: 200px; height: 210px"
            :src="videoPath"
            v-if="uploadType == 'video' && videoPath"
          ></video>

          <audio controls style="width: 220px" :src="audioPath" v-if="uploadType == 'audio' && audioPath"></audio>
        </div>

        <!-- 富文本打开图片上传 -->
        <div v-if="sizeType == 1">
          <el-select v-model="imageSetting" placeholder="请选择" style="width: 65%" class="mb12">
            <el-option
              v-for="item in imagesSettingOptions1"
              :key="item.value"
              :label="item.label"
              :value="item.value"
              :disabled="item.disabled"
            >
            </el-option>
          </el-select>
          <div class="mb12" v-if="imageSetting == 1">
            <div class="mb12">
              宽度：<el-input v-model="imagesWidth" type="number" :min="1" style="width: 70px"> </el-input> px
            </div>
          </div>
        </div>
        <!-- rightTab打开图片上传 -->
        <div v-if="sizeType == 2">
          <el-select v-model="imageSetting" placeholder="请选择" style="width: 65%" class="mb12">
            <el-option
              v-for="item in imagesSettingOptions2"
              :key="item.value"
              :label="item.label"
              :value="item.value"
              :disabled="item.disabled"
            >
            </el-option>
          </el-select>

          <div class="mb12" v-if="imageSetting == 1 || imageSetting == 3">
            <div class="mb12">
              宽度：<el-input
                v-model="imagesWidth"
                style="width: 70px"
                type="number"
                :min="1"
                @change="imagesWidthChange"
              >
              </el-input>
              px
            </div>
            <div class="mb12" v-if="imageSetting == 3">
              高度：<el-input
                v-model="imagesHeight"
                style="width: 70px"
                type="number"
                :min="1"
                @change="imagesHeightChange"
              >
              </el-input>
              px
            </div>
          </div>
        </div>
        <!-- 富文本打开视频上传 -->
        <div class="mb12" v-if="sizeType == 3">
          <div class="mb12">
            宽度：<el-input v-model="videoWidth" type="number" style="width: 70px" :min="1"> </el-input>px
          </div>
          <div class="mb12">
            高度：<el-input v-model="videoHeight" type="number" style="width: 70px" :min="1"> </el-input>px
          </div>
        </div>
      </div>
    </div>

    <div slot="footer">
      <div class="footer-button">
        <div>
          <el-button size="small" type="primary" @click="handleClickUpload">上传</el-button>
          <el-button size="small" type="danger" @click="handleBatchDelate">删除</el-button>
        </div>
        <div>
          <template v-if="uploadType == 'image'">
            <el-tooltip class="item" effect="dark" :content="tip" placement="top-start">
              <i class="el-icon-warning"></i>
            </el-tooltip>
            <span class="mr12">组图模式</span>
            <el-switch v-model="switchButton" class="mr12" :disabled="true"> </el-switch>
          </template>
          <template v-if="uploadType == 'file'">
            <span class="mr12">附件预览</span>
            <el-switch v-model="filePreviewButton" class="mr12"> </el-switch>
          </template>
          <el-button size="small" type="primary" @click="handleSubmit">确定</el-button>
          <el-button size="small" @click="handleClose">取消</el-button>
        </div>
      </div>
    </div>

    <!-- 说明dialog -->
    <el-dialog title="说明修改" :visible.sync="openIntroDialog" width="500px" append-to-body @close="closeRemarkDialog">
      <el-input type="textarea" :rows="8" v-model="remark"> </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitIntro">确定</el-button>
        <el-button @click="openIntroDialog = !openIntroDialog">取消</el-button>
      </div>
    </el-dialog>
    <!-- 图片和文件类型 dialog  -->
    <resource-upload-file
      @ok="uploadOk"
      :open.sync="openFileDialog"
      :uploadType="uploadType"
      :limit="true"
      ref="uploadFile"
    ></resource-upload-file>
    <!-- 音频和视频类型 dialog  -->
    <resource-upload-video
      @ok="uploadOk"
      :open.sync="openVideoDialog"
      :uploadType="uploadType"
      :limit="true"
      ref="uploadVideo"
    ></resource-upload-video>
    <!-- 视频音频的预览 -->
    <div class="preview-audio" v-if="previewShow">
      <div class="close-preview" @click="previewShow = false">
        <i class="el-icon-close"></i>
      </div>
      <div class="preview-mask"></div>
      <div class="prev-button">
        <el-button type="info" icon="el-icon-arrow-left" circle style="padding: 15px" @click="prevView()"></el-button>
      </div>
      <div class="next-button">
        <el-button type="info" icon="el-icon-arrow-right" circle style="padding: 15px" @click="nextView()"></el-button>
      </div>
      <div class="preview-container">
        <el-image :src="imagePath" fit="cover" v-if="uploadType == 'image'"></el-image>

        <video controls style="width: 400px; height: 400px" :src="videoPath" v-if="uploadType == 'video'"></video>

        <audio controls style="width: 400px; height: 400px" :src="audioPath" v-if="uploadType == 'audio'"></audio>
      </div>
    </div>
  </el-dialog>
</template>

<script>
  import resourceUploadFile from '@/views/cms/contentcore/resourceUploadFile'
  import resourceUploadVideo from '@/views/cms/contentcore/resourceUploadVideo'

  import { editListFile, getClassOptions, getResourceList, deleteFile, downLoad } from '@/api/contentcore/resourceClass'

  import { saveAs } from 'file-saver'
  import { blobValidate } from '@/utils/chestnut'

  export default {
    name: 'contentEditorResourcesDialog',
    components: {
      resourceUploadFile,
      resourceUploadVideo,
    },
    props: {
      open: {
        type: Boolean,
        default: false,
      },
      uploadType: {
        type: String,
      },
      singleChoose: {
        type: Boolean,
        default: false,
      },
      sizeType: {
        type: Number,
        default: 0,
      },
    },
    data() {
      return {
        visible: false,
        title: '',
        loading: false,
        // 选中数组
        selectedRows: [],
        classOptions: [],
        imagesSettingOptions1: [
          {
            value: 1,
            label: '按固定宽度插图',
          },
          {
            value: 2,
            label: '按原图尺寸插图',
          },
        ],
        imagesSettingOptions2: [
          {
            value: 1,
            label: '按固定宽度插图',
          },
          {
            value: 2,
            label: '按原图尺寸插图',
          },
          {
            value: 3,
            label: '按约束比例插图',
          },
        ],
        imageSetting: 1,
        imagesWidth: 200,
        imagesHeight: 200,
        videoWidth: undefined,
        videoHeight: undefined,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          fileName: undefined,
          resourceClassificationId: '',
        },
        resourceList: [],
        total: 0,
        switchButton: false,
        // tip: '当选中两张及其以上图片，开关将显示;选择多张图片支持翻页选择插入。',
        tip: '功能还在开发中...',
        remark: undefined,
        openFileDialog: false,
        openVideoDialog: false,
        previewShow: false,
        imagePath: undefined,
        videoPath: undefined,
        audioPath: undefined,
        openIntroDialog: false,
        editId: undefined,
        currentIndex: 0,
        previewGroup: [],
        filePreviewButton: false,
        scale: 1, // 图片的比例
      }
    },
    watch: {
      uploadType: {
        handler(newVal) {
          if (newVal == 'image') {
            this.title = '选择照片'
          }
          if (newVal == 'file') {
            this.title = '选择附件'
          }
          if (newVal == 'video') {
            this.title = '选择视频'
          }
          if (newVal == 'audio') {
            this.title = '选择音频'
          }
        },
        immediate: true,
      },
      open() {
        this.visible = this.open
        this.getOptions()
      },
      imageSetting(val) {
        if (val == 1) {
          this.imagesWidth = 200
        }
      },
    },
    methods: {
      getOptions() {
        getClassOptions({
          resourceType: this.uploadType,
        }).then(response => {
          this.classOptions = []
          response.data.map(item => {
            this.classOptions.push({
              value: item.id,
              label: item.className,
            })
          })
          this.queryParams.resourceClassificationId = this.classOptions[0].value
          this.loadResourceList()
        })
      },
      loadResourceList() {
        this.loading = true
        getResourceList(this.queryParams).then(response => {
          this.loading = false
          this.total = parseInt(response.data.total)
          this.resourceList = response.data.rows
          this.previewGroup = []
          response.data.rows.map(item => {
            this.previewGroup.push(item.src)
          })
          this.$nextTick(() => {
            let ids = this.selectedRows.map(item => item.resourceId)
            if (this.resourceList && this.resourceList.length) {
              this.resourceList.forEach(item => {
                if (ids.length > 0) {
                  if (ids.indexOf(item.resourceId) !== -1 && item) {
                    this.$refs.resourceTable.toggleRowSelection(item, true)
                  }
                } else {
                  this.$refs.resourceTable.toggleRowSelection(item, false)
                  this.$refs.resourceTable.clearSelection()
                }
              })
            }
          })
        })
      },
      handleSelectorChange() {
        this.loadResourceList()
      },
      // 选中table
      handleSelectionChange(selection) {
        if (this.singleChoose) {
          this.selectedRows = []
          if (selection.length > 1) {
            this.$refs.resourceTable.clearSelection()
            this.$refs.resourceTable.toggleRowSelection(selection[selection.length - 1])
          }
          this.selectedRows = [selection[selection.length - 1]]
        } else {
          this.selectedRows = selection
        }
      },
      handleClickUpload() {
        if (this.uploadType == 'image') {
          this.openFileDialog = true
          this.$nextTick(() => {
            this.$refs.uploadFile.resetResourceClassificationId(this.queryParams.resourceClassificationId)
          })
        }
        if (this.uploadType == 'file') {
          this.openFileDialog = true
          this.$nextTick(() => {
            this.$refs.uploadFile.resetResourceClassificationId(this.queryParams.resourceClassificationId)
          })
        }
        if (this.uploadType == 'video') {
          this.openVideoDialog = true
          this.$nextTick(() => {
            this.$refs.uploadVideo.resetResourceClassificationId(this.queryParams.resourceClassificationId)
          })
        }
        if (this.uploadType == 'audio') {
          this.openVideoDialog = true
          this.$nextTick(() => {
            this.$refs.uploadVideo.resetResourceClassificationId(this.queryParams.resourceClassificationId)
          })
        }
      },
      // 上传成功
      uploadOk() {
        this.openFileDialog = false
        this.openVideoDialog = false
        this.loadResourceList()
      },
      // 批量删除
      handleBatchDelate() {
        if (this.selectedRows.length == 0) {
          this.$message.error({
            message: '请选择需要删除的文件',
          })
          return
        }
        let params = []
        this.selectedRows.forEach(item => {
          params.push(item.resourceId)
        })
        let format = new FormData()
        format.append('resourceIds', params)
        this.$modal
          .confirm(this.$t('Common.ConfirmDelete'))
          .then(function () {
            return deleteFile(format)
          })
          .then(() => {
            this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'))
            this.selectedRows = []
            this.loadResourceList()
          })
      },
      // 点击说明
      handleIndro(row) {
        this.openIntroDialog = true
        this.remark = row.remark !== 'undefined' ? row.remark : ''
        this.editId = row.resourceId
      },
      handleSinglePreview(row) {
        if (this.uploadType == 'image') {
          this.imagePath = row.src
          if (this.sizeType == 2 && this.imageSetting == 3) {
            this.scale = row.width / row.height
            this.imagesWidth = row.width
            this.imagesHeight = row.height
            // console.log('imagesWidth', this.imagesWidth);
            // console.log('imagesHeight', this.imagesHeight);
            // console.log('scale', this.scale);
          } else {
            this.scale = 1
            this.imagesWidth = 200
            this.imagesHeight = 200
          }
        }
        if (this.uploadType == 'video') {
          this.videoPath = row.src
        }
        if (this.uploadType == 'audio') {
          this.audioPath = row.src
        }
      },
      imagesWidthChange(val) {
        this.imagesHeight = Math.round(val / this.scale)
      },
      imagesHeightChange(val) {
        this.imagesWidth = Math.round(val * this.scale)
      },
      // 点击预览
      handlePreview(row, currentIndex) {
        this.currentIndex = currentIndex
        this.previewShow = true
        if (this.uploadType == 'image') {
          this.imagePath = row.src
        }
        if (this.uploadType == 'video') {
          this.videoPath = row.src
        }
        if (this.uploadType == 'audio') {
          this.audioPath = row.src
        }
      },
      // 上一页
      prevView() {
        this.currentIndex = this.currentIndex - 1 < 0 ? this.previewGroup.length - 1 : this.currentIndex - 1
        if (this.uploadType == 'video') {
          this.videoPath = this.previewGroup[this.currentIndex]
        }
        if (this.uploadType == 'image') {
          this.imagePath = this.previewGroup[this.currentIndex]
        }
        if (this.uploadType == 'audio') {
          this.audioPath = this.previewGroup[this.currentIndex]
        }
      },
      // 下一页
      nextView() {
        this.currentIndex = this.currentIndex + 1 == this.previewGroup.length ? 0 : this.currentIndex + 1
        if (this.uploadType == 'video') {
          this.videoPath = this.previewGroup[this.currentIndex]
        }
        if (this.uploadType == 'image') {
          this.imagePath = this.previewGroup[this.currentIndex]
        }
        if (this.uploadType == 'audio') {
          this.audioPath = this.previewGroup[this.currentIndex]
        }
      },
      // 提交说明
      submitIntro() {
        let format = new FormData()
        let params = {
          remark: this.remark,
          resourceClassificationId: this.editId,
        }
        for (const key in params) {
          format.append(key, params[key])
        }
        editListFile(format).then(res => {
          this.$modal.msgSuccess('修改成功')
          this.openIntroDialog = false
          this.loadResourceList()
        })
      },
      handleDownload(row) {
        let params = {
          resourceId: row.resourceId,
        }
        downLoad(params).then(async data => {
          //下载处理
          const isLogin = await blobValidate(data)
          if (isLogin) {
            saveAs(new Blob([data]), row.name)
          } else {
            const resText = await data.text()
            const rspObj = JSON.parse(resText)
            const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default']
            Message.error(errMsg)
          }
        })
      },
      // 提交选中的资源
      handleSubmit() {
        if (this.selectedRows.length == 0) {
          this.$message.error({
            message: '请添加需要上传的文件',
          })
          return
        }
        let results = []
        this.selectedRows.forEach(item => {
          console.log(item)
          let obj = {
            path: item.internalUrl,
            name: item.name,
            src: item.src, //文件预览地址
            downloadSrc: item.downloadSrc, //文件下载地址
            fileSize: item.fileSize,
            fileSizeName: item.fileSizeName,
            resourceType: item.resourceType,
            resourceId: item.resourceId,
            suffix: item.suffix, // 文件后缀
            filePreviewButton: this.filePreviewButton, // 判断是否打开附件预览
          }
          // 选择了按宽度插图
          if (this.imageSetting == 1) {
            obj.width = this.imagesWidth
          }
          // 选择了按约束比例插图
          if (this.sizeType == 2 && this.imageSetting == 3) {
            obj.width = this.imagesWidth
            obj.height = this.imagesHeight
          }
          // 视频的宽高
          if (this.sizeType == 3) {
            obj.width = this.videoWidth > 0 ? this.videoWidth : item.width
            obj.height = this.videoHeight > 0 ? this.videoHeight : item.height
          }
          results.push(obj)
        })
        this.reset()
        this.$emit('ok', results)
      },
      handleClose() {
        this.reset()
        this.$emit('update:open', false)
      },
      reset() {
        this.selectedRows = []
        this.imagePath = undefined
        this.videoPath = undefined
        this.audioPath = undefined
        this.filePreviewButton = false
        this.visible = false
        this.imageSetting = 1
        this.imagesWidth = 200
        this.imagesHeight = 200
        this.videoWidth = undefined
        this.videoHeight = undefined
        this.scale = 1
      },
      // 说明dialog关闭
      closeRemarkDialog() {
        this.openIntroDialog = false
        this.remark = ''
      },
    },
  }
</script>
<style lang="scss">
  .resource-container {
    width: 100%;
    height: 530px;
    display: flex;

    .left-list {
      flex: 1;
    }

    .right-preview {
      margin-left: 1%;
      width: 28%;
      display: flex;
      flex-direction: column;

      .images-preview {
        height: 230px;
        width: 100%;
        padding: 5px;
        border: 1px solid #ccc;
        margin-bottom: 20px;
        display: flex;
        justify-content: center;
        align-items: center;
      }

      input::-webkit-outer-spin-button,
      input::-webkit-inner-spin-button {
        -webkit-appearance: none;
      }

      input[type='number'] {
        -moz-appearance: textfield;
      }
    }
  }

  .footer-button {
    width: 100%;
    display: flex;
    justify-content: space-between;
    margin-top: -20px;

    .mr12 {
      margin-right: 10px;
      font-size: 14px;
      color: #6a6a6a;
    }
  }

  .preview-audio {
    position: fixed;
    width: 100vw;
    height: 100vh;
    z-index: 100000;
    left: 0;
    top: 0;

    .preview-mask {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(0, 0, 0, 0.8);
      z-index: 1;
    }

    .close-preview {
      position: relative;
      padding: 40px;
      font-size: 24px;
      color: #fff;
      text-align: right;
      z-index: 20;
    }

    .preview-container {
      position: relative;
      width: 100%;
      height: 100%;
      display: flex;
      justify-content: center;
      align-items: center;
      z-index: 2;
      top: -10%;
    }

    .prev-button {
      position: absolute;
      left: 80px;
      top: 50%;
      color: #fff;
      z-index: 10;
    }

    .next-button {
      position: absolute;
      right: 80px;
      top: 50%;
      color: #fff;
      z-index: 10;
    }

    .el-icon-arrow-left {
      font-size: 20px;
    }

    .el-icon-arrow-right {
      font-size: 20px;
    }
  }
</style>
