<template>
  <div>
    <!-- 操作及搜索 -->
    <el-container>
      <el-header style="height: 40px">
        <el-row :gutter="24" class="mb12">
          <el-col :span="8">
            <el-row :gutter="10">
              <el-button icon="el-icon-circle-plus" size="mini" @click="handleAdd" v-if="addButtonShow">新增</el-button>
              <el-button icon="el-icon-remove" size="mini" :disabled="multiple" @click="handleBatchDelate()"
                >删除</el-button
              >
              <el-button icon="el-icon-s-promotion" size="mini" :disabled="multiple">发布</el-button>
              <el-button icon="el-icon-delete-solid" size="mini" @click="handleClickRecycle">回收站</el-button>
            </el-row>
          </el-col>
          <el-col :span="16">
            <el-form
              :model="queryParams"
              ref="queryForm"
              :inline="true"
              size="mini"
              class="el-form-search"
              v-if="showSearch"
            >
              <el-form-item label="名称">
                <el-input v-model="queryParams.name"> </el-input>
              </el-form-item>
              <el-form-item label="文件名">
                <el-input v-model="queryParams.fileName"> </el-input>
              </el-form-item>
              <el-form-item :label="$t('Common.CreateTime')">
                <el-date-picker
                  v-model="dateRange"
                  style="width: 260px"
                  value-format="yyyy-MM-dd"
                  type="daterange"
                  range-separator="-"
                  :start-placeholder="$t('Common.BeginDate')"
                  :end-placeholder="$t('Common.EndDate')"
                ></el-date-picker>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" icon="el-icon-search" @click="handleQuery">{{
                  $t('Common.Search')
                }}</el-button>
                <el-button icon="el-icon-plus" size="mini" class="ml10" @click="showSearch = !showSearch"
                  >返回</el-button
                >
              </el-form-item>
            </el-form>
            <div v-else style="text-align: right">
              <el-input
                v-model="queryParams.name"
                size="mini"
                clearable
                style="width: 200px"
                placeholder="请输入类别名称"
                @keyup.enter.native="handleQuery"
                class="mr10"
              />
              <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
              <el-button icon="el-icon-plus" size="mini" class="ml10" @click="showSearch = !showSearch"
                >高级搜索</el-button
              >
            </div>
          </el-col>
        </el-row>
      </el-header>
      <!-- 列表 -->
      <el-main>
        <el-table
          v-loading="loading"
          ref="tableContentList"
          :data="resourceList"
          @selection-change="handleSelectionChange"
          size="mini"
        >
          <el-table-column type="selection" width="50" align="center" key="1" />

          <el-table-column label="图示" width="200" align="center" v-if="uploadType == 'image'">
            <template slot-scope="scope">
              <el-image
                :ref="`img${scope.row.resourceId}`"
                style="width: 160px; height: 100px"
                :src="scope.row.src + '?_=' + current"
                fit="contain"
                :preview-src-list="previewGroup"
                @click="handleIndex(scope.row.src)"
              ></el-image>
            </template>
          </el-table-column>

          <el-table-column label="名称" align="left" key="3">
            <template slot-scope="scope">
              <span v-if="uploadType == 'file'" @click="handleDownload(scope.row)">{{ scope.row.name }}</span>
              <span v-else @click="handlePreviewVideo(scope.row, scope.$index)">{{ scope.row.name }}</span>
            </template>
          </el-table-column>

          <el-table-column label="文件名称" prop="fileName" align="left" key="4" />

          <el-table-column label="时间" width="180" prop="updateTime" align="center" key="5" />

          <el-table-column label="大小" width="180" prop="fileSizeName" align="center" key="6" />

          <el-table-column label="说明" width="100" align="center" key="7">
            <template slot-scope="scope">
              <div class="svg-style" @click="handleIndro(scope.row)">
                <i class="el-icon-view"></i>
              </div>
            </template>
          </el-table-column>

          <el-table-column
            label="预览"
            width="100"
            align="center"
            v-if="uploadType == 'video' || uploadType == 'audio'"
            key="8"
          >
            <template slot-scope="scope">
              <div class="svg-style" @click="handlePreviewVideo(scope.row)">
                <i class="el-icon-search"></i>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="更新" width="100" align="center" key="9">
            <template slot-scope="scope">
              <div class="svg-style" @click="handleEdit(scope.row)">
                <i class="el-icon-edit-outline"></i>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="裁剪" width="100" align="center" key="10" v-if="uploadType == 'image'">
            <template slot-scope="scope">
              <div class="svg-style" @click="handleCropping(scope.row)">
                <i class="el-icon-scissors"></i>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="下载次数" width="100" align="center" v-if="uploadType == 'file'" key="11">
            <template slot-scope="scope">
              <span @click="handleDownloadNumber(scope.row)">
                {{ scope.row.download }}
              </span>
            </template>
          </el-table-column>
        </el-table>
        <pagination
          v-show="total > 0"
          :total="total"
          :page.sync="queryParams.pageNum"
          :limit.sync="queryParams.pageSize"
          @pagination="loadResourceList"
        />
      </el-main>
    </el-container>
    <!-- 说明dialog -->
    <el-dialog title="说明修改" :visible.sync="openIntroDialog" width="500px" append-to-body @close="closeRemarkDialog">
      <el-input type="textarea" :rows="8" v-model="remark"> </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitIntro">{{ $t('Common.Confirm') }}</el-button>
        <el-button @click="openIntroDialog = !openIntroDialog">{{ $t('Common.Cancel') }}</el-button>
      </div>
    </el-dialog>
    <!-- 下载次数弹框 -->
    <resource-download-list :open.sync="openDownlaodDialog" :editId="editId"></resource-download-list>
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
    <!-- 更新 -->
    <resource-edit-dialog
      @ok="uploadOk"
      :open.sync="openEditDialog"
      :uploadType="uploadType"
      :editId="editId"
      ref="uploadEdit"
    ></resource-edit-dialog>
    <!-- 裁剪 dialog  -->
    <resource-cropping
      @ok="uploadOk"
      :open.sync="openCroppingDialog"
      :croppingImage="croppingImage"
      :suffix="suffix"
      :editId="editId"
    ></resource-cropping>
    <!-- 视频音频的预览 -->
    <div class="preview-video" v-if="previewShow">
      <div class="close-preview" @click="previewShow = false">
        <i class="el-icon-close"></i>
      </div>
      <div class="prev-button">
        <el-button type="info" icon="el-icon-arrow-left" circle style="padding: 15px" @click="prevView()"></el-button>
      </div>
      <div class="next-button">
        <el-button type="info" icon="el-icon-arrow-right" circle style="padding: 15px" @click="nextView()"></el-button>
      </div>
      <div class="video">
        <el-image :src="imagePath" fit="cover" v-if="uploadType == 'image'"></el-image>

        <video controls style="width: 400px; height: 400px" :src="videoPath" v-if="uploadType == 'video'"></video>

        <audio controls style="width: 400px; height: 400px" :src="audioPath" v-if="uploadType == 'audio'"></audio>
      </div>
    </div>
  </div>
