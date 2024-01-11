<template>
  <div class="app-container content-editor-container">
    <el-row>
      <el-col :span="24">
        <div class="grid-btn-bar bg-purple-white">
          <template v-if="editButtonShow">
            <el-button plain type="success" size="mini" icon="el-icon-edit" @click="handleSave">{{
              $t('Common.Save')
            }}</el-button>
            <el-button plain type="primary" v-if="buttonShow1" size="mini" icon="el-icon-timer" @click="handleApprove()"
              >提交审批</el-button
            >
            <el-button plain type="primary" v-if="buttonShow2" size="mini" icon="el-icon-timer" @click="handleFixed()"
              >提交审批(修改)</el-button
            >
            <el-button
              plain
              type="primary"
              v-if="buttonShow3"
              size="mini"
              icon="el-icon-timer"
              @click="handleToPublish"
              >{{ $t('CMS.ContentCore.ToPublish') }}</el-button
            >
            <el-button
              plain
              type="primary"
              v-if="buttonShow3"
              size="mini"
              icon="el-icon-s-promotion"
              @click="handlePublish"
              >{{ $t('CMS.ContentCore.Publish') }}</el-button
            >
            <el-button plain type="primary" size="mini" @click="handlePreview"
              ><svg-icon icon-class="eye-open" class="mr5"></svg-icon>{{ $t('CMS.ContentCore.Preview') }}</el-button
            >
            <el-button
              plain
              type="warning"
              v-if="isLock"
              size="mini"
              icon="el-icon-unlock"
              @click="handleChangeLockState"
              >{{ $t('CMS.Content.Unlock') }}</el-button
            >
            <el-button plain type="primary" v-else size="mini" icon="el-icon-lock" @click="handleChangeLockState">{{
              $t('CMS.Content.Lock')
            }}</el-button>
          </template>
          <el-button v-if="openEditorW" plain type="warning" size="mini" icon="el-icon-close" @click="handleClose">{{
            $t('Common.Close')
          }}</el-button>
          <el-button v-else plain type="warning" size="mini" icon="el-icon-back" @click="handleGoBack">{{
            $t('CMS.Content.BackToList')
          }}</el-button>
        </div>
      </el-col>
    </el-row>

    <el-row class="art-editor-container" :gutter="10" v-loading="loading">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-col :span="16">
          <el-row>
            <el-col class="pr10">
              <el-card shadow="always" class="card-title">
                <div class="art-title bg-purple-white">
                  <el-form-item label="标题" prop="title">
                    <el-input
                      v-model="form.title"
                      maxlength="360"
                      show-word-limit
                      style="width: calc(85% - 10px)"
                      @click.native="toggleOtherTitle"
                    >
                    </el-input>
                    <el-popover placement="bottom" width="200" trigger="click">
                      <div>
                        <el-row><el-checkbox v-model="blod">加粗</el-checkbox></el-row>
                        <el-row><el-checkbox v-model="italic">斜体</el-checkbox></el-row>
                        <el-row><el-checkbox v-model="underline">下划线</el-checkbox></el-row>
                        <el-row>
                          <el-select v-model="fontSize" placeholder="请选择字号">
                            <el-option
                              v-for="item in fontSizeOptions"
                              :key="item.value"
                              :label="item.label"
                              :value="item.value"
                            >
                            </el-option>
                          </el-select>
                        </el-row>
                        <el-row>
                          <div>
                            <div style="float: left; margin-top: 10px">颜色:</div>
                            <div style="float: left; margin-top: 5px">
                              <el-color-picker v-model="fontColor" color-format="hex" size="mini"></el-color-picker>
                            </div>
                          </div>
                        </el-row>
                      </div>
                      <el-button slot="reference" icon="el-icon-edit" style="width: 5%"></el-button>
                    </el-popover>
                    <el-button @click="checkRepeatTitle" style="margin-left: 10px; width: 10%">检查重复</el-button>
                  </el-form-item>
                  <div v-if="showOtherTitle" class="art-title bg-purple-white title-detial">
                    <el-form-item label="副标题" v-if="showOtherTitle" prop="sub_title">
                      <el-input v-model="form.sub_title" maxlength="120" show-word-limit class="content-editor-width" />
                    </el-form-item>
                    <el-form-item label="引题" v-if="showOtherTitle" prop="quoteTitle">
                      <el-input
                        v-model="form.quoteTitle"
                        maxlength="120"
                        show-word-limit
                        class="content-editor-width"
                      />
                    </el-form-item>
                    <el-form-item label="链接标题" v-if="showOtherTitle" prop="linkTitle">
                      <el-input v-model="form.linkTitle" maxlength="120" show-word-limit class="content-editor-width" />
                    </el-form-item>
                    <el-form-item label="链接网址" v-if="showOtherTitle" prop="redirect_url">
                      <el-input
                        v-model="form.redirect_url"
                        maxlength="120"
                        show-word-limit
                        class="content-editor-width"
                      />
                    </el-form-item>
                  </div>
                  <el-form-item :label="$t('CMS.Content.LinkFlag')" prop="linkFlag">
                    <el-checkbox v-model="form.linkFlag" true-label="Y" false-label="N"></el-checkbox>
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.RedirectUrl')" v-if="form.linkFlag === 'Y'" prop="redirectUrl">
                    <el-input v-model="form.redirectUrl" placeholder="http(s)://" class="mb12" />
                    <el-dropdown @command="handleLinkTo">
                      <el-button type="primary">
                        {{ $t('CMS.ContentCore.InternalUrl') }}<i class="el-icon-arrow-down el-icon&#45;&#45;right"></i>
                      </el-button>
                      <el-dropdown-menu slot="dropdown">
                        <el-dropdown-item command="content">{{ $t('CMS.ContentCore.SelectContent') }}</el-dropdown-item>
                        <el-dropdown-item command="catalog">{{ $t('CMS.ContentCore.SelectCatalog') }}</el-dropdown-item>
                      </el-dropdown-menu>
                    </el-dropdown>
                  </el-form-item>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row v-if="htmlContentShow">
            <el-col class="pr10">
              <!--              <el-card shadow="always">-->
              <!--                <el-form-item :label="$t('CMS.Content.DownloadImage')" prop="downloadRemoteImage">-->
              <!--                  <el-switch v-model="form.downloadRemoteImage" active-value="Y" inactive-value="N" />-->
              <!--                  <span style="color: #909399;font-size:12px;"><i class="el-icon-info mr5 ml10"></i>{{-->
              <!--                    $t('CMS.Content.DownloadImageTip') }}</span>-->
              <!--                </el-form-item>-->
              <!--              </el-card>-->
              <el-card shadow="always" class="card-editor">
                <div class="content bg-purple-white">
                  <ueditor v-model="form.contentHtml" :height="800"></ueditor>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row v-if="xmodelVisible" class="mb10">
            <el-col class="pr10">
              <el-card shadow="always" class="card-exmodel">
                <cms-exmodel-editor
                  ref="EXModelEditor"
                  :xmodel="form.catalogConfigProps.ContentExtendModel"
                  type="content"
                  :id="form.contentId"
                >
                </cms-exmodel-editor>
              </el-card>
            </el-col>
          </el-row>

          <el-row v-if="this.form.linkFlag !== 'Y' && this.contentType === 'article'">
            <el-col class="pr10">
              <!--              <el-card shadow="always">-->
              <!--                <el-form-item :label="$t('CMS.Content.DownloadImage')" prop="downloadRemoteImage">-->
              <!--                  <el-switch v-model="form.downloadRemoteImage" active-value="Y" inactive-value="N" />-->
              <!--                  <span style="color: #909399;font-size:12px;"><i class="el-icon-info mr5 ml10"></i>{{-->
              <!--                    $t('CMS.Content.DownloadImageTip') }}</span>-->
              <!--                </el-form-item>-->
              <!--              </el-card>-->
              <el-card shadow="always" class="card-editor">
                <div class="content bg-purple-white">
                  <ueditor v-model="form.contentHtml" :height="800"></ueditor>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row v-if="this.form.linkFlag !== 'Y' && this.contentType === 'image'">
            <el-col class="pr10">
              <cms-image-editor v-model="form.imageList" @choose="handleSetLogo"></cms-image-editor>
            </el-col>
          </el-row>

          <el-row v-if="this.form.linkFlag !== 'Y' && this.contentType === 'audio'">
            <el-col class="pr10">
              <cms-audio-editor
                v-model="form.audioList"
                :logo="form.logoSrc"
                @choose="handleSetLogo"
              ></cms-audio-editor>
            </el-col>
          </el-row>

          <el-row v-if="this.form.linkFlag !== 'Y' && this.contentType === 'video'">
            <el-col class="pr10">
              <cms-video-editor v-model="form.videoList" @choose="handleSetLogo"></cms-video-editor>
            </el-col>
          </el-row>
        </el-col>

        <el-col :span="8">
          <div class="bg-purple-white">
            <el-card shadow="always">
              <el-tabs v-model="activeName">
                <el-tab-pane label="作者附件" name="author">
                  <span slot="label" class="tab-pane-icon"><img src="@/assets/images/edit.png" /></span>

                  <el-form-item label="取首张图片为信息图片" label-width="200px">
                    <el-switch v-model="form.firstImage" active-value="Y" inactive-value="N"></el-switch>
                  </el-form-item>
                  <el-form-item label="录入人" prop="editor">
                    <el-input v-model="form.editor" placeholder="请选择录入人" style="width: 80%">
                      <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('editor')">
                      </el-button>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="来源" prop="source">
                    <el-input v-model="form.source" placeholder="输入或选择来源" style="width: 80%">
                      <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('source')">
                      </el-button>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="作者" prop="author">
                    <el-input v-model="form.author" placeholder="输入或选择作者" style="width: 80%">
                      <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('author')">
                      </el-button>
                    </el-input>
                  </el-form-item>
                  <el-divider content-position="left"></el-divider>
                  <el-form-item label="图片" prop="logo">
                    <el-input v-model="form.logo" placeholder="图片" readonly style="width: 80%">
                      <el-button slot="append" icon="el-icon-document-checked" @click="handleEdit('iamge')">
                      </el-button>
                    </el-input>
                    <img src="@/assets/images/preview.png" class="behind-img" @click="handlePreviewByAuthor('logo')" />
                  </el-form-item>
                  <el-form-item label="附件" prop="file">
                    <el-input v-model="form.file" placeholder="附件" readonly style="width: 80%">
                      <el-button slot="append" icon="el-icon-document-checked" @click="handleEdit('file')"> </el-button>
                    </el-input>
                    <img src="@/assets/images/download.png" class="behind-img" @click="handlePreviewByAuthor('file')" />
                  </el-form-item>
                  <el-form-item label="视频" prop="audio">
                    <el-input v-model="form.audio" placeholder="视频" readonly style="width: 80%">
                      <el-button slot="append" icon="el-icon-document-checked" @click="handleEdit('audio')">
                      </el-button>
                    </el-input>
                    <img src="@/assets/images/preview.png" class="behind-img" @click="handlePreviewByAuthor('audio')" />
                  </el-form-item>
                </el-tab-pane>

                <el-tab-pane label="关键词摘要" name="basic">
                  <span slot="label" class="tab-pane-icon"><img src="@/assets/images/abstract.png" /></span>
                  <!-- <el-form-item :label="$t('CMS.Content.Catalog')" prop="catalogId">
                    <el-button-group>
                      <el-button plain type="primary" style="width:152px;" disabled>{{ form.catalogName }}</el-button>
                      <el-button type="primary" icon="el-icon-edit" @click="handleCatalogChange"></el-button>
                    </el-button-group>
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.Logo')" prop="logo">
                    <cms-logo-view v-model="form.logo" :src="form.logoSrc" :width="210" :height="150"></cms-logo-view>
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.Author')" prop="author">
                    <el-input v-model="form.author" />
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.Editor')" prop="editor">
                    <el-input v-model="form.editor" />
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.Original')" prop="original">
                    <el-switch v-model="form.original" active-value="Y" inactive-value="N"></el-switch>
                  </el-form-item>
                  <el-form-item label="属性" prop="attributes">
                    <el-checkbox-group v-model="form.attributes">
                      <el-checkbox v-for="dict in dict.type.CMSContentAttribute" :label="dict.value" :key="dict.value">{{
                        dict.label }}</el-checkbox>
                    </el-checkbox-group>
                    <el-button>智能提取关键词及摘要</el-button>
                  </el-form-item> -->
                  <!-- <el-form-item label="关键词" prop="keywords">
                    <cms-tag-editor v-model="form.keywords"></cms-tag-editor>
                  </el-form-item> -->
                  <div class="mb12" style="padding-left: 100px">
                    <el-checkbox v-model="keywordButton" :disabled="true">关键词自动相关</el-checkbox>
                    <el-button class="ml20" :disabled="true">智能提取关键词及摘要</el-button>
                  </div>
                  <el-form-item label="关键词">
                    <el-input v-model="form.keyword" placeholder="输入或选择关键词">
                      <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('keyword')">
                      </el-button>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="摘要">
                    <el-input type="textarea" v-model="form.abstract" maxlength="500" :rows="10" show-word-limit />
                  </el-form-item>
                  <el-form-item label="备注">
                    <el-input type="textarea" v-model="form.remark" maxlength="80" :rows="8" show-word-limit />
                    <span style="color: red">备注信息请控制在80个字以内</span>
                  </el-form-item>
                  <!-- <el-form-item :label="$t('CMS.Content.Tags')" prop="tags">
                    <cms-tag-editor v-model="form.tags" :select="true"></cms-tag-editor>
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.Source')" prop="source">
                    <el-input v-model="form.source" />
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.SourceUrl')" prop="sourceUrl">
                    <el-input v-model="form.sourceUrl" placeholder="http(s)://" />
                  </el-form-item>
                  <el-divider></el-divider>


                  <el-form-item :label="$t('CMS.Content.StaticPath')">
                    <el-input v-model="form.staticPath" />
                  </el-form-item> -->
                  <!-- <el-form-item v-show="showTemplate" v-for="pp in publishPipeProps" :label="pp.pipeName"
                    :key="pp.pipeCode" :prop="'template_' + pp.value">
                    <el-input v-model="pp.props.template">
                      <el-button slot="append" icon="el-icon-folder-opened" @click="handleSelectTemplate(pp)"></el-button>
                    </el-input>
                  </el-form-item> -->
                  <!-- <el-divider></el-divider>
                  <el-form-item label="公开索引号" prop="publicIndex" v-if="form.informationDisclosureFlag !== 'N'">
                    <el-input v-model="form.publicIndex" :disabled="true" />
                  </el-form-item> -->
                </el-tab-pane>

                <el-tab-pane label="日期时间" name="date">
                  <span slot="label" class="tab-pane-icon"><img src="@/assets/images/date.png" /></span>
                  <el-form-item label="截止日期" prop="offlineDate">
                    <el-date-picker
                      v-model="form.offlineDate"
                      value-format="yyyy-MM-dd HH:mm:ss"
                      type="datetime"
                      :picker-options="pickerOptions"
                    />
                  </el-form-item>
                  <el-form-item label="创建时间" prop="createTime">
                    <el-date-picker
                      v-model="form.createTime"
                      value-format="yyyy-MM-dd HH:mm:ss"
                      type="datetime"
                      disabled
                    />
                  </el-form-item>
                  <el-form-item label="显示时间" prop="displayTimeType" style="width: 56%">
                    <el-select
                      style="width: 100%"
                      v-model="form.displayTimeType"
                      filterable
                      allow-create
                      default-first-option
                    >
                      <el-option v-for="item in dateOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item prop="displayTime" v-if="displayTimeShow">
                    <el-date-picker
                      v-model="form.displayTime"
                      value-format="yyyy-MM-dd HH:mm:ss"
                      type="datetime"
                      @change="displayTimeChange"
                    />
                  </el-form-item>
                  <el-form-item label="定时发布">
                    <el-switch v-model="form.timed_tasks" />
                  </el-form-item>
                  <el-form-item label="发布时间" prop="onlineDate" v-if="publishTimeShow">
                    <el-date-picker
                      v-model="form.onlineDate"
                      value-format="yyyy-MM-dd HH:mm:ss"
                      type="datetime"
                      @change="onlineDateChange"
                      :picker-options="pickerOptions"
                    />
                  </el-form-item>

                  <span style="color: red; margin-left: 20px" v-show="tipShow">（选择发布时间后，请开启定时发布）</span>
                </el-tab-pane>

                <el-tab-pane label="扩展" name="extend">
                  <span slot="label" class="tab-pane-icon"
                    ><img src="@/assets/images/extend.png" style="height: 40px"
                  /></span>
                  <!-- <el-divider content-position="left">{{ $t('CMS.Content.ExtendTemplate') }}</el-divider>
                  <el-form-item v-for="pp in publishPipeProps" :label="pp.pipeName" :key="pp.pipeCode + '_ex'"
                    :prop="'contentExTemplate_' + pp.value">
                    <el-input v-model="pp.props.contentExTemplate">
                      <el-button slot="append" icon="el-icon-folder-opened"
                        @click="handleSelectTemplate(pp, true)"></el-button>
                    </el-input>
                  </el-form-item> -->
                </el-tab-pane>
              </el-tabs>
            </el-card>
          </div>
        </el-col>
      </el-form>
    </el-row>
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
    <!-- 呈送关系信息话框 -->
    <el-dialog title="呈送关系" :visible.sync="sendInVisiable" width="25%" append-to-body style="margin-top: 20vh">
      待开发...
      <div slot="footer" class="dialog-footer">
        <el-button @click="sendInVisiable = !sendInVisiable">关闭</el-button>
      </div>
    </el-dialog>
    <!-- 选择录入人员-->
    <editor-dialog :open.sync="editorDialogVisible" @ok="handleEditorOk" @close="handleEditorClose"></editor-dialog>
    <!-- 来源的dialog -->
    <source-dialog :open.sync="sourceDialogVisible" @ok="handleSourceOk" @close="handleSourceClose"></source-dialog>
    <!-- 作者的dialog -->
    <author-dialog :open.sync="authorDialogVisible" @ok="handleAuthorOk" @close="handleAuthorClose"></author-dialog>
    <!-- 关键字的dialog -->
    <keyword-dialog
      :open.sync="keywordDialogVisible"
      @ok="handleKeywordOk"
      @close="handleKeywordClose"
    ></keyword-dialog>
    <!--    上传-->
    <cms-resource-dialog
      :open.sync="openResourceDialog"
      :rtype="uploadType"
      :upload-limit="1"
      @ok="handleResourceDialogOk"
    ></cms-resource-dialog>
    <!--    图片预览弹窗-->
    <el-dialog
      class="resource-dialog"
      title="图片预览"
      :visible.sync="open"
      width="1010px"
      :close-on-click-modal="false"
    >
      <div style="width: 100%; text-align: center">
        <img src="@/assets/images/list.png" />
      </div>
    </el-dialog>
  </div>
