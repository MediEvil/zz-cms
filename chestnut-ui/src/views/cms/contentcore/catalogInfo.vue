<template>
  <div class="catalog-info-container">
    <el-row :gutter="10" class="mb12 btn-row ceiling">
      <el-col :span="1.5">
        <el-button
          plain
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="!this.catalogId"
          v-hasPermi="[$p('Catalog:Edit:{0}', [catalogId])]"
          @click="handleUpdate"
          >{{ $t('Common.Save') }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button plain type="primary" size="mini" :disabled="!this.catalogId" @click="handlePreview">
          <svg-icon icon-class="eye-open" class="mr5"></svg-icon>
          {{ $t('CMS.ContentCore.Preview') }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-dropdown>
          <el-button
            plain
            size="mini"
            type="primary"
            icon="el-icon-s-promotion"
            :disabled="!this.catalogId"
            v-hasPermi="[$p('Catalog:Publish:{0}', [catalogId])]"
            @click="handlePublish(-1)"
          >
            {{ $t('CMS.ContentCore.Publish') }}<i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>
          <el-dropdown-menu
            slot="dropdown"
            :key="'btn-publish2-' + catalogId"
            v-hasPermi="[$p('Catalog:Publish:{0}', [catalogId])]"
          >
            <el-dropdown-item
              v-for="dict in dict.type.CMSContentStatus"
              :key="dict.value"
              icon="el-icon-s-promotion"
              @click.native="handlePublish(dict.value)"
              >{{ dict.label }}{{ $t('CMS.Catalog.Content') }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </el-col>
      <el-col :span="1.5">
        <el-button
          plain
          type="warning"
          :icon="catalogVisible ? 'el-icon-circle-close' : 'el-icon-circle-check'"
          size="mini"
          :disabled="!this.catalogId"
          v-hasPermi="[$p('Catalog:ShowHide:{0}', [catalogId])]"
          @click="handleChangeVisible"
          >{{ catalogVisible ? $t('Common.Hide') : $t('Common.Show') }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-rank"
          size="mini"
          plain
          :disabled="!this.catalogId"
          v-hasPermi="[$p('Catalog:Move:{0}', [catalogId])]"
          @click="handleMoveCatalog"
          >{{ $t('Common.Move') }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-popover
          width="226"
          :disabled="!this.catalogId"
          v-hasPermi="[$p('Catalog:Sort:{0}', [catalogId])]"
          v-model="showSortPop"
        >
          <el-input-number v-model="sortValue" size="small" style="width: 200px" />
          <div style="color: #909399; font-size: 12px; line-height: 30px">
            <i class="el-icon-info mr5"></i>{{ $t('CMS.Catalog.SortTip') }}
          </div>
          <div style="text-align: right; margin-top: 5px">
            <el-button size="mini" type="text" @click="handleSortCatalogCancel">{{ $t('Common.Cancel') }}</el-button>
            <el-button type="primary" size="mini" @click="handleSortCatalog">{{ $t('Common.Confirm') }}</el-button>
          </div>
          <el-button slot="reference" size="mini" plain type="primary" icon="el-icon-sort"
            >{{ $t('Common.Sort') }}
          </el-button>
        </el-popover>
      </el-col>
      <el-col :span="1.5">
        <el-popconfirm :title="$t('CMS.Catalog.DeleteTip')" @confirm="handleDelete">
          <el-button
            type="danger"
            icon="el-icon-delete"
            size="mini"
            plain
            :disabled="!this.catalogId"
            v-hasPermi="[$p('Catalog:Delete:{0}', [catalogId])]"
            slot="reference"
            >{{ $t('Common.Delete') }}
          </el-button>
        </el-popconfirm>
      </el-col>

      <el-col :span="1.5">
        <el-button plain type="primary" size="mini" @click="handleShare(0)" icon="el-icon-share">共享</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button plain type="primary" size="mini" @click="handleShare(1)" icon="el-icon-finished">接受</el-button>
      </el-col>
    </el-row>
    <!-- :disabled="!this.catalogId" -->
    <el-form
      ref="form_info"
      v-loading="loading"
      :model="form_info"
      :rules="rules"
      label-width="165px"
      style="margin-top: 42px"
    >
      <el-card shadow="hover">
        <div slot="header" class="clearfix">
          <span>{{ $t('CMS.Catalog.Basic') }}</span>
        </div>
        <el-form-item :label="$t('CMS.Catalog.CatalogId')" prop="catalogId">
          <span class="span_catalogid" v-if="form_info.catalogId != undefined">{{ form_info.catalogId }}</span>
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.Name')" prop="name">
          <el-input v-model="form_info.name" />
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.Alias')" prop="alias">
          <el-input v-model="form_info.alias" />
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.Path')" prop="path">
          <el-input v-model="form_info.path" />
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.CatalogType')" prop="catalogType">
          <el-select v-model="form_info.catalogType" :placeholder="$t('CMS.Catalog.CatalogType')">
            <el-option v-for="ct in catalogTypeOptions" :key="ct.id" :label="ct.name" :value="ct.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.RedirectUrl')" v-if="form_info.catalogType === 'link'" prop="redirectUrl">
          <el-input v-model="form_info.redirectUrl" placeholder="http(s)://">
            <el-dropdown slot="append" @command="handleLinkTo">
              <el-button>
                {{ $t('CMS.ContentCore.InternalUrl') }}<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="content">{{ $t('CMS.ContentCore.SelectContent') }}</el-dropdown-item>
                <el-dropdown-item command="catalog">{{ $t('CMS.ContentCore.SelectCatalog') }}</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </el-input>
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.Desc')" prop="description">
          <el-input v-model="form_info.description" type="textarea" maxlength="100" />
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.StaticFlag')" prop="staticFlag">
          <el-switch
            v-model="form_info.staticFlag"
            :active-text="$t('Common.Yes')"
            :inactive-text="$t('Common.No')"
            active-value="Y"
            inactive-value="N"
          >
          </el-switch>
        </el-form-item>
        <el-form-item :label="$t('CMS.Catalog.Logo')" prop="logo">
          <cms-logo-view v-model="form_info.logo" :src="form_info.logoSrc" :height="150"></cms-logo-view>
        </el-form-item>

        <!-- <el-form-item label="流程名称">
          <el-input v-model="form_info.approveName" @focus="handleFocus()" clearable @clear="handleClear()" />
        </el-form-item> -->
      </el-card>
      <!--      todo: delete it-->
      <el-dialog title="流程名称" :visible.sync="openProcessSearch" width="60%" append-to-body style="margin-top: 10vh">
        <processSearch ref="processSearch" @changeParent="changeList"></processSearch>
        <div slot="footer" class="dialog-footer">
          <el-button @click="openProcessSearch = false">取 消</el-button>
        </div>
      </el-dialog>

      <el-card class="box-card">
        <div slot="header" class="clearfix">
          <span>信息公开</span>
        </div>
        <el-form-item label="信息公开栏目">
          <el-radio v-model="form_info.informationDisclosureFlag" label="N">否</el-radio>
          <el-radio v-model="form_info.informationDisclosureFlag" label="Y">是</el-radio>
        </el-form-item>

        <template v-if="indexRule">
          <div class="flex">
            <div style="width: 155px; text-align: right; margin-right: 10px">
              <el-tooltip :content="tipText" placement="top">
                <i class="el-icon-warning"></i>
              </el-tooltip>
              索引号规则
            </div>
            <el-radio v-model="form_info.indexCode" :label="0">国标</el-radio>
            <el-radio v-model="form_info.indexCode" :label="1">其他</el-radio>
          </div>

          <el-form-item label="组配分类">
            <el-input v-model="form_info.disclosureGroupClassName" placeholder="输入或选择" style="width: 60%">
              <el-button slot="append" icon="el-icon-document-checked" @click="openDisclosureDialog('group')">
              </el-button>
            </el-input>
          </el-form-item>

          <el-form-item label="默认组配跳转">
            <el-switch
              v-model="form_info.disclosureGroupJumpFlag"
              active-color="#13ce66"
              active-value="Y"
              inactive-value="N"
            ></el-switch>
          </el-form-item>

          <el-form-item label="信息公开属性字段">
            <el-checkbox @change="fivePublicFlagChange" v-model="informationDisclosureFivePublicFlag"
              >是否开启五公开分类</el-checkbox
            >
            <el-checkbox @change="projectFlagChange" v-model="informationDisclosureProjectFlag"
              >是否开启项目公开分类</el-checkbox
            >
            <el-checkbox @change="validityFlagChange" v-model="informationDisclosureValidityFlag"
              >是否开启有效性</el-checkbox
            >
            <el-checkbox @change="standardCodeFlag" v-model="informationDisclosureStandardCodeFlag"
              >是否开启规范性文件登记号</el-checkbox
            >
          </el-form-item>

          <el-form-item label="节点绑定">
            <el-input v-model="form_info.disclosureNodeName" placeholder="输入或选择" style="width: 60%">
              <el-button slot="append" icon="el-icon-document-checked" @click="openDisclosureDialog('node')">
              </el-button>
            </el-input>
          </el-form-item>
        </template>
      </el-card>

      <!-- 流程设置-->
      <el-card class="box-card">
        <div slot="header" class="clearfix">
          <span>审核属性</span>
        </div>
        <el-form-item label="是否设置流程" prop="approveFlag">
          <el-switch
            v-model="form_info.approveFlag"
            active-text="是"
            inactive-text="否"
            active-value="Y"
            inactive-value="N"
          >
          </el-switch>
        </el-form-item>
        <catalog-info-approve
          ref="approveChild"
          v-if="form_info.approveFlag == 'Y'"
          :id="form_info.approveDetail ? form_info.approveDetail.id : ''"
          :node-list="form_info.approveDetail ? form_info.approveDetail.nodeList : []"
          @approveNodeList="approveNodeList"
        ></catalog-info-approve>
      </el-card>

      <catalog-info-sync
        v-if="form_info.catalogId > 0"
        :form_info="form_info"
        :cid="catalogId"
        :approveName="form_info.approveName"
        :approveFlag="form_info.approveFlag"
      />

      <el-card shadow="hover">
        <div slot="header" class="clearfix">
          <span>{{ $t('CMS.Catalog.PublishPipeConf') }}</span>
        </div>
        <el-tabs v-model="publishPipeActiveName">
          <el-tab-pane
            v-for="pp in this.form_info.publishPipeDatas"
            :key="pp.pipeCode"
            :command="pp"
            :name="pp.pipeCode"
            :label="pp.pipeName"
          >
            <el-form-item :label="$t('CMS.Catalog.IndexTemplate')" prop="indexTemplate">
              <el-input v-model="pp.props.indexTemplate" style="width: 360px">
                <el-button slot="append" type="primary" @click="handleSelectTemplate('indexTemplate')"
                  >{{ $t('Common.Select') }}
                </el-button>
              </el-input>
            </el-form-item>
            <el-form-item :label="$t('CMS.Catalog.ListTemplate')" prop="listTemplate">
              <el-input v-model="pp.props.listTemplate" style="width: 360px">
                <el-button slot="append" type="primary" @click="handleSelectTemplate('listTemplate')"
                  >{{ $t('Common.Select') }}
                </el-button>
              </el-input>
              <el-button
                plain
                class="ml5"
                icon="el-icon-bottom-right"
                type="primary"
                @click="handleApplyToChildren('listTemplate')"
                >{{ $t('CMS.Catalog.ApplyToChildren') }}
              </el-button>
            </el-form-item>
            <el-form-item
              v-for="ct of contentTypes"
              :key="ct.id"
              :command="ct"
              :label="ct.name + $t('CMS.Catalog.DetailTemplate')"
              :prop="`detailTemplate_${ct.id}`"
            >
              <el-input v-model="pp.props[`detailTemplate_${ct.id}`]" style="width: 360px">
                <el-button slot="append" type="primary" @click="handleSelectTemplate(`detailTemplate_${ct.id}`)"
                  >{{ $t('Common.Select') }}
                </el-button>
              </el-input>
              <el-button
                class="ml5"
                icon="el-icon-bottom-right"
                type="primary"
                plain
                @click="handleApplyToChildren(`detailTemplate_${ct.id}`)"
                >{{ $t('CMS.Catalog.ApplyToChildren') }}
              </el-button>
            </el-form-item>
            <el-form-item :label="$t('CMS.Catalog.ContentExTemplate')" prop="contentExTemplate">
              <el-input v-model="pp.props.contentExTemplate" style="width: 360px">
                <el-button slot="append" type="primary" @click="handleSelectTemplate('contentExTemplate')"
                  >{{ $t('Common.Select') }}
                </el-button>
              </el-input>
              <el-button
                plain
                class="ml5"
                icon="el-icon-bottom-right"
                type="primary"
                @click="handleApplyToChildren('contentExTemplate')"
                >{{ $t('CMS.Catalog.ApplyToChildren') }}
              </el-button>
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
      </el-card>

      <el-card shadow="hover">
        <div slot="header" class="clearfix">
          <span>{{ $t('CMS.ContentCore.SEOConfig') }}</span>
        </div>
        <el-form-item :label="$t('CMS.ContentCore.SEOTitle')" prop="seoTitle">
          <el-input v-model="form_info.seoTitle" />
        </el-form-item>
        <el-form-item :label="$t('CMS.ContentCore.SEOKeyword')" prop="seoKeywords">
          <el-input v-model="form_info.seoKeywords" />
        </el-form-item>
        <el-form-item :label="$t('CMS.ContentCore.SEODescription')" prop="seoDescription">
          <el-input v-model="form_info.seoDescription" type="textarea" :maxlength="100" />
        </el-form-item>
      </el-card>

      <el-card v-if="showEXModel" shadow="hover">
        <div slot="header" class="clearfix">
          <span>{{ $t('CMS.Catalog.ExModelProps') }}</span>
        </div>

        <cms-exmodel-editor
          ref="EXModelEditor"
          :xmodel="form_info.configProps.CatalogExtendModel"
          type="catalog"
          :id="form_info.catalogId"
        >
        </cms-exmodel-editor>
      </el-card>
    </el-form>

    <el-dialog
      :title="$t('CMS.Catalog.PublishDialogTitle')"
      :visible.sync="publishDialogVisible"
      width="500px"
      class="publish-dialog"
    >
      <div>
        <p>{{ $t('Common.Tips') }}</p>
        <p>{{ $t('CMS.Catalog.PublishTips') }}</p>
        <el-checkbox v-model="publishChild">{{ $t('CMS.Catalog.ContainsChildren') }}</el-checkbox>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="publishDialogVisible = false">{{ $t('Common.Cancel') }}</el-button>
        <el-button type="primary" @click="handleDoPublish">{{ $t('Common.Confirm') }}</el-button>
      </span>
    </el-dialog>

    <!-- 模板选择组件 -->
    <cms-template-selector
      :open="openTemplateSelector"
      :publishPipeCode="publishPipeActiveName"
      @ok="handleTemplateSelected"
      @cancel="handleTemplateSelectorCancel"
    />
    <!-- 栏目选择组件 -->
    <cms-catalog-selector
      :open="openCatalogSelector"
      :showRootNode="showCatalogSelectorRootNode"
      @ok="handleCatalogSelectorOk"
      @close="handleCatalogSelectorClose"
    ></cms-catalog-selector>
    <!-- 内容选择组件 -->
    <cms-content-selector
      :open="openContentSelector"
      @ok="handleContentSelectorOk"
      @close="handleContentSelectorClose"
    ></cms-content-selector>
    <!-- 进度条 -->
    <cms-progress
      :title="progressTitle"
      :open.sync="openProgress"
      :taskId="taskId"
      @close="handleCloseProgress"
    ></cms-progress>
    <!-- 分享弹框 -->
    <share-dialog
      ref="shareDialog"
      :open="openShareDialog"
      :cid="catalogId"
      @ok="handleShareDialogOk"
      @close="handleShareDialogClose"
    ></share-dialog>
    <!-- 信息公开tree选择 -->
    <catalog-disclosure-dialog ref="disclosureDialog" @ok="handleDisclosureDialogOk"></catalog-disclosure-dialog>
  </div>
</template>
<script>
  import * as catalogApi from '@/api/contentcore/catalog'
  import CMSCatalogSelector from '@/views/cms/contentcore/catalogSelector'
  import CMSContentSelector from '@/views/cms/contentcore/contentSelector'
  import CMSTemplateSelector from '@/views/cms/contentcore/templateSelector'
  import CMSProgress from '@/views/components/Progress'
  import CMSLogoView from '@/views/cms/components/LogoView'
  import CMSEXModelEditor from '@/views/cms/components/EXModelEditor'
  import processSearch from './processSearch'

  import shareDialog from '@/views/cms/contentcore/shareDialog'
  import catalogInfoSync from '@/views/cms/contentcore/catalogInfoSync'
  import catalogInfoApprove from './catalogInfoApprove'

  import catalogDisclosureDialog from '@/views/cms/contentcore/catalogDisclosureDialog'

  export default {
    name: 'CMSCatalogInfo',
    components: {
      'cms-exmodel-editor': CMSEXModelEditor,
      'cms-template-selector': CMSTemplateSelector,
      'cms-catalog-selector': CMSCatalogSelector,
      'cms-content-selector': CMSContentSelector,
      'cms-progress': CMSProgress,
      'cms-logo-view': CMSLogoView,
      processSearch,
      shareDialog,
      catalogInfoSync,
      catalogInfoApprove,
      catalogDisclosureDialog,
    },
    dicts: ['CMSStaticSuffix', 'CMSContentStatus'],
    props: {
      cid: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    computed: {
      showEXModel() {
        return (
          this.form_info.configProps &&
          this.form_info.configProps.CatalogExtendModel != null &&
          this.form_info.configProps.CatalogExtendModel.length > 0
        )
      },
      catalogVisible() {
        return this.form_info.visibleFlag == 'Y'
      },
    },
    data() {
      return {
        shareAllowClick: false,
        acceptAllowClick: false,
        openShareDialog: false,
        // 遮罩层
        openProcessSearch: false,
        openSyncDialog: false,
        loading: false,
        activeName: 'basicInfo',
        openCatalogSelector: false,
        catalogSelectorFor: undefined,
        showCatalogSelectorRootNode: false,
        openContentSelector: false,
        openTemplateSelector: false, // 是否显示模板选择弹窗
        propKey: '', // 选择模板时记录变更的模板对应属性Key
        openProgress: false, // 是否显示任务进度条
        progressTitle: '',
        progressType: '',
        taskId: '', // 任务ID
        // 发布选项弹窗
        publishDialogVisible: false,
        publishChild: false,
        publishStatus: -1,
        publishPipeActiveName: '', // 当前选中的发布通道Tab
        catalogId: this.cid,
        showSortPop: false,
        sortValue: 0,
        // 栏目信息表单
        form_info: {
          siteId: '',
          approveName: undefined,
          approveId: undefined,
        },
        indexRule: true,
        catalogTypeOptions: [],
        publishPipes: [], // 栏目发布通道数据
        // 表单校验
        rules: {
          name: [
            {
              required: true,
              message: this.$t('CMS.Catalog.RuleTips.Name'),
              trigger: 'blur',
            },
          ],
          alias: [
            {
              required: true,
              pattern: '^[A-Za-z0-9_]+$',
              message: this.$t('CMS.Catalog.RuleTips.Alias'),
              trigger: 'blur',
            },
          ],
          path: [
            {
              required: true,
              pattern: '^[A-Za-z0-9_\/]+$',
              message: this.$t('CMS.Catalog.RuleTips.Path'),
              trigger: 'blur',
            },
          ],
          catalogType: [
            {
              required: true,
              message: this.$t('CMS.Catalog.RuleTips.CatalogType'),
              trigger: 'blur',
            },
          ],
        },
        informationDisclosureFivePublicFlag: false,
        informationDisclosureProjectFlag: false,
        informationDisclosureValidityFlag: false,
        informationDisclosureStandardCodeFlag: false,
        tipText: '选择节点之后会在栏目链接地址加上参数:vc xxgkarea栏目绑定节点编码',
      }
    },
    created() {
      this.loadCatalogTypes()
      this.loadContentTypes()
      this.loadCatalogInfo()
    },
    watch: {
      cid(newVal) {
        this.catalogId = newVal
      },
      catalogId(newVal) {
        if (newVal && newVal > 0) {
          this.loadCatalogInfo()
        } else {
          this.form_info = { siteId: '' }
        }
      },
      'form_info.informationDisclosureFlag': function (val) {
        if (val == 'Y') {
          this.indexRule = true
          this.$set(this.form_info, 'indexCode', 0)
          this.$set(this.form_info, 'informationDisclosureValidityFlag', 'N')
        } else {
          this.indexRule = false
          this.informationDisclosureValidityFlag = false
          delete this.form_info.indexCode
          delete this.form_info.informationDisclosureValidityFlag
        }
      },
    },
    methods: {
      fivePublicFlagChange(val) {
        this.form_info.informationDisclosureFivePublicFlag = val ? 'Y' : 'N'
      },
      projectFlagChange(val) {
        this.form_info.informationDisclosureProjectFlag = val ? 'Y' : 'N'
      },
      validityFlagChange(val) {
        this.form_info.informationDisclosureValidityFlag = val ? 'Y' : 'N'
      },
      standardCodeFlag(val) {
        this.form_info.informationDisclosureStandardCodeFlag = val ? 'Y' : 'N'
      },
      openDisclosureDialog(type) {
        this.$refs.disclosureDialog.open(type)
      },
      handleDisclosureDialogOk(data, type) {
        if (type == 'group') {
          this.$set(this.form_info, 'disclosureGroupClassId', data.id)
          this.$set(this.form_info, 'disclosureGroupClassName', data.label)
        }
        if (type == 'node') {
          this.$set(this.form_info, 'disclosureNodeId', data.id)
          this.$set(this.form_info, 'disclosureNodeName', data.label)
        }
      },
      // 按流程提交接口要求整理流程数据
      approveNodeList(val, approveId) {
        val.forEach(item => {
          item.nodeId = item.id
          if (item.objectList) {
            item.approveNodeObjectDTOList = item.objectList
          }
        })
        this.form_info.approveDetail = val
        this.form_info.approveId = approveId
      },
      handleFocus() {
        this.openProcessSearch = true
        this.$nextTick(() => {
          this.$refs['processSearch'].getList()
        })
      },
      handleClear() {
        this.$set(this.form_info, this.form_info.approveName, undefined)
        delete this.form_info.approveId
      },
      changeList(childData) {
        this.openProcessSearch = false
        this.form_info.approveId = childData.id
        this.form_info.approveName = childData.name
      },
      loadContentTypes() {
        catalogApi.getContentTypes().then(response => {
          this.contentTypes = response.data
        })
      },
      loadCatalogTypes() {
        catalogApi.getCatalogTypes().then(response => {
          this.catalogTypeOptions = response.data
        })
      },
      loadCatalogInfo() {
        if (!this.catalogId) {
          // this.$modal.msgError(this.$t('CMS.Catalog.SelectCatalogFirst'));
          return
        }
        this.loading = true
        catalogApi.getCatalogData(this.catalogId).then(response => {
          this.form_info = response.data
          if (this.form_info.publishPipeDatas.length > 0) {
            this.publishPipeActiveName = this.form_info.publishPipeDatas[0].pipeCode
          }
          if (this.form_info.informationDisclosureFlag == 'Y') {
            this.informationDisclosureFivePublicFlag =
              this.form_info.informationDisclosureFivePublicFlag == 'Y' ? true : false
            this.informationDisclosureProjectFlag =
              this.form_info.informationDisclosureProjectFlag == 'Y' ? true : false
            this.informationDisclosureValidityFlag =
              this.form_info.informationDisclosureValidityFlag == 'Y' ? true : false
            this.informationDisclosureStandardCodeFlag =
              this.form_info.informationDisclosureStandardCodeFlag == 'Y' ? true : false
          }

          this.loading = false
        })
      },
      handleUpdate() {
        let appeoveChildValid = true
        if (this.form_info.approveFlag == 'Y') {
          appeoveChildValid = this.$refs['approveChild'].validate()
        }
        this.$refs['form_info'].validate(valid => {
          if (valid && appeoveChildValid) {
            if (this.showEXModel) {
              this.form_info.params = this.$refs.EXModelEditor.getDatas()
            }
            catalogApi.updateCatalog(this.form_info).then(response => {
              this.$modal.msgSuccess(this.$t('Common.SaveSuccess'))
              this.$emit('update', response.data)
            })
          }
        })
      },
      handleChangeVisible() {
        const visible = this.form_info.visibleFlag == 'Y' ? 'N' : 'Y'
        catalogApi.changeVisible(this.form_info.catalogId, visible).then(response => {
          this.$modal.msgSuccess(response.msg)
          this.form_info.visibleFlag = visible
        })
      },
      handleShare(type) {
        this.openShareDialog = true
        this.$refs.shareDialog.initTranferData(type)
      },
      handleShareDialogOk() {
        this.openShareDialog = false
      },
      handleShareDialogClose() {
        this.openShareDialog = false
      },
      handlePreview() {
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'catalog', dataId: this.form_info.catalogId },
        })
        window.open(routeData.href, '_blank')
      },
      handlePublish(publishStatus) {
        this.publishStatus = publishStatus
        this.publishDialogVisible = true
      },
      handleDoPublish() {
        const data = {
          catalogId: this.form_info.catalogId,
          publishDetail: this.publishStatus != -1,
          publishStatus: this.publishStatus,
          publishChild: this.publishChild,
        }
        this.publishDialogVisible = false
        this.publishChild = false
        catalogApi.publishCatalog(data).then(response => {
          this.taskId = response.data
          this.progressTitle = this.$t('CMS.Catalog.PublishProgressTitle')
          this.progressType = 'Publish'
          this.openProgress = true
        })
      },
      handleDelete() {
        if (!this.catalogId) {
          this.msgError(this.$t('CMS.Catalog.SelectCatalogFirst'))
          retrun
        }
        catalogApi.delCatalog(this.catalogId).then(response => {
          if (response.data && response.data != '') {
            this.taskId = response.data
            this.progressTitle = this.$t('CMS.Catalog.DeleteProgressTitle')
            this.progressType = 'Delete'
            this.openProgress = true
          }
        })
      },
      handleMoveCatalog() {
        this.catalogSelectorFor = 'MoveCatalog'
        this.openCatalogSelector = true
        this.showCatalogSelectorRootNode = true
      },
      handleCloseProgress() {
        if (this.progressType == 'Delete' || this.progressType == 'Move') {
          this.resetForm('form_info')
          this.$emit('remove', this.catalogId)
        }
      },
      handleSelectTemplate(propKey) {
        this.propKey = propKey
        this.openTemplateSelector = true
      },
      handleTemplateSelected(template) {
        this.form_info.publishPipeDatas.map(item => {
          if (item.pipeCode == this.publishPipeActiveName) {
            item.props[this.propKey] = template
          }
        })
        this.openTemplateSelector = false
      },
      handleTemplateSelectorCancel() {
        this.openTemplateSelector = false
      },
      handleApplyToChildren(propKey) {
        const data = {
          catalogId: this.catalogId,
          publishPipeCode: this.publishPipeActiveName,
          publishPipePropKeys: [propKey],
        }
        catalogApi.applyPublishPipeToChildren(data).then(res => {
          this.$modal.msgSuccess(res.msg)
        })
      },
      handleLinkTo(type) {
        if (type === 'content') {
          this.openContentSelector = true
        } else if (type === 'catalog') {
          this.openCatalogSelector = true
          this.showCatalogSelectorRootNode = false
          this.catalogSelectorFor = ''
        }
      },
      handleCatalogSelectorOk(catalogs) {
        if (this.catalogSelectorFor == 'MoveCatalog') {
          let toCatalog = '0'
          if (catalogs && catalogs.length > 0) {
            toCatalog = catalogs[0].id
          }
          catalogApi.moveCatalog(this.catalogId, toCatalog).then(response => {
            if (response.data && response.data != '') {
              this.taskId = response.data
              this.progressTitle = this.$t('CMS.Catalog.MoveProgressTitle')
              this.progressType = 'Move'
              this.openProgress = true
            }
          })
        } else {
          if (catalogs && catalogs.length > 0) {
            this.form_info.redirectUrl = catalogs[0].props.internalUrl
          }
        }
        this.openCatalogSelector = false
        this.catalogSelectorFor = undefined
      },
      handleCatalogSelectorClose() {
        this.openCatalogSelector = false
      },
      handleContentSelectorOk(contents) {
        if (contents && contents.length > 0) {
          this.form_info.redirectUrl = contents[0].internalUrl
        }
        this.openContentSelector = false
      },
      handleContentSelectorClose() {
        this.openContentSelector = false
      },
      handleSortCatalog() {
        if (this.sortValue == 0) {
          this.$modal.msgWarning('排序值不能为0')
          return
        }
        let data = { catalogId: this.catalogId, sort: this.sortValue }
        catalogApi.sortCatalog(data).then(response => {
          this.$modal.msgSuccess(response.msg)
          this.showSortPop = false
          this.sortValue = 0
          this.$emit('update')
        })
      },
      handleSortCatalogCancel() {
        this.showSortPop = false
        this.sortValue = 0
      },
    },
  }
</script>
<style scoped lang="scss">
  .el-form-item {
    margin-bottom: 18px;
    width: 700px;
  }

  .catalog-info-container {
    .el-input,
    .el-select,
    .el-textarea {
      width: 330px;
    }
  }

  .el-card {
    margin-bottom: 10px;
  }

  .textArea {
    display: flex;
    align-items: flex-end;

    .button {
      justify-self: center;
      background: #eee;
      height: 30px;
      display: flex;
      justify-content: center;
      align-items: center;
    }
  }

  .textArea_item {
    width: 260px;
    height: 150px;
    border-radius: 5px;
    background: #fffefe;
    border: 1px solid #ccc;
  }

  .box-container {
    padding: 20px;
    border: 1px solid #ccc;
    position: relative;
    display: flex;
    margin-bottom: 30px;

    p {
      color: #6a6a6a;
    }
  }

  .box-title {
    position: absolute;
    top: -10px;
    background: #fff;
  }

  .el-dialog {
    .el-dialog__body {
      padding: 10px;
    }
  }

  .flex {
    display: flex;
    width: 500px;
    font-size: 14px;
    font-weight: 700;
    color: #606266;
    margin: 20px 20px 20px 0;
    align-items: center;
  }
  .ceiling {
    z-index: 999;
    position: fixed;
    top: 128px;
    background-color: #ffffff;
    height: 35px;
  }
</style>