</template>
<script>
  import { getResourceList, editListFile, deleteFile, downLoad } from '@/api/contentcore/resourceClass'

  import resourceUploadFile from '@/views/cms/contentcore/resourceUploadFile'
  import resourceUploadVideo from '@/views/cms/contentcore/resourceUploadVideo'
  import resourceCropping from '@/views/cms/contentcore/resourceCropping'
  import resourceDownloadList from '@/views/cms/contentcore/resourceDownloadList'
  import resourceEditDialog from '@/views/cms/contentcore/resourceEditDialog'

  import { saveAs } from 'file-saver'
  import { blobValidate } from '@/utils/chestnut'

  export default {
    name: 'resourceList',
    components: {
      resourceUploadFile,
      resourceUploadVideo,
      resourceCropping,
      resourceDownloadList,
      resourceEditDialog,
    },
    data() {
      return {
        current: 0,
        loading: false,
        showSearch: false,
        total: 0,
        // 选中数组
        selectedRows: [],
        // 非单个禁用
        single: true,
        // 弹出框标题
        title: '',
        // 非多个禁用
        multiple: true,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          resourceClassificationId: '',
          name: undefined,
          fileName: undefined,
          beginTime: undefined,
          endTime: undefined,
        },
        dateRange: [],
        // 文件列表
        resourceList: [],
        // 新建文件dialog
        openFileDialog: false,
        openVideoDialog: false,
        openCroppingDialog: false,
        // 下载次数弹框
        openDownlaodDialog: false,
        // 说明弹框
        openIntroDialog: false,
        // 更新弹框
        openEditDialog: false,
        // 新增数据
        addForm: {
          uploadForm: {},
        },
        remark: '',
        fileList: [],
        filedata: null,
        addButtonShow: false,
        editId: undefined,
        uploadType: undefined,
        croppingImage: '',
        previewShow: false,
        videoPath: undefined,
        audioPath: undefined,
        previewGroup: [],
        tempPreviewGroup: [],
        currentIndex: 0,
        suffix: undefined,
      }
    },
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (JSON.stringify(newVal) !== '{}') {
            // 树状图最上级点击 不需要跳转页面
            if (!newVal.isRoot) {
              this.addButtonShow = newVal.label == '其他类别' ? false : true
              if (newVal.id) {
                this.queryParams.resourceClassificationId = newVal.id
                this.uploadType = newVal.resourceType
                this.loadResourceList()
              }
            }
          }
        },
        immediate: true,
      },
    },
    methods: {
      // 列表初始化
      loadResourceList() {
        this.loading = true
        this.current = new Date().getTime()
        getResourceList(this.queryParams).then(response => {
          this.loading = false
          this.total = parseInt(response.data.total)
          this.resourceList = response.data.rows
          this.previewGroup = []
          response.data.rows.map(item => {
            this.previewGroup.push(item.src + '?_=' + this.current)
          })
        })
      },
      // 点击搜索
      handleQuery() {
        if (this.showSearch) {
          //高级搜索
          if (this.dateRange && this.dateRange.length == 2) {
            this.queryParams.beginTime = this.dateRange[0] + ' 00:00:00'
            this.queryParams.endTime = this.dateRange[1] + ' 23:59:59'
          } else {
            this.queryParams.beginTime = undefined
            this.queryParams.endTime = undefined
          }
        } else {
          this.queryParams.fileName = undefined
          this.queryParams.beginTime = undefined
          this.queryParams.endTime = undefined
        }
        this.loadResourceList()
      },
      // 点击新增
      handleAdd() {
        //告诉子组件是新增还是修改
        if (this.uploadType == 'image' || this.uploadType == 'file') {
          this.title = '文件上传'
          this.openFileDialog = true
        }
        if (this.uploadType == 'audio' || this.uploadType == 'video') {
          this.title = '新增'
          this.openVideoDialog = true
        }
      },
      // 点击更新
      handleEdit(row) {
        this.editId = row.resourceId
        this.openEditDialog = true
      },
      // 点击回收站
      handleClickRecycle() {
        this.$emit('openList', false)
      },
      // 点击裁剪
      handleCropping(row) {
        console.log('cropping', row)
        this.croppingImage = row.src + '?_=' + this.current
        this.suffix = row.suffix
        this.editId = row.resourceId
        this.$nextTick(() => {
          this.openCroppingDialog = true
        })
      },
      // 点击下载次数
      handleDownloadNumber(row) {
        this.editId = row.resourceId
        this.openDownlaodDialog = true
      },
      // 点击说明
      handleIndro(row) {
        this.openIntroDialog = true
        this.remark = row.remark !== 'undefined' ? row.remark : ''
        this.editId = row.resourceId
      },
      // 批量删除
      handleBatchDelate() {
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
            this.loadResourceList()
          })
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.selectedRows = selection.map(item => item)
        this.single = selection.length != 1
        this.multiple = !selection.length
      },
      handleIndex(index) {
        let start = this.previewGroup.splice(index)
        let remain = this.previewGroup.splice(0, index)
        this.previewGroup = start.concat(remain)
      },
      handlePreviewVideo(row, index) {
        this.currentIndex = index
        if (this.uploadType == 'video') {
          this.previewShow = true
          this.videoPath = row.src
        }
        if (this.uploadType == 'audio') {
          this.previewShow = true
          this.audioPath = row.src
        }
        if (this.uploadType == 'image') {
          this.handleIndex(index)
          this.$nextTick(() => {
            this.$refs['img' + row.resourceId].clickHandler()
          })
        }
      },
      // 上一页
      prevView() {
        this.currentIndex = this.currentIndex - 1 < 0 ? this.previewGroup.length - 1 : this.currentIndex - 1
        if (this.uploadType == 'video') {
          this.videoPath = this.previewGroup[this.currentIndex]
        } else {
          this.audioPath = this.previewGroup[this.currentIndex]
        }
      },
      // 下一页
      nextView() {
        this.currentIndex = this.currentIndex + 1 == this.previewGroup.length ? 0 : this.currentIndex + 1
        if (this.uploadType == 'video') {
          this.videoPath = this.previewGroup[this.currentIndex]
        } else {
          this.audioPath = this.previewGroup[this.currentIndex]
        }
      },
      //下载处理
      handleDownload(row) {
        let params = {
          resourceId: row.resourceId,
        }
        downLoad(params).then(async data => {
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
      // dialog关闭
      closeRemarkDialog() {
        this.openIntroDialog = false
        this.remark = ''
      },
      // 上传成功
      uploadOk() {
        this.openFileDialog = false
        this.openVideoDialog = false
        this.openCroppingDialog = false
        this.openEditDialog = false
        this.loadResourceList()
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
          this.$modal.msgSuccess('操作成功')
          this.openIntroDialog = false
          this.loadResourceList()
        })
      },
    },
  }