</template>
<script>
  import { getInitContentEditorData, addContent, saveContent, toPublishContent, publishContent, lockContent, unLockContent, moveContent, toSubmitApprove, checkRepeat } from "@/api/contentcore/content";

  import Sticky from '@/components/Sticky'
  // import CKEditor5 from '@/components/CKEditor5';
  import UEditor from '@/views/cms/components/UEditorPlus'
  import CMSProgress from '@/views/components/Progress';
  import CMSImageEditor from '@/views/cms/imageAlbum/editor';
  import CMSAudioEditor from '@/views/cms/media/audioEditor';
  import CMSVideoEditor from '@/views/cms/media/videoEditor';
  import CMSLogoView from '@/views/cms/components/LogoView';
  import CMSResourceDialog from "@/views/cms/contentcore/resourceDialog";
  import CMSCatalogSelector from "@/views/cms/contentcore/catalogSelector";
  import CMSContentSelector from "@/views/cms/contentcore/contentSelector";
  import CMSTemplateSelector from '@/views/cms/contentcore/templateSelector';
  import CMSEXModelEditor from '@/views/cms/components/EXModelEditor';
  import CMSTagEditor from '@/views/cms/components/TagEditor';

  import Treeselect from "@riophae/vue-treeselect";
  import "@riophae/vue-treeselect/dist/vue-treeselect.css";

  import editorDialog from '@/views/cms/contentcore/editorDialog'
  import sourceDialog from '@/views/cms/contentcore/sourceDialog'
  import authorDialog from '@/views/cms/contentcore/authorDialog'
  import keywordDialog from '@/views/cms/contentcore/keywordDialog'
  import { getUserProfile } from "@/api/system/user";


  export default {
    name: "CMSContentEditor",
    dicts: ['CMSContentAttribute', 'CMSContentStatus'],
    components: {
      Treeselect,
      Sticky,
      'ueditor': UEditor,
      'cms-template-selector': CMSTemplateSelector,
      'cms-progress': CMSProgress,
      "cms-image-editor": CMSImageEditor,
      "cms-audio-editor": CMSAudioEditor,
      "cms-video-editor": CMSVideoEditor,
      "cms-resource-dialog": CMSResourceDialog,
      "cms-logo-view": CMSLogoView,
      'cms-catalog-selector': CMSCatalogSelector,
      'cms-content-selector': CMSContentSelector,
      "cms-exmodel-editor": CMSEXModelEditor,
      "cms-tag-editor": CMSTagEditor,
      editorDialog,
      sourceDialog,
      authorDialog,
      keywordDialog
      // "ckeditor": CKEditor5
    },
    computed: {
      isLock() {
        return this.form.isLock === 'Y' && this.form.lockUser != '';
      },
      xmodelVisible() {
        return this.form.catalogConfigProps
          && this.form.catalogConfigProps.ContentExtendModel != null
          && this.form.catalogConfigProps.ContentExtendModel.length > 0;
      }
    },
    props: {
      editorParams: {
        type: Object,
        default: () => { }
      }
    },
    data() {
      return {
        open: false,
        dateOptions: [
          {
            label: '创建时间',
            value: 0
          },
          {
            label: '审核时间',
            value: 1
          },
          {
            label: '发布时间',
            value: 2
          },
          {
            label: '自定义',
            value: 3
          }
        ],
        imagePath: this.path,
        imageSrc: this.src,
        // 弹出框的显示
        openResourceDialog: false,
        editorDialogVisible: false,
        sourceDialogVisible: false,
        authorDialogVisible: false,
        keywordDialogVisible: false,
        keywordButton: false,
        displayTimeShow: false,
        publishTimeShow: false,
        onTimePublish: false,
        // 标题样式
        blod: false,
        italic: false,
        underline: false,
        fontColor: '',
        fontSize: '',
        sendInVisiable: false,
        fontSizeOptions: [
          {
            value: '10',
            label: '10px'
          }, {
            value: '11',
            label: '11px'
          }, {
            value: '12',
            label: '12px'
          }, {
            value: '14',
            label: '14px'
          }, {
            value: '16',
            label: '16px'
          }, {
            value: '18',
            label: '18px'
          }, {
            value: '20',
            label: '20px'
          }, {
            value: '24',
            label: '24px'
          }, {
            value: '36',
            label: '36px'
          }
        ],
        pickerOptions: {
          disabledDate(time) {
            return time.getTime() < Date.now() - 8.64e7;//如果没有后面的-8.64e7就是不可以选择今天的
          }
        },
        // 遮罩层
        loading: false,
        openProgress: false,
        progressTitle: "",
        taskId: "",
        showOtherTitle: false,
        activeName: "author",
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
          contentHtml: "",
          downloadRemoteImage: "Y",
          original: "N",
          publishPipe: [],
          imageList: [],
          tags: [],
          keywords: [],
          firstImage: 'N',
        },
        initDataStr: undefined, // 初始化数据jsonString
        publishPipeProps: [],
        rules: {
          title: [{ required: true, message: this.$t('CMS.Content.RuleTips.Title'), trigger: "blur" }]
        },
        openTemplateSelector: false, // 模板选择弹窗
        publishPipeActiveName: "",
        selectExTemplate: false,
        publishAfterSave: false,
        toPublishAfterSave: false,
        uploadType: 'image',
        tempTime: undefined,
        tipShow: false,
        htmlContentShow: false
        buttonShow1: false,
        buttonShow2: false,
        buttonShow3: false,
        editButtonShow: true
      };
    },
    created() {
      //firstImage button
      getUserProfile().then(response => {
        this.form.firstImage = response.data.user.firstImageFlag
      })
    },
    watch: {
      "form.displayTimeType"(val) {
        if (val == 3) {
          this.displayTimeShow = true
          this.initData();
          //  如果contentId不等于0，说明是来修改的
          // if (this.$route.query.approveId == 0 && this.$route.query.approveId ==) {
          //   this.buttonShow1 = true
          // } else {
          //   this.buttonShow1 = false
          // }

          // //  如果approveId不等于0，说明已经绑定流程定义了，需要显示待发布和发布
          // if (this.$route.query.approveId == 0) {
          //   this.buttonShow2 = true
          // } else {
          //   this.buttonShow2 = false
          // }

          // buttonShow1 提交审批 新增
          // buttonShow2 提交审批 修改
          // buttonShow3 待发布和发布
          // if (this.$route.query.approveId != 0) {
          //   if (this.$route.query.id != 0) {
          //     this.buttonShow2 = true
          //     this.buttonShow1 = false
          //     this.buttonShow3 = false
          //   } else {
          //     this.displayTimeShow = false
          //   }
          //   if (val == 2) {
          //     this.tipShow = true
          //   } else {
          //     this.tipShow = false
          //   }
          // },
          'form.timed_tasks'(val) {
            this.publishTimeShow = val
          },
          editorParams: {
            handler(newVal) {
              this.catalogId = newVal.catalogId || '0'
              this.contentId = newVal.contentId || '0'
              this.openEditorW = newVal.path == '/cms/content/editorW'
              this.contentType = newVal.contentType
              this.opType = !newVal.contentId || newVal.contentId == '0' ? 'ADD' : 'UPDATE'
              if (newVal.approveId == 0) {
                this.dateOptions = [
                  {
                    label: '创建时间',
                    value: 0
                  },
                  {
                    label: '发布时间',
                    value: 2
                  },
                  {
                    label: '自定义',
                    value: 3
                  }
                ]
              }
              if (newVal.copyType == 4) {
                this.htmlContentShow = true
              } else {
                this.htmlContentShow = false
              }
              this.initData();
            },
            immediate: true,
              deep: true
          }
        },
        methods: {
          handleChange(val) {
          },
          handleTabClick(tab, event) {
          },
          toggleOtherTitle() {
            this.showOtherTitle = !this.showOtherTitle;
          },
          onEditorReady(editor) {
            // 设置下编辑器最小高度
            editor.editing.view.change(writer => {
              writer.setStyle('min-height', '800px', editor.editing.view.document.getRoot());
            });
            // 图片上传
            editor.plugins.get('FileRepository').createUploadAdapter = (loader) => {
              return new ImageUploadAdapter(loader, process.env.VUE_APP_BASE_API + "/cms/resource/upload")
            }
          },
          initData() {
            this.loading = true;
            getInitContentEditorData(this.catalogId, this.contentType, this.contentId).then(response => {
              this.loading = false;
              response.data.attributes = response.data.attributes || [];
              response.data.tags = response.data.tags || [];
              response.data.keywords = response.data.keywords || [];
              this.form = response.data;
              this.catalogId = this.form.catalogId;
              this.contentId = this.form.contentId;
              this.contentType = this.form.contentType;
              this.publishPipeProps = this.form.publishPipeProps;
              this.showOtherTitle = 'Y' === this.form.subTitle || (this.form.quoteTitle && this.form.quoteTitle.length > 0)
                || (this.form.linkTitle && this.form.linkTitle.length > 0) || (this.form.linkUrl && this.form.linkUrl.length > 0);
              this.publishPipeProps.forEach(pp => {
                if (pp.props.template && pp.props.template.length > 0) {
                  this.showTemplate = true;
                }
              });
              this.form.timed_tasks = response.data.timed_tasks == '0' ? false : true
              //新增的时候默认创建时间
              if (!response.data.createTime) {
                this.$set(this.form, "createTime", this.parseTime(new Date().getTime()))
                this.$set(this.form, "onlineDate", this.parseTime(new Date().getTime()))
                this.$set(this.form, "displayTimeType", 0)
              }
              if (this.form.copyType == 4) {
                this.editButtonShow = false
              }
              this.initDataStr = JSON.stringify(this.form);
            });
          },
          // 自定义事件
          displayTimeChange(val) {
            this.form.displayTime = val
          },
          // 记录发布时间是否改动过
          onlineDateChange(val) {
            this.form.onlineDate = val
            this.tempTime = val
          },
          // 截取富文本img方法
          getImge(contentHtml) {
            var img = [];
            contentHtml.replace(/<img [^>]*src=['"]([^'"]+)[^>]*>/, function (match, capture) {
              img = capture
            });
            return img
          },
          // 预览方法
          handlePreviewByAuthor(str) {
            if (str === 'logo') {
              window.open("http://192.168.3.236:8080/preview/swikoon/resources/video/2023/06/02/424199430000709.mp4", "_blank")
            } else if (str === 'audio') {
              window.open("http://192.168.3.236:8080/preview/swikoon/resources/video/2023/06/02/424199430000709.mp4", "_blank")
            } else {
              window.open("http://192.168.3.236:8080/preview/swikoon/resources/file/2023/12/04/489533767577669.xlsx", "_blank")
            }
          },
          handleEdit(type) {
            if (type == 'image') {
              this.uploadType = 'image'
            }
            if (type == 'file') {
              this.uploadType = 'file'
            }
            if (type == 'audio') {
              this.uploadType = 'audio'
            }
            this.openResourceDialog = true;
          },
          handleResourceDialogOk(results) {
            if (results && results.length > 0) {
              const r = results[0];
              this.imagePath = r.path;
              this.imageSrc = r.src;
            }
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
            if (type == 'keyword') {
              this.keywordDialogVisible = true
            }
          },
          // 录入人选择完毕
          handleEditorOk(selectedStaff) {
            if (selectedStaff.length > 0) {
              this.form.editor = selectedStaff[0].nickName
            }
            this.editorDialogVisible = false;
          },
          // 关闭录入人弹窗
          handleEditorClose() {
            this.editorDialogVisible = false;
          },
          // 来源选择完毕
          handleSourceOk(selectedSource) {
            if (selectedSource.length > 0) {
              this.form.source = selectedSource[0].dictValue
            }
            this.sourceDialogVisible = false;
          },
          // 关闭来源弹窗
          handleSourceClose() {
            this.sourceDialogVisible = false;
          },
          // 作者选择完毕
          handleAuthorOk(selectedAuthor) {
            if (selectedAuthor.length > 0) {
              this.form.author = selectedAuthor[0].dictValue
            }
            this.authorDialogVisible = false;
          },
          // 关闭作者弹窗
          handleAuthorClose() {
            this.authorDialogVisible = false;
          },
          // 关键字选择完毕
          handleKeywordOk(selectedKeyword) {
            if (selectedKeyword.length > 0) {
              this.form.keywords = selectedKeyword[0].dictValue
            }
            this.keywordDialogVisible = false;
          },
          // 关闭关键字弹窗
          handleKeywordClose() {
            this.keywordDialogVisible = false;
          },
          // 拼接标题样式
          joinHtml(title) {
            let titleHtml = '<span style="'
            if (this.blod) {
              titleHtml += 'font-weight: bold;'
            }
            if (this.italic) {
              titleHtml += 'font-style: italic;'
            }
            if (this.underline) {
              titleHtml += 'text-decoration: underline;'
            }
            if (this.fontSize) {
              titleHtml += 'font-size: ' + this.fontSize + ';'
            }
            if (this.fontColor) {
              titleHtml += 'color: ' + this.fontColor + ';'
            }
            return titleHtml = titleHtml + '">' + title + '</span>'
          },
          // 打开呈送关系弹窗
          openSendDialog() {
            this.sendInVisiable = true
          },
          // 检查标题是否重复
          checkRepeatTitle() {
            checkRepeat(this.form).then(response => {
              if (response.msg !== 'SUCCESS') {
                this.$modal.msgWarning(response.msg);
              } else {
                this.$modal.msgSuccess('标题未重复。');
              }
            });
          },

          toggleOtherTitle() {
            this.showOtherTitle = !this.showOtherTitle;
          },
          onEditorReady(editor) {
            // 设置下编辑器最小高度
            editor.editing.view.change(writer => {
              writer.setStyle('min-height', '800px', editor.editing.view.document.getRoot());
            });
            // 图片上传
            editor.plugins.get('FileRepository').createUploadAdapter = (loader) => {
              return new ImageUploadAdapter(loader, process.env.VUE_APP_BASE_API + "/cms/resource/upload")
            }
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
              a: date.getDay()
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
          isFormChanged() {
            return JSON.stringify(this.form) != this.initDataStr;
          },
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
            this.$emit('close')
          },
          handleClose() {
            if (this.isFormChanged()) {
              this.$confirm(this.$t('CMS.Content.CloseContentEditorTip'), this.$t('Common.SystemTip'), {
                confirmButtonText: this.$t('Common.Confirm'),
                cancelButtonText: this.$t('Common.Cancel'),
                type: "warning",
              }).then(function () {
                window.close();
              }).catch(function () { });
            } else {
              window.close();
            }
          },
          // 表单重置
          reset() {
            this.form = {};
            this.resetForm("form");
          },
          handleSelectTemplate(publishPipe, extend = false) {
            this.publishPipeActiveName = publishPipe.pipeCode;
            this.selectExTemplate = extend
            this.$nextTick(() => {
              this.openTemplateSelector = true;
            })
          },
          handleTemplateSelected(template) {
            this.publishPipeProps.map(pp => {
              if (pp.pipeCode == this.publishPipeActiveName) {
                if (this.selectExTemplate) {
                  pp.props.contentExTemplate = template;
                } else {
                  pp.props.template = template;
                }
              }
            });
            this.openTemplateSelector = false;
          },
          handleTemplateSelectorCancel() {
            this.openTemplateSelector = false;
          },
          handleSetLogo(path, src) {
            this.$set(this.form, "logoSrc", src);
            this.form.logo = path;
          },

          /** 提交 */
          handleSave() {
            this.$refs["form"].validate(valid => {
              if (valid) {
                // 拼接标题html标签
                this.form.titleHtml = this.joinHtml(this.form.title)
                // 截取首张图（未完成）
                // if (this.form.firstImage) {
                //   this.form.internalUrl = this.getImge(this.form.contentHtml)
                // }
                this.form.template = {};
                this.publishPipeProps.map(item => {
                  this.form.template[item.pipeCode] = item.props.template;
                });
                if (this.xmodelVisible) {
                  this.form.params = this.$refs.EXModelEditor.getDatas();
                }
                this.form.opType = this.opType;
                //选择创建时间，displayTime=创建时间
                if (this.form.displayTimeType == 0) {
                  this.form.displayTime = this.form.createTime
                }
                //选择发布时间，displayTime=创建时间
                if (this.form.displayTimeType == 2) {
                  this.form.displayTime = this.form.onlineDate
                }
                //选择发布时间，并且发布时间改动过，就以改动的时间为准
                if (this.form.displayTimeType == 2 && this.tempTime) {
                  this.form.displayTime = this.tempTime
                }

                if (this.opType == 'UPDATE') {
                  saveContent(this.form).then(response => {
                    this.taskId = response.data.taskId;
                    this.openProgress = true;
                    this.progressTitle = this.$t('CMS.Content.SaveProgressTitle')
                  });
                } else {
                  this.form.catalogId = this.catalogId;
                  this.form.contentType = this.contentType;
                  addContent(this.form).then(response => {
                    this.taskId = response.data.taskId;
                    this.openProgress = true;
                    this.progressTitle = this.$t('CMS.Content.SaveProgressTitle')
                  });
                }
              }
            });
          },
          //
          handleToPublish() {
            if (this.opType == 'ADD' || this.isFormChanged()) {
              this.handleSave();
              this.toPublishAfterSave = true;
              return;
            }
            this.doToPublishContent();
          },

          handlePublish() {
            if (this.opType == 'ADD' || this.isFormChanged()) {
              this.handleSave();
              this.toPublishAfterSave = true;
              return;
            }
            this.doToPublishContent();
          },


          doToPublishContent() {
            toPublishContent([this.form.contentId]).then(response => {
              this.$modal.msgSuccess(this.$t('CMS.ContentCore.ToPublishSuccess'));
            });
          },

          // 修改的提交
          handleFixed() {
            if (this.opType == 'ADD' || this.isFormChanged()) {

              this.handleSave();
              this.publishAfterSave = true;
              return;
            }
            this.doPublishContent();
          },

          // 新增的提交
          handleApprove() {
            if (this.opType == 'ADD' || this.isFormChanged()) {

              this.handleSave();
              this.publishAfterSave = true;
              return;
            }
            this.doPublishContent();
          },

          doPublishContent() {
            let data = [{
              contentId: this.form.contentId,
            }]
            toSubmitApprove(data).then(response => {
              this.$modal.msgSuccess('提交审批成功');
              // this.loadContentList();
            });
            // publishContent([ this.form.contentId ]).then(response => {
            //     this.$modal.msgSuccess(this.$t('CMS.ContentCore.PublishSuccess'));
            // });
          },

          handleProgressClose(result) {
            if (result.status == 'SUCCESS') {
              if (this.publishAfterSave) {
                this.publishAfterSave = false;
                this.doPublishContent();
              }
              if (this.toPublishAfterSave) {
                this.toPublishAfterSave = false;
                this.doToPublishContent();
              }
              this.$emit('ok')
              // if (this.opType == 'ADD') {
              //   if (this.openEditorW) {
              //     let routeData = this.$router.resolve({
              //       path: this.$route.path,
              //       query: { type: this.contentType, catalogId: this.catalogId, id: this.contentId },
              //     });
              //     window.open(routeData.href, '_self');
              //   } else {
              //     this.opType = 'UPDATE';
              //     this.$router.push({ path: "/cms/content/editor", query: { type: this.contentType, catalogId: this.catalogId, id: this.contentId } });
              //     this.initData();
              //   }
            } else {
              this.initDataStr = JSON.stringify(this.form);
            }
          },
          handlePreview() {
            let routeData = this.$router.resolve({
              path: "/cms/preview",
              query: { type: "content", dataId: this.form.contentId },
            });
            window.open(routeData.href, '_blank');
          },
          handleChangeLockState() {
            if (this.isLock) {
              unLockContent(this.form.contentId).then(response => {
                this.form.isLock = 'N';
                this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
              });
            } else {
              lockContent(this.form.contentId).then(response => {
                this.form.isLock = 'Y';
                this.form.lockUser = response.data;
                this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
              });
            }
          },
          handleCatalogChange() {
            this.openCatalogSelector = true;
            this.catalogSelectorFor = "change";
          },
          handleCatalogSelectorOk(catalogs) {
            if (this.catalogSelectorFor === 'change') {
              if (this.form.contentId && this.form.contentId != null) {
                // 编辑内容
                if (this.form.catalogId != catalogs[0].id) {
                  const data = {
                    contentIds: [this.form.contentId],
                    catalogId: catalogs[0].id
                  };
                  moveContent(data).then(response => {
                    if (response.code == 200) {
                      this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
                      this.form.catalogId = catalogs[0].id;
                      this.form.catalogName = catalogs[0].name;
                    }
                  });
                }
              } else {
                // 新建内容
                this.form.catalogId = catalogs[0].id;
                this.form.catalogName = catalogs[0].name;
              }
            } else if (this.catalogSelectorFor === 'linkflag') {
              if (catalogs && catalogs.length > 0) {
                this.form.redirectUrl = catalogs[0].props.internalUrl;
              }
            }
            this.openCatalogSelector = false;
          },
          handleCatalogSelectorClose() {
            this.openCatalogSelector = false;
          },
          handleLinkTo(type) {
            if (type === 'content') {
              this.openContentSelector = true;
            } else if (type === 'catalog') {
              this.openCatalogSelector = true;
              this.catalogSelectorFor = 'linkflag';
            }
          },
          handleContentSelectorOk(contents) {
            if (contents && contents.length > 0) {
              this.form.redirectUrl = contents[0].internalUrl;
              this.openContentSelector = false;
            } else {
              this.$modal.msgWarning(this.$t('Common.SelectFirst'));
            }
          },
          handleContentSelectorClose() {
            this.openContentSelector = false;
          }
        }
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

  .content-editor-container .card-editor {
    margin-top: 10px;
    min-height: 700px;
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

  .title-detial {
    width: 100%;
    position: absolute;
    z-index: 1000;
    background-color: #ffffff;
    margin-top: 15px;
    margin-left: -20px;
    padding-left: 20px;
  }

  .content-editor-width {
    width: 87.5%;
  }

  .tab-pane-icon {
    display: inline-block;
    width: 100px;
    text-align: center;
  }

  .behind-img {
    width: 24px;
    height: 24px;
    margin-left: 10px;
    margin-top: 6px;
  }
</style>
