<template>
  <div>
    <div class="mb12">
      <el-button plain size="mini" type="warning" @click="handleGoBack"> 返回 </el-button>
      <template v-if="editButtonShow">
        <el-button type="primary" size="mini" disabled>事前纠错</el-button>
        <!--            todo: 保存要做下拉-->
        <el-button icon="el-icon-edit" plain size="mini" type="success" @click="handleSave"
          >{{ $t('Common.Save') }}
        </el-button>
        <el-button plain size="mini" type="primary" @click="handlePreview">
          <svg-icon class="mr5" icon-class="eye-open"></svg-icon>
          {{ $t('CMS.ContentCore.Preview') }}
        </el-button>
        <el-button size="mini" disabled>纠错</el-button>
      </template>
    </div>

    <el-form ref="form" :model="form" :rules="rules" label-width="100px">
      <div style="display: flex">
        <div style="width: 66%; height: 100%; display: flex; flex-direction: column">
          <cms-editor-title :form="form" class="mb12"></cms-editor-title>

          <el-card shadow="always" v-if="xmodelVisible">
            <cms-exmodel-editor
              ref="EXModelEditor"
              :xmodel="form.catalogConfigProps.ContentExtendModel"
              type="content"
              :id="form.contentId"
            >
            </cms-exmodel-editor>
          </el-card>

          <el-card
            shadow="always"
            v-if="this.form.linkFlag !== 'Y' && this.contentType === 'article'"
            style="height: 100%"
          >
            <ueditor v-model="form.contentHtml"></ueditor>
          </el-card>
        </div>

        <div style="flex: 1; margin-left: 20px">
          <cms-editor-tabs :form="form" :opType="opType"></cms-editor-tabs>
        </div>
      </div>
    </el-form>

    <!-- 模板选择组件 -->
    <cms-template-selector
      :open.sync="openTemplateSelector"
      :publishPipeCode="publishPipeActiveName"
      @ok="handleTemplateSelected"
      @cancel="handleTemplateSelectorCancel"
    />
    <!-- 栏目选择组件 -->
    <cms-catalog-selector
      :open.sync="openCatalogSelector"
      @ok="handleCatalogSelectorOk"
      @close="handleCatalogSelectorClose"
    ></cms-catalog-selector>
    <!-- 内容选择组件 -->
    <cms-content-selector
      :open.sync="openContentSelector"
      @ok="handleContentSelectorOk"
      @close="handleContentSelectorClose"
    ></cms-content-selector>
    <!-- 进度条 -->
    <cms-progress
      :title="progressTitle"
      :open.sync="openProgress"
      :taskId="taskId"
      @close="handleProgressClose"
    ></cms-progress>
  </div>