</script>
<style lang="scss">
  .tree-header {
    font-size: 16px;
    font-weight: 700;
    line-height: 22px;
    color: #424242;
    width: 100%;
    text-align: left;
    padding-left: 4px;
  }

  .cms-file .el-card__body {
    padding: 0 10px;
  }

  .cms-file .el-aside {
    width: 220px;
    padding: 0;
    border-radius: 4px;
    border: 1px solid #e6ebf5;
    background-color: #fff;
  }

  .cms-file .btn-toolbar {
    margin-bottom: 10px;
  }

  .cms-file .btn-toolbar .el-button {
    margin-right: 10px;
    margin-left: 0;
  }

  .cms-file .el-scrollbar__wrap {
    overflow-x: hidden;
  }

  .cms-file .span-path {
    line-height: 30px;
  }

  .cms-file .path-spliter {
    display: inline-block;
    padding: 0 5px;
  }

  .preview-video {
    position: fixed;
    width: 100vw;
    height: 100vh;
    z-index: 100000;
    background: #000;
    opacity: 0.9;
    left: 0;
    top: 0;

    .close-preview {
      padding: 40px;
      font-size: 24px;
      color: #fff;
      text-align: right;
    }

    .video {
      width: 100%;
      height: 100%;
      display: flex;
      justify-content: center;
      align-items: center;
    }

    .prev-button {
      position: absolute;
      left: 80px;
      top: 50%;
      color: #fff;
    }

    .next-button {
      position: absolute;
      right: 80px;
      top: 50%;
      color: #fff;
    }

    .el-icon-arrow-left {
      font-size: 20px;
    }

    .el-icon-arrow-right {
      font-size: 20px;
    }
  }
</style>
