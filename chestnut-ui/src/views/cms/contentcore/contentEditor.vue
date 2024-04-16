<template>
  <div>
    <div class="mb12">
      <!--      todo 按钮改buttonList 第二个按钮为primary-->
      <el-button plain size="mini" type="default" @click="handleGoBack"> 返回 </el-button>
      <template v-if="editButtonShow">
        <el-button class="dropdown-btn" type="primary" size="mini" @click="beforeErrorCorrection">事前纠错</el-button>
        <i class="el-icon-right"></i>
        <el-dropdown
          class="dropdown-btn"
          split-button
          type="primary"
          size="mini"
          @click="handleSave"
          :disabled="!saveBtnVisible"
        >
          保存
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="handleSave('continueAdd')" v-if="opType === 'ADD'"
              >保存并继续新增</el-dropdown-item
            >
            <el-dropdown-item
              @click.native="handleSave('applyFor')"
              v-if="isApprove === 'Y' && (opType === 'ADD' || approveStatus === 3)"
              >保存并申请审核</el-dropdown-item
            >
            <el-dropdown-item @click.native="handleSave('pass')" v-if="isApprove === 'Y' && userRole === 'Y'"
              >保存并审核通过</el-dropdown-item
            >
            <el-dropdown-item @click.native="handleSaveAndSend">保存并呈送</el-dropdown-item>
            <el-dropdown-item @click.native="handleSaveAndPreview">保存并预览</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>

        <el-button plain size="mini" type="default" @click="handlePreview">
          {{ $t('CMS.ContentCore.Preview') }}
        </el-button>
      </template>

      <el-button plain type="default" size="mini" v-if="justUpdateBtnShow" @click="handleSave">仅修改</el-button>
      <el-button plain type="primary" size="mini" v-if="processHandleBtnShow" @click="processHandle">处理</el-button>
      <el-button plain type="primary" size="mini" v-if="trackBtnShow" @click="processTrack">流程跟踪</el-button>
      <el-button plain type="default" size="mini" v-if="errorCorrectionBtnShow" @click="errorCorrection"
        >纠错</el-button
      >
      <el-button plain type="default" size="mini" v-if="sendBtnShow" @click="handleShare">呈送关系</el-button>
      <el-button plain size="mini" type="default" v-if="previewBtnShow" @click="handlePreview">
        {{ $t('CMS.ContentCore.Preview') }}
      </el-button>
    </div>
    <div style="margin: 6px 0" v-if="textShow">
      <span>{{ prefixTitle }}{{ form.title }}({{ siteName }},{{ form.catalogName }})</span>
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
          <!--          this.form.linkFlag !== 'Y' &&-->
          <el-card shadow="always" v-if="this.contentType === 'article'" style="height: 100%">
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
    <!--    流程跟踪-->
    <process-track ref="processTrack"></process-track>
    <!--    流程处理-->
    <process-handle ref="processHandle" @handleSaveForChild="handleSaveForChild"></process-handle>
    <!--    呈送关系-->
    <content-list-share-dialog
      ref="shareDialog"
      :catalog-id="catalogId"
      :selected-contents="[form]"
      @ok="finishedMethod"
    />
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
    getApproveByCatalogId,
    getUserRole,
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
  import processTrack from '@/views/cms/toDoList/components/processTrack'
  import processHandle from '@/views/cms/toDoList/components/processHandle'
  import contentListShareDialog from '@/views/cms/contentcore/contentListShareDialog'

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
      processTrack,
      processHandle,
      contentListShareDialog,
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
          disclosureNodeName: [{ required: true, message: '请选择节点', trigger: 'blur' }],
          disclosureWayValue: [{ required: true, message: '请选择公开方式', trigger: 'change' }],
          disclosureApproveSystemValue: [{ required: true, message: '请选择审核程序', trigger: 'change' }],
        },
        openTemplateSelector: false, // 模板选择弹窗
        publishPipeActiveName: '',
        selectExTemplate: false,
        publishAfterSave: false,
        toPublishAfterSave: false,
        htmlContentShow: false,
        editButtonShow: true,
        processHandleBtnShow: false,
        trackBtnShow: false,
        sendBtnShow: false,
        errorCorrectionBtnShow: false,
        justUpdateBtnShow: false,
        previewBtnShow: false,
        textShow: false,
        contentApproveId: '', //流程跟踪ID
        siteName: '', //站点名
        prefixTitle: '',
        isErrorCorrection: false, //标识是否已纠错
        nodeLevel: 0, // 当前nodeLevel
        processStatus: 0, // 审核状态(退回用)
        judgeBtn: false, // 判断是否需提前调用接口获取仅修改按钮显示标识
        approveStatus: '', // 审核状态
        userRole: 'N',
        isApprove: 'N',
        saveBtnVisible: false,
      }
    },
    created() {
      //firstImage button
      getUserProfile().then(response => {
        this.form.firstImage = response.data.user.firstImageFlag
      })
    },
    mounted() {
      this.getSaveBtnListVisible()
      this.$nextTick(() => {
        if (this.judgeBtn) {
          // 提前调用为了获取仅修改按钮显示标识
          this.$refs.processHandle.show(this.contentApproveId, this.nodeLevel, this.processStatus)
        }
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
          this.approveStatus = newVal.approveStatus
          this.initData()
        },
        immediate: true,
        deep: true,
      },
    },
    methods: {
      // 设置信息列表入口的按钮
      setInfoListBtn() {
        this.sendBtnShow = true
        this.errorCorrectionBtnShow = true
      },
      finishedMethod() {},
      // 查看保存下拉按钮显示状态
      getSaveBtnListVisible() {
        getApproveByCatalogId(this.catalogId).then(res => {
          this.isApprove = res.data
        })
        getUserRole(this.$cache.local.get('CurrentSite')).then(res => {
          this.userRole = res.data
        })
      },
      // 单独设置仅修改按钮是否可见
      setJustUpdateVisible(visible) {
        this.justUpdateBtnShow = visible
      },
      // 控制待办事宜按钮显示
      showPendingButton(contentApproveId, siteName, processStatus, judgeBtn) {
        this.judgeBtn = judgeBtn
        this.sendBtnShow = true
        this.editButtonShow = false
        this.processHandleBtnShow = true
        this.trackBtnShow = true
        this.errorCorrectionBtnShow = true
        this.previewBtnShow = true
        this.textShow = true
        this.contentApproveId = contentApproveId
        this.siteName = siteName
        this.prefixTitle = '待办申请: '
        this.processStatus = processStatus
      },
      // 控制我的申请按钮显示
      showMyApplyButton(contentApproveId, siteName) {
        this.contentApproveId = contentApproveId
        this.editButtonShow = false
        this.trackBtnShow = true
        this.textShow = true
        this.siteName = siteName
        this.prefixTitle = '我的申请: '
      },
      // 控制我的信息按钮显示
      showMyInfoButton(siteName) {
        this.errorCorrectionBtnShow = true
      },
      // 控制已办事宜按钮显示
      showDoneButton(contentApproveId, siteName) {
        this.contentApproveId = contentApproveId
        this.editButtonShow = false
        this.trackBtnShow = true
        this.textShow = true
        this.siteName = siteName
        this.prefixTitle = '已办申请: '
      },
      // 控制退回按钮显示
      showSendBackButton(contentApproveId, siteName, nodeLevel, processStatus, judgeBtn) {
        this.judgeBtn = judgeBtn
        this.sendBtnShow = true
        this.editButtonShow = false
        this.processHandleBtnShow = true
        this.trackBtnShow = true
        this.errorCorrectionBtnShow = true
        this.previewBtnShow = true
        this.textShow = true
        this.contentApproveId = contentApproveId
        this.siteName = siteName
        this.nodeLevel = nodeLevel
        this.processStatus = processStatus
        this.prefixTitle = nodeLevel === 0 && processStatus === 1 ? '重新申请: ' : '待办申请: '
      },
      // 控制管理事宜按钮显示
      showManageButton(contentApproveId, siteName) {
        this.editButtonShow = false
        this.trackBtnShow = true
        this.textShow = true
        this.contentApproveId = contentApproveId
        this.siteName = siteName
        this.prefixTitle = '管理申请: '
      },
      errorCorrection() {
        this.isErrorCorrection = true
        this.$alert('纠错检查已完成，未发现信息错误', '消息', {
          confirmButtonText: '确定',
        })
      },
      beforeErrorCorrection() {
        this.saveBtnVisible = true
        this.$alert('纠错检查已完成，未发现信息错误', '消息', {
          confirmButtonText: '确定',
        })
      },
      processHandle() {
        if (this.isErrorCorrection) {
          this.$refs.processHandle.openDialog(this.processStatus)
        } else {
          this.$message.warning('处理信息，请点击纠错按钮进行纠错')
        }
      },
      processTrack() {
        this.$refs.processTrack.show(this.contentApproveId)
      },
      handleShare() {
        this.$refs.shareDialog.open()
      },
      handleChange(val) {},
      handleTabClick(tab, event) {},
      toggleOtherTitle() {
        this.showOtherTitle = !this.showOtherTitle
      },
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
          // 合并过来的
          if (this.editorParams.contentHtml !== null) {
            this.form.contentHtml = this.editorParams.contentHtml
          }
          // 动态的必填属性
          if (this.form.basicSetting.groupClassificationFlag == 'Y') {
            //组配分类
            this.rules.disclosureGroupClassName = [{ required: true, message: '请选择组配分类', trigger: 'blur' }]
          }
          if (this.form.basicSetting.themeClassificationFlag == 'Y') {
            //主题分类
            this.rules.disclosureThemeClassName = [{ required: true, message: '请选择主题分类', trigger: 'blur' }]
          }
          if (this.form.basicSetting.genreClassificationFlag == 'Y') {
            // 体裁
            this.rules.disclosureGenreClassName = [{ required: true, message: '请选择体裁分类', trigger: 'blur' }]
          }
          if (this.form.basicSetting.fivePublicClassificationFlag == 'Y') {
            //五公开分类必填
            this.rules.disclosureFivePublicName = [{ required: true, message: '请选择五公开分类', trigger: 'blur' }]
          }
          if (this.form.basicSetting.projectPublicClassificationFlag == 'Y') {
            //项目公开必填
            this.rules.disclosureProjectName = [{ required: true, message: '请选择项目公开', trigger: 'blur' }]
          }
          if (this.form.basicSetting.validityFlag == 'Y') {
            //有效性必填
            this.rules.disclosureValidityName = [{ required: true, message: '请选择有效性', trigger: 'blur' }]
          }
          if (this.form.basicSetting.normativeFileCodeFlag == 'Y') {
            //规范性文件登记号必填
            this.rules.disclosurestandardFileCode = [
              { required: true, message: '请输入规范性文件登记号必填', trigger: 'blur' },
            ]
          }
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
          // this.form.timed_tasks = response.data.timed_tasks == '0' ? false : true
          this.form.timedTasks = response.data.timedTasks ? response.data.timedTasks : 0
          //新增的时候默认创建时间
          if (!response.data.createTime) {
            this.$set(this.form, 'createTime', this.parseTime(new Date().getTime()))
            this.$set(this.form, 'onlineDate', this.parseTime(new Date().getTime()))
            this.$set(this.form, 'displayTimeType', 0)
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
        // const that = this;
        // if (this.isFormChanged()) {
        //   this.$confirm(this.$t('CMS.Content.CloseContentEditorTip'), this.$t('Common.SystemTip'), {
        //     confirmButtonText: this.$t('Common.Confirm'),
        //     cancelButtonText: this.$t('Common.Cancel'),
        //     type: "warning",
        //   }).then(function () {
        //     const obj = { path: "/configs/content" };
        //     that.$tab.closeOpenPage(obj);
        //   })
        // } else {
        //   const obj = { path: "/configs/content" };
        //   this.$tab.closeOpenPage(obj);
        // }
        // 重置纠错状态
        this.isErrorCorrection = false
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
      handleSave(sign) {
        if (!this.isErrorCorrection) {
          return this.$message.warning('处理信息，请点击纠错按钮进行纠错')
        } else {
          this.$refs['form'].validate(async valid => {
            if (valid) {
              // 截取首张图（未完成）
              // if (this.form.firstImage) {
              //   this.form.internalUrl = this.getImge(this.form.contentHtml)
              // }
              this.form.contentHtml = this.form.contentHtml ? this.form.contentHtml : ''
              this.$set(this.form, 'saveOpe', 0)
              if (sign === 'applyFor') {
                this.form.saveOpe = 1
              } else if (sign === 'pass') {
                this.form.saveOpe = 2
              }
              // 录入人为空时传当前用户
              if (!this.form.editor) {
                await getUserProfile().then(response => {
                  this.$set(this.form, 'editor', response.data.user.nickName)
                  this.$set(this.form, 'editorId', response.data.user.userId)
                })
              }
              this.form.informationDisclosureFlag = this.form.informationDisclosureFlag
                ? this.form.informationDisclosureFlag
                : 'N'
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
              if (this.form.catalogInformationDisclosureFlag == 'Y') {
                let disclosureWayValue, time
                if (this.form.disclosureWayValue == '0') {
                  disclosureWayValue = '主动公开'
                } else if (this.form.disclosureWayValue == '1') {
                  disclosureWayValue = '依申请公开'
                } else {
                  disclosureWayValue = '不公开'
                }

                if (this.form.writtenDate) {
                  time = this.form.writtenDate.split(' ')[0]
                }
                this.form.disclosureHtml = `
              <div>
                  <ul class="ul-box" style='display:flex;flex-wrap: wrap;'>
                    <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center; background: #F2F2F2;'>
                        <p style='width:30%;color: #999;text-align: center;'>索引号:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;' id='publicIndex'></span>
                    </li>
                    <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center; background: #F2F2F2;'>
                        <p style='width:30%;color: #999;text-align: center;'>文件编号:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;'>${this.form.disclosureFileCode ? this.form.disclosureFileCode : ''
                }</span>
                    </li>
                     <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center;'>
                        <p style='width:30%;color: #999;text-align: center;'>成文日期:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;'>${time ? time : ''}</span>
                    </li>
                    <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center;'>
                        <p style='width:30%;color: #999;text-align: center;'>发布机构:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;'>${this.form.disclosurePublishAgencyName ? this.form.disclosurePublishAgencyName : ''
                }</span>
                    </li>
                    <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center; background: #F2F2F2;'>
                        <p style='width:30%;color: #999;text-align: center;'>发布日期:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;' id='publishDate'></span>
                    </li>
                    <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center; background: #F2F2F2;'>
                        <p style='width:30%;color: #999;text-align: center;'>有效性:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;'>${this.form.disclosureValidityValue == '0' ? '有效' : '失效'
                }</span>
                    </li>
                    <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center;'>
                        <p style='width:30%;color: #999;text-align: center;'>公开方式:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;'>${disclosureWayValue}</span>
                    </li>
                     <li style='display:flex;width: 50%;padding: 8px 30px;align-items: center;'>
                        <p style='width:30%;color: #999;text-align: center;'>公开范围:</p>
                        <span style='flex:1;text-indent: 2em;color: #111;'>面向社会</span>
                    </li>
                  </ul>
              </div>`
              }
              if (this.opType == 'UPDATE') {
                await saveContent(this.form).then(response => {
                  this.taskId = response.data.taskId
                  this.openProgress = true
                  this.progressTitle = this.$t('CMS.Content.SaveProgressTitle')
                })
              } else {
                this.form.catalogId = this.catalogId
                this.form.contentType = this.contentType
                await addContent(this.form).then(response => {
                  this.taskId = response.data.taskId
                  if (sign === 'continueAdd') {
                    // 保存并新增
                    this.$message.success('保存成功')
                    this.$emit('refresh')
                  } else {
                    this.openProgress = true
                    this.progressTitle = this.$t('CMS.Content.SaveProgressTitle')
                  }
                })
              }
            }
          })
        }
      },
      // 子组件处理时调用保存
      handleSaveForChild(callback) {
        saveContent(this.form)
          .then(res => {
            callback(true, res.data.msg)
          })
          .catch(() => {
            callback(false, res.data.msg)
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
      // 保存并预览
      handleSaveAndPreview() {
        if (!this.isErrorCorrection) {
          return this.$message.warning('处理信息，请点击纠错按钮进行纠错')
        } else {
          this.handleSave()
          this.handlePreview()
        }
      },
      // 保存并呈送
      handleSaveAndSend() {
        if (!this.isErrorCorrection) {
          return this.$message.warning('处理信息，请点击纠错按钮进行纠错')
        } else {
          this.handleSave()
          this.$emit('handleShare', [{ contentId: this.contentId }])
        }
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

  .dropdown-btn {
    margin: 0 10px;
  }

  /deep/.dropdown-btn .el-button--primary {
    color: #606266;
    background-color: #ffffff;
    border-color: #dcdfe6;
  }

  /deep/.dropdown-btn .el-dropdown__caret-button::before {
    content: '';
    position: absolute;
    display: block;
    width: 1px;
    top: 5px;
    bottom: 5px;
    left: 0;
    background: #dcdfe6;
  }
</style>