</template>
<script>
  import {
    getInitContentEditorData,
    addContent,
    saveContent,
    toPublishContent,
    publishContent,
    lockContent,
    unLockContent,
    moveContent,
    toSubmitApprove,
    checkRepeat,
  } from '@/api/contentcore/content'

  import Sticky from '@/components/Sticky'
  import UEditor from '@/views/cms/components/UEditorPlus'
  import CMSProgress from '@/views/components/Progress'
  import CMSImageEditor from '@/views/cms/imageAlbum/editor'
  import CMSAudioEditor from '@/views/cms/media/audioEditor'
  import CMSVideoEditor from '@/views/cms/media/videoEditor'
  import CMSLogoView from '@/views/cms/components/LogoView'
  import CMSResourceDialog from '@/views/cms/contentcore/resourceDialog'
  import CMSCatalogSelector from '@/views/cms/contentcore/catalogSelector'
  import CMSContentSelector from '@/views/cms/contentcore/contentSelector'
  import CMSTemplateSelector from '@/views/cms/contentcore/templateSelector'
  import CMSEXModelEditor from '@/views/cms/components/EXModelEditor'
  import CMSTagEditor from '@/views/cms/components/TagEditor'

  import Treeselect from '@riophae/vue-treeselect'
  import '@riophae/vue-treeselect/dist/vue-treeselect.css'

  import contentEditorTitle from '@/views/cms/contentcore/contentEditorTitle'
  import contentEditorRightTabs from '@/views/cms/contentcore/contentEditorRightTabs'
  import { getUserProfile } from '@/api/system/user'

  export default {
    name: 'CMSContentEditor',
    dicts: ['CMSContentAttribute', 'CMSContentStatus'],
    components: {
      Treeselect,
      Sticky,
      ueditor: UEditor,
      'cms-template-selector': CMSTemplateSelector,
      'cms-progress': CMSProgress,
      'cms-image-editor': CMSImageEditor,
      'cms-audio-editor': CMSAudioEditor,
      'cms-video-editor': CMSVideoEditor,
      'cms-resource-dialog': CMSResourceDialog,
      'cms-logo-view': CMSLogoView,
      'cms-catalog-selector': CMSCatalogSelector,
      'cms-content-selector': CMSContentSelector,
      'cms-exmodel-editor': CMSEXModelEditor,
      'cms-tag-editor': CMSTagEditor,
      'cms-editor-title': contentEditorTitle,
      'cms-editor-tabs': contentEditorRightTabs,
    },
    computed: {
      xmodelVisible() {
        return (
          this.form.catalogConfigProps &&
          this.form.catalogConfigProps.ContentExtendModel != null &&
          this.form.catalogConfigProps.ContentExtendModel.length > 0
        )
      },
    },
    props: {
      editorParams: {
        type: Object,
        default: () => {},
      },
    },
    data() {
      return {
        open: false,
        // 遮罩层
        loading: false,
        openProgress: false,
        progressTitle: '',
        taskId: '',
        showOtherTitle: false,
        showTemplate: false,
        catalogId: this.editorParams.catalogId || '0',
        contentId: this.editorParams.contentId || '0',
        openEditorW: this.editorParams.path == '/cms/content/editorW',
        contentType: this.editorParams.contentType,
        opType: !this.editorParams.editorContentId || this.editorParams.editorContentId == '0' ? 'ADD' : 'UPDATE',
        openCatalogSelector: false,
        catalogSelectorFor: undefined,
        openContentSelector: false,
        // 表单参数
        form: {
          attributes: [],
          contentJson: [],
          contentHtml: '',
          downloadRemoteImage: 'Y',
          original: 'N',
          publishPipe: [],
          imageList: [],
          tags: [],
          firstImage: 'N',
        },
        initDataStr: undefined, // 初始化数据jsonString
        publishPipeProps: [],
        rules: {
          title: [{ required: true, message: this.$t('CMS.Content.RuleTips.Title'), trigger: 'blur' }],
        },
        openTemplateSelector: false, // 模板选择弹窗
        publishPipeActiveName: '',
        selectExTemplate: false,
        publishAfterSave: false,
        toPublishAfterSave: false,
        htmlContentShow: false,
        editButtonShow: true,
      }
    },
    created() {
      //firstImage button
      getUserProfile().then(response => {
        this.form.firstImage = response.data.user.firstImageFlag
      })
    },
    watch: {
      editorParams: {
        handler(newVal) {
          this.catalogId = newVal.catalogId || '0'
          this.contentId = newVal.contentId || '0'
          this.openEditorW = newVal.path == '/cms/content/editorW'
          this.contentType = newVal.contentType
          this.opType = !newVal.contentId || newVal.contentId == '0' ? 'ADD' : 'UPDATE'
          if (newVal.copyType == 4) {
            this.htmlContentShow = true
          } else {
            this.htmlContentShow = false
          }
          this.initData()
        },
        immediate: true,
        deep: true,
      },
    },
    methods: {
      onEditorReady(editor) {
        // 设置下编辑器最小高度
        editor.editing.view.change(writer => {
          writer.setStyle('min-height', '800px', editor.editing.view.document.getRoot())
        })
        // 图片上传
        editor.plugins.get('FileRepository').createUploadAdapter = loader => {
          return new ImageUploadAdapter(loader, process.env.VUE_APP_BASE_API + '/cms/resource/upload')
        }
      },
      initData() {
        this.loading = true
        getInitContentEditorData(this.catalogId, this.contentType, this.contentId).then(response => {
          this.loading = false
          response.data.attributes = response.data.attributes || []
          response.data.tags = response.data.tags || []
          response.data.keywords = response.data.keywords || []
          this.form = response.data
          this.catalogId = this.form.catalogId
          this.contentId = this.form.contentId
          this.contentType = this.form.contentType
          this.publishPipeProps = this.form.publishPipeProps
          this.showOtherTitle =
            'Y' === this.form.subTitle ||
            (this.form.quoteTitle && this.form.quoteTitle.length > 0) ||
            (this.form.linkTitle && this.form.linkTitle.length > 0) ||
            (this.form.linkUrl && this.form.linkUrl.length > 0)
          this.publishPipeProps.forEach(pp => {
            if (pp.props.template && pp.props.template.length > 0) {
              this.showTemplate = true
            }
          })
          this.form.timed_tasks = response.data.timed_tasks == '0' ? false : true
          //新增的时候默认创建时间
          if (!response.data.createTime) {
            this.$set(this.form, 'createTime', this.parseTime(new Date().getTime()))
            this.$set(this.form, 'onlineDate', this.parseTime(new Date().getTime()))
            this.$set(this.form, 'displayTimeType', 0)
          }
          if (this.form.copyType == 4) {
            this.editButtonShow = false
          }
          this.initDataStr = JSON.stringify(this.form)
        })
      },
      // 截取富文本img方法
      getImge(contentHtml) {
        let img = []
        contentHtml.replace(/<img [^>]*src=['"]([^'"]+)[^>]*>/, function (match, capture) {
          img = capture
        })
        return img
      },

      //当前时间
      parseTime(time, pattern) {
        if (arguments.length === 0 || !time) {
          return null
        }
        const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}'
        let date
        if (typeof time === 'object') {
          date = time
        } else {
          if (typeof time === 'string' && /^[0-9]+$/.test(time)) {
            time = parseInt(time)
          } else if (typeof time === 'string') {
            time = time
              .replace(new RegExp(/-/gm), '/')
              .replace('T', ' ')
              .replace(new RegExp(/\.[\d]{3}/gm), '')
          }
          if (typeof time === 'number' && time.toString().length === 10) {
            time = time * 1000
          }
          date = new Date(time)
        }
        const formatObj = {
          y: date.getFullYear(),
          m: date.getMonth() + 1,
          d: date.getDate(),
          h: date.getHours(),
          i: date.getMinutes(),
          s: date.getSeconds(),
          a: date.getDay(),
        }
        const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
          let value = formatObj[key]
          // Note: getDay() returns 0 on Sunday
          if (key === 'a') {
            return ['日', '一', '二', '三', '四', '五', '六'][value]
          }
          if (result.length > 0 && value < 10) {
            value = '0' + value
          }
          return value || 0
        })
        return time_str
      },
      //返回
      handleGoBack() {
        this.$emit('close')
      },
      //预览
      handlePreview() {
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: this.form.contentId },
        })
        window.open(routeData.href, '_blank')
      },
      //提交
      handleSave() {
        this.$refs['form'].validate(valid => {
          if (valid) {
            // 截取首张图（未完成）
            // if (this.form.firstImage) {
            //   this.form.internalUrl = this.getImge(this.form.contentHtml)
            // }
            this.form.template = {}
            this.publishPipeProps.map(item => {
              this.form.template[item.pipeCode] = item.props.template
            })
            if (this.xmodelVisible) {
              this.form.params = this.$refs.EXModelEditor.getDatas()
            }
            this.form.opType = this.opType
            //选择创建时间，displayTime=创建时间
            if (this.form.displayTimeType == 0) {
              this.form.displayTime = this.form.createTime
            }
            //选择发布时间，displayTime=创建时间
            if (this.form.displayTimeType == 2) {
              this.form.displayTime = this.form.onlineDate
            }
            //选择发布时间，并且发布时间改动过，就以改动的时间为准
            if (this.form.displayTimeType == 2 && this.form.tempTime) {
              this.form.displayTime = this.form.tempTime
            }

            if (this.opType == 'UPDATE') {
              saveContent(this.form).then(response => {
                this.taskId = response.data.taskId
                this.openProgress = true
                this.progressTitle = this.$t('CMS.Content.SaveProgressTitle')
              })
            } else {
              this.form.catalogId = this.catalogId
              this.form.contentType = this.contentType
              addContent(this.form).then(response => {
                this.taskId = response.data.taskId
                this.openProgress = true
                this.progressTitle = this.$t('CMS.Content.SaveProgressTitle')
              })
            }
          }
        })
      },
      isFormChanged() {
        return JSON.stringify(this.form) != this.initDataStr
      },
      handlePublish() {
        if (this.opType == 'ADD' || this.isFormChanged()) {
          this.handleSave()
          this.toPublishAfterSave = true
          return
        }
        this.doToPublishContent()
      },
      doToPublishContent() {
        toPublishContent([this.form.contentId]).then(response => {
          this.$modal.msgSuccess(this.$t('CMS.ContentCore.ToPublishSuccess'))
        })
      },
      // 修改的提交
      handleFixed() {
        if (this.opType == 'ADD' || this.isFormChanged()) {
          this.handleSave()
          this.publishAfterSave = true
          return
        }
        this.doPublishContent()
      },
      // 新增的提交
      handleApprove() {
        if (this.opType == 'ADD' || this.isFormChanged()) {
          this.handleSave()
          this.publishAfterSave = true
          return
        }
        this.doPublishContent()
      },

      doPublishContent() {
        let data = [
          {
            contentId: this.form.contentId,
          },
        ]
        toSubmitApprove(data).then(response => {
          this.$modal.msgSuccess('提交审批成功')
          // this.loadContentList();
        })
        // publishContent([ this.form.contentId ]).then(response => {
        //     this.$modal.msgSuccess(this.$t('CMS.ContentCore.PublishSuccess'));
        // });
      },
      // 进度条组件
      handleProgressClose(result) {
        if (result.status == 'SUCCESS') {
          if (this.publishAfterSave) {
            this.publishAfterSave = false
            this.doPublishContent()
          }
          if (this.toPublishAfterSave) {
            this.toPublishAfterSave = false
            this.doToPublishContent()
          }
          this.$emit('ok')
        } else {
          this.initDataStr = JSON.stringify(this.form)
        }
      },
      // 模版组件
      handleTemplateSelected(template) {
        this.publishPipeProps.map(pp => {
          if (pp.pipeCode == this.publishPipeActiveName) {
            if (this.selectExTemplate) {
              pp.props.contentExTemplate = template
            } else {
              pp.props.template = template
            }
          }
        })
        this.openTemplateSelector = false
      },
      handleTemplateSelectorCancel() {
        this.openTemplateSelector = false
      },
      // 栏目组件
      handleCatalogSelectorOk(catalogs) {
        if (this.catalogSelectorFor === 'change') {
          if (this.form.contentId && this.form.contentId != null) {
            // 编辑内容
            if (this.form.catalogId != catalogs[0].id) {
              const data = {
                contentIds: [this.form.contentId],
                catalogId: catalogs[0].id,
              }
              moveContent(data).then(response => {
                if (response.code == 200) {
                  this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
                  this.form.catalogId = catalogs[0].id
                  this.form.catalogName = catalogs[0].name
                }
              })
            }
          } else {
            // 新建内容
            this.form.catalogId = catalogs[0].id
            this.form.catalogName = catalogs[0].name
          }
        } else if (this.catalogSelectorFor === 'linkflag') {
          if (catalogs && catalogs.length > 0) {
            this.form.redirectUrl = catalogs[0].props.internalUrl
          }
        }
        this.openCatalogSelector = false
      },
      handleCatalogSelectorClose() {
        this.openCatalogSelector = false
      },
      // 内容组件
      handleContentSelectorOk(contents) {
        if (contents && contents.length > 0) {
          this.form.redirectUrl = contents[0].internalUrl
          this.openContentSelector = false
        } else {
          this.$modal.msgWarning(this.$t('Common.SelectFirst'))
        }
      },
      handleContentSelectorClose() {
        this.openContentSelector = false
      },
    },
  }
</script>
<style scoped>
  .content-editor-container .el-form {
    width: 100%;
  }

  .content-editor-container .el-form-item {
    margin-bottom: 12px;
  }

  .content-editor-container .card-title {
    margin-bottom: 5px;
  }

  .content-editor-container .card-title .el-card__body {
    padding-bottom: 10px;
  }

  .content-editor-container .art-editor-container {
    margin-top: 10px;
    /* max-width: 1320px; */
  }

  .content-editor-container #toolbar-container {
    z-index: 101;
  }

  .content-editor-container #editor-container {
    z-index: 100;
  }
</style>
