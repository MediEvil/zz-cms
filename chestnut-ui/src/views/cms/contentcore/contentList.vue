<template>
  <div class="cms-content-list">
    <div>
      <div class="mb12" v-show="showSearch">
        <el-form
          :model="queryParams"
          ref="queryForm"
          size="small"
          class="el-form-search"
          style="text-align: left"
          :inline="true"
          label-width="80px"
        >
          <div class="mb12">
            <el-form-item prop="title" label="关键字">
              <el-input
                v-model="queryParams.title"
                :placeholder="$t('CMS.Content.Placeholder.Title')"
                clearable
                style="width: 200px"
                @keyup.enter.native="handleQuery"
              />
            </el-form-item>
            <el-form-item prop="contentType" label="搜索范围">
              <el-select
                v-model="queryParams.contentType"
                :placeholder="$t('CMS.Content.ContentType')"
                clearable
                style="width: 125px"
              >
                <el-option v-for="ct in contentTypeOptions" :key="ct.id" :label="ct.name" :value="ct.id" />
              </el-select>
            </el-form-item>
            <!-- <el-form-item prop="contentType" label="信息分类">
              <el-select v-model="queryParams.contentType" :placeholder="$t('CMS.Content.ContentType')" clearable
                style="width: 125px">
                <el-option v-for="ct in contentTypeOptions" :key="ct.id" :label="ct.name" :value="ct.id" />
              </el-select>
            </el-form-item> -->
          </div>

          <div class="mb12">
            <el-form-item prop="status" label="审核状态">
              <el-select
                v-model="queryParams.status"
                :placeholder="$t('CMS.Content.Status')"
                clearable
                style="width: 110px"
              >
                <el-option
                  v-for="dict in dict.type.CMSContentStatus"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item prop="status" label="发布状态">
              <el-select
                v-model="queryParams.status"
                :placeholder="$t('CMS.Content.Status')"
                clearable
                style="width: 110px"
              >
                <el-option
                  v-for="dict in dict.type.CMSContentStatus"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </div>

          <div class="mb12">
            <el-form-item label="显示时间">
              <el-date-picker
                v-model="dateRange"
                style="width: 240px"
                value-format="yyyy-MM-dd"
                type="daterange"
                range-separator="-"
                :start-placeholder="$t('Common.BeginDate')"
                :end-placeholder="$t('Common.EndDate')"
              ></el-date-picker>
            </el-form-item>
          </div>

          <div class="mb12">
            <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
            <el-button icon="el-icon-back" size="mini" class="ml10" @click="showSearch = !showSearch">返回</el-button>
          </div>
        </el-form>
      </div>

      <div style="display: flex; justify-content: space-between; align-items: center" class="mb12">
        <div>
          <el-button type="primary" size="mini" @click="handleAdd" plain>{{ $t('Common.Add') }} </el-button>

          <el-button plain type="primary" size="mini" :disabled="multiple" @click="handleDelete">删除 </el-button>
          <!-- <el-row :gutter="10" class="mb12">-->
          <!--      <el-col :span="1.5">-->
          <!--&lt;!&ndash;        <el-popover placement="bottom-start" :width="350" trigger="click">&ndash;&gt;-->
          <!--&lt;!&ndash;          <el-row style="margin-bottom:20px;text-align:right;">&ndash;&gt;-->
          <!--&lt;!&ndash;            <el-radio-group v-model="addContentType">&ndash;&gt;-->
          <!--&lt;!&ndash;              <el-radio-button v-for="ct in contentTypeOptions" :key="ct.id" :label="ct.id">{{ ct.name&ndash;&gt;-->
          <!--&lt;!&ndash;              }}</el-radio-button>&ndash;&gt;-->
          <!--&lt;!&ndash;            </el-radio-group>&ndash;&gt;-->
          <!--&lt;!&ndash;          </el-row>&ndash;&gt;-->
          <!--&lt;!&ndash;          <el-row style="text-align:right;">&ndash;&gt;-->
          <!--&lt;!&ndash;            <el-button plain type="primary" size="small" @click="handleAdd">{{ $t('Common.Confirm') }}</el-button>&ndash;&gt;-->
          <!--&lt;!&ndash;          </el-row>&ndash;&gt;-->
          <!--&lt;!&ndash;          <el-button type="primary" slot="reference" icon="el-icon-plus" size="mini" plain>{{ $t("Common.Add") }}<i&ndash;&gt;-->
          <!--&lt;!&ndash;              class="el-icon-arrow-down el-icon&#45;&#45;right"></i>&ndash;&gt;-->
          <!--&lt;!&ndash;          </el-button>&ndash;&gt;-->
          <!--&lt;!&ndash;        </el-popover>&ndash;&gt;-->
          <!--        <el-button type="primary" size="mini" @click="handleAdd"><i class="el-icon-plus"></i>新增</el-button>-->
          <!--      </el-col>-->
          <!--      <el-col :span="1.5">-->
          <!--        <el-button plain type="danger" icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete">{{-->
          <!--          $t("Common.Delete") }}-->
          <!--        </el-button>-->
          <!--      </el-col> -->

          <el-button plain type="primary" size="mini" :disabled="multiple" @click="handleApprove">申请 </el-button>

          <!-- <el-button plain type="primary" size="mini" :disabled="multiple"
            @click="handleToPublish">{{
              $t("CMS.ContentCore.ToPublish") }}
          </el-button>

          <el-button plain type="primary"  size="mini" :disabled="multiple"
            @click="handleApprove">提交审批
          </el-button> -->

          <el-button plain type="primary" size="mini" :disabled="multiple" @click="handlePublish"
            >{{ $t('CMS.ContentCore.Publish') }}
          </el-button>

          <el-button plain class="mr10" type="danger" size="mini" :disabled="multiple" @click="handleOffline"
            >撤稿
          </el-button>

          <!-- <el-button plain type="warning"  size="mini" :disabled="multiple"
            @click="handleOffline">{{
              $t("CMS.Content.Offline") }}
          </el-button>
          <el-button plain type="primary"  size="mini" :disabled="multiple"
            @click="handleCopy">{{ $t("Common.Copy") }}
          </el-button>
          <el-button plain type="primary"  size="mini" :disabled="multiple" @click="handleMove">{{
            $t("Common.Move") }}
          </el-button> -->

          <el-dropdown>
            <el-button plain size="mini" type="primary" :disabled="multiple" class="mr10">
              分享<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item>分享到微信</el-dropdown-item>
              <el-dropdown-item>分享到微博</el-dropdown-item>
              <el-dropdown-item>分享到微信及微博</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>

          <el-button plain class="mr10" type="primary" size="mini" :disabled="multiple">可见栏 </el-button>

          <el-dropdown>
            <el-button plain size="mini" type="primary">
              更多<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item :disabled="multiple">回收站</el-dropdown-item>
              <el-dropdown-item @click.native="handleImport">导入</el-dropdown-item>
              <el-dropdown-item @click.native="handleExport">导出</el-dropdown-item>
              <el-dropdown-item :disabled="multiple" @click.native="handleShare">呈送</el-dropdown-item>
              <el-dropdown-item @click.native="handleAccept">获取</el-dropdown-item>
              <el-dropdown-item :disabled="multiple">转移</el-dropdown-item>
              <el-dropdown-item :disabled="multiple" @click.native="handleSort">排序</el-dropdown-item>
              <el-dropdown-item :disabled="multiple">合并</el-dropdown-item>
              <el-dropdown-item :disabled="multiple">批量修改</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>

        <div v-show="!showSearch">
          <el-input
            v-model="queryParams.title"
            size="mini"
            placeholder="输入关键字"
            clearable
            style="width: 200px"
            @keyup.enter.native="handleQuery"
            class="mr10"
          />
          <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
          <el-button icon="el-icon-plus" size="mini" class="ml10" @click="showSearch = !showSearch">高级搜索</el-button>
        </div>
      </div>
    </div>

    <el-table
      v-loading="loading"
      ref="tableContentList"
      size="small"
      :data="contentList"
      :height="tableHeight"
      :max-height="tableMaxHeight"
      @row-click="handleRowClick"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" align="center" />

      <el-table-column width="30" align="center">
        <template slot-scope="scope">
          <div v-if="scope.row.copyType == 3" class="cite">引</div>
          <div v-if="scope.row.copyType == 4" class="link">链</div>
          <i v-if="scope.row.copyType < 3" class="el-icon-document article"></i>
        </template>
      </el-table-column>
      <el-table-column label="序号" width="130" align="center" prop="contentId" />
      <el-table-column label="预览" width="50" align="center" prop="contentType">
        <template slot-scope="scope">
          <el-button size="small" type="text" icon="el-icon-view" @click="handlePreview(scope.row)"></el-button>
        </template>
      </el-table-column>
      <el-table-column label="置顶" width="50" align="center" prop="topFlag">
        <template slot-scope="scope">
          <el-button size="small" type="text" icon="el-icon-upload2" @click="handleSetTop(scope.row)"></el-button>
        </template>
      </el-table-column>
      <el-table-column :label="$t('CMS.Content.Title')" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <el-link @click="handleEdit(scope.row)" :title="scope.row.title" class="link-type">
            {{ scope.row.title }}
          </el-link>
        </template>
      </el-table-column>

      <el-table-column label="显示时间" align="center" prop="displayTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="录入人" width="90" align="center" prop="contentType" />
      <el-table-column label="来源" width="110" align="center" prop="source" />
      <el-table-column label="审核" width="80" align="center" prop="approveStatus">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.approveStatus == 0" type="primary">审核中</el-tag>
          <el-tag v-if="scope.row.approveStatus == 1" type="success">通过</el-tag>
          <el-tag v-if="scope.row.approveStatus == 2" type="danger">未通过</el-tag>
          <el-tag v-if="scope.row.approveStatus == 3" type="warning">未申请</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核人" width="90" align="center" prop="approveBy " />
      <el-table-column label="审核时间" width="140" align="center" prop="approveTime" />
      <el-table-column label="发布" width="80" align="center" prop="status">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status == 0" type="info">未发布</el-tag>
          <!-- <el-tag v-if="scope.row.status == 20">待发布</el-tag> -->
          <el-tag v-if="scope.row.status == 30" type="success">已发布</el-tag>
          <el-tag v-if="scope.row.status == 40" type="danger">已撤稿</el-tag>
          <el-tag v-if="scope.row.status == 60" type="warning">已修改</el-tag>
          <!-- <el-tag v-if="scope.row.status == 70">待审批</el-tag>
          <el-tag v-if="scope.row.status == 90" type="danger">审批驳回</el-tag> -->
        </template>
      </el-table-column>
      <el-table-column label="图示" width="50" align="center" prop="contentType" />
      <el-table-column label="附件" width="50" align="center" prop="file" />
      <el-table-column label="痕迹" width="50" align="center" prop="contentType" />
      <el-table-column label="呈送" width="50" align="center" prop="contentType">
        <template slot-scope="scope">
          <div v-if="scope.row.submissionTrace" @click="handleRowShare(scope.row)" class="svg-style">
            <svg
              t="1704761882315"
              class="icon"
              viewBox="0 0 1024 1024"
              version="1.1"
              xmlns="http://www.w3.org/2000/svg"
              p-id="4224"
              width="20"
              height="20"
            >
              <path
                d="M933.376 573.696C873.408 513.664 423.68 64 423.68 64L64 64l0 359.744 509.632 509.632c0 0 59.968 59.968 119.872 0l239.872-239.808C933.376 693.568 993.344 633.6 933.376 573.696M303.808 303.872c-33.152 33.088-86.784 33.152-119.936 0-33.088-33.088-33.088-86.784 0-119.936 33.152-33.088 86.784-33.088 119.936 0C336.896 217.152 336.896 270.72 303.808 303.872"
                fill="#000000"
                p-id="4225"
              ></path>
            </svg>
          </div>
        </template>
      </el-table-column>

      <!-- <el-table-column label="分类" width="50" align="center" prop="contentType" /> -->
      <el-table-column label="备注" width="50" align="center" prop="remark" />

      <!-- <el-table-column :label="$t('Common.Operation')" align="center" width="220" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="small" type="text" icon="el-icon-s-promotion" @click="handlePublish(scope.row)">{{
            $t('CMS.ContentCore.Publish') }}</el-button>
          <el-button size="small" v-if="!approveButton" type="text" icon="el-icon-timer"
            @click="handleToPublish(scope.row)">{{
              $t('CMS.ContentCore.ToPublish') }}</el-button>
          <el-button size="small" v-if="approveButton" type="text" icon="el-icon-timer"
            @click="handleApprove(scope.row)">提交审批</el-button>
          <el-dropdown size="small">
            <el-link :underline="true" class="row-more-btn" icon="el-icon-more"></el-link>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item icon="el-icon-edit" @click.native="handleEdit(scope.row)"
                :disabled="(scope.row.status == 70)">{{
                  $t('Common.Edit')
                }}</el-dropdown-item>
              <el-dropdown-item icon="el-icon-delete" @click.native="handleDelete(scope.row)">{{ $t('Common.Delete')
              }}</el-dropdown-item>
              <el-dropdown-item icon="el-icon-sort" @click.native="">{{ $t('Common.Sort')
              }}</el-dropdown-item>
              <el-dropdown-item v-show="scope.row.topFlag <= 0" icon="el-icon-top"
               >{{ $t('CMS.Content.SetTop') }}</el-dropdown-item>
              <el-dropdown-item v-show="scope.row.topFlag > 0" icon="el-icon-bottom"
                @click.native="handleCancelTop(scope.row)">{{ $t('CMS.Content.CancelTop') }}</el-dropdown-item>
              <el-dropdown-item icon="el-icon-document-copy" @click.native="handleCopy(scope.row)">{{ $t('Common.Copy')
              }}</el-dropdown-item>
              <el-dropdown-item icon="el-icon-right" @click.native="handleMove(scope.row)">{{ $t('Common.Move')
              }}</el-dropdown-item>
              <el-dropdown-item icon="el-icon-download" @click.native="handleOffline(scope.row)">{{
                $t('CMS.Content.Offline') }}</el-dropdown-item>
              <el-dropdown-item icon="el-icon-search" @click.native="handleCreateIndex(scope.row)">{{
                $t('CMS.Content.GenIndex') }}</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </template>
      </el-table-column> -->
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="loadContentList"
    />

    <!-- 置顶时间设置弹窗 -->
    <el-dialog
      :title="$t('CMS.Content.SetTop')"
      width="400px"
      :visible.sync="topDialogVisible"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-form ref="top_form" label-width="100px" :model="topForm">
        <el-form-item :label="$t('CMS.Content.TopEndTime')" prop="topEndTime">
          <el-date-picker
            v-model="topForm.topEndTime"
            :picker-options="topEndTimePickerOptions"
            value-format="yyyy-MM-dd HH:mm:ss"
            type="datetime"
          >
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="handleTopDialogOk">{{ $t('Common.Confirm') }}</el-button>
        <el-button @click="this.topDialogVisible = false">{{ $t('Common.Cancel') }}</el-button>
      </div>
    </el-dialog>

    <!-- 用户导出对话框 -->
    <el-dialog title="信息导出" :visible.sync="exportDialogShow" width="700px" append-to-body>
      <exportDialog @close="closeExportDialog" :contentIds="selectedRows" :title="queryParams.title"></exportDialog>
    </el-dialog>

    <!-- 用户导入对话框 -->
    <el-dialog title="信息导入" :visible.sync="importDialogShow" width="700px" append-to-body>
      <importDialog @close="closeImportDialog"></importDialog>
    </el-dialog>

    <!-- 用户导入对话框 -->
    <el-dialog title="信息导入" :visible.sync="importDialogShow" width="700px" append-to-body>
      <importDialog @close="closeImportDialog"></importDialog>
    </el-dialog>

    <el-dialog title="信息呈送查看" :visible.sync="shareDialogVisible" width="400px" append-to-body>
      <span v-html="htmlContent"></span>
    </el-dialog>

    <!-- 栏目选择组件 -->
    <share-selector
      :open="openShareSelector"
      :type="shareType"
      :shareIds="share_ids"
      :cid="catalogId"
      @ok="handleShareSelectorOk"
      @close="handleShareSelectorClose"
    ></share-selector>
    <!-- 内容排序组件 -->
    <cms-content-sort
      :open="openContentSortDialog"
      :cid="catalogId"
      @ok="handleContentSortDialogOk"
      @close="handleContentSortDialogClose"
    ></cms-content-sort>
  </div>
</template>
<script>
  import { getUserPreference } from "@/api/system/user";
  import { getContentTypes } from "@/api/contentcore/catalog";
  import {
    getContentList, delContent, publishContent, createIndexes,
    copyContent, moveContent, setTopContent, cancelTopContent, sortContent,
    offlineContent, archiveContent, toPublishContent, addContentAttribute, removeContentAttribute, toSubmitApprove, submissionTrace
  } from "@/api/contentcore/content";
  import CMSCatalogSelector from "@/views/cms/contentcore/catalogSelector";
  import CMSContentSort from "@/views/cms/contentcore/contentSortDialog";
  import CMSProgress from '@/views/components/Progress';
  import shareSelector from "@/views/cms/contentcore/shareSelector";

  import exportDialog from "@/views/cms/contentcore/exportDialog";
  import importDialog from "@/views/cms/contentcore/importDialog";

  import contentEditor from "@/views/cms/contentcore/contentEditor";

  export default {
    name: "CMSContentList",
    components: {
      'cms-catalog-selector': CMSCatalogSelector,
      'cms-content-sort': CMSContentSort,
      'cms-progress': CMSProgress,
      'share-selector': shareSelector,
      exportDialog,
      importDialog,
      contentEditor
    },
    dicts: ['CMSContentStatus', 'CMSContentAttribute'],
    props: {
      cid: {
        type: String,
        default: undefined,
        required: false,
      }
    },
    data() {
      return {
        // 遮罩层
        loading: false,
        showSearch: false,
        contentTypeOptions: [],
        catalogId: this.$store.getters.catalogId,
        contentList: null,
        total: 0,
        tableHeight: 600, // 表格高度
        tableMaxHeight: 600, // 表格最大高度
        selectedRows: [], // 表格选中行
        single: true,
        multiple: true,
        dateRange: [],
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          title: undefined,
          contentType: undefined,
          status: undefined,
          catalogId: undefined,
          beginTime: undefined,
          endTime: undefined,
          sorts: '',
          contentIds: []
        },
        topDialogVisible: false,
        topForm: {
          topEndTime: undefined
        },
        topEndTimePickerOptions: {
          disabledDate(time) {
            return time.getTime() < Date.now() - 8.64e7;//如果没有后面的-8.64e7就是不可以选择今天的
          }
        },
        openProgress: false,
        taskId: "",
        addContentType: "",
        openCatalogSelector: false, // 栏目选择弹窗
        isCopy: false,
        openContentSortDialog: false, // 内容选择弹窗
        openEditorW: false,
        approveButton: false, // 判断提交和审批按钮的显示和隐藏,
        editButtonShow: false,
        openShareSelector: false,
        shareType: 0,
        share_ids: [],
        upload: {
          // 是否显示弹出层（用户导入）
          open: false,
          // 是否禁用上传
          isUploading: false,
          // 是否更新已经存在的用户数据
          updateSupport: 0,
          // 设置上传的请求头部
          headers: { Authorization: "Bearer " + getToken() },
          // 上传的地址
          url: process.env.VUE_APP_BASE_API + "/cms/content/importData"
        },
        radio: undefined,
        checkList: [],
        checkList2: true,
        exportShow: false,
        exportForm: {
          fileType: 3,
          pageSizeBegin: 1,
          pageSizeEnd: 10,
        },
        exportNumbers: true,
        editorDialogShow: false,
        editorParams: {}
        exportDialogShow: false,
        importDialogShow: false,
        shareDialogVisible: false,
        htmlContent: undefined,
      };
    },
    watch: {
      cid(newVal) {
        this.catalogId = newVal;
      },
      '$store.getters.catalogId'(newVal) {
        if (newVal && newVal > 0) {
          this.catalogId = newVal
          this.loadContentList();
        }
      },
    },
    created() {
      this.changeTableHeight();
      getContentTypes().then(response => {
        this.contentTypeOptions = response.data;
        this.addContentType = this.contentTypeOptions[0].id;
      });
      getUserPreference('OpenContentEditorW').then(response => {
        this.openEditorW = response.data == 'Y'
      })
    },
    methods: {
      loadContentList() {
        this.loading = true;
        this.queryParams.catalogId = this.catalogId;
        getContentList(this.queryParams).then(response => {
          this.contentList = response.data.rows;
          this.total = parseInt(response.data.total);
          this.loading = false;

          if (this.contentList.length > 0 && this.contentList[0].approveId !== undefined) {
            this.approveButton = true
          } else {
            this.approveButton = false
          }
        });
      },
      contentTypeFormat(row, column) {
        var hitValue = [];
        this.contentTypeOptions.forEach(ct => {
          if (ct.id == ('' + row.contentType)) {
            hitValue = ct.name;
            return;
          }
        });
        return hitValue;
      },
      handleSelectionChange(selection) {
        this.selectedRows = selection;
        this.single = selection.length != 1;
        this.multiple = !selection.length;
      },
      handleRowClick(currentRow) {
        // this.toggleAllCheckedRows();
        // this.$refs.tableContentList.toggleRowSelection(currentRow);
        // this.selectedRows = []
        // this.selectedRows.push(currentRow);
      },
      toggleAllCheckedRows() {
        this.selectedRows.forEach(row => {
          this.$refs.tableContentList.toggleRowSelection(row, false);
        });
        this.selectedRows = [];
      },
      handleQuery() {
        this.queryParams.page = 1;
        this.loadContentList();
      },
      resetQuery() {
        this.dateRange = [];
        this.resetForm("queryForm");
        this.handleQuery();
      },
      handleAdd() {
        if (!this.catalogId) {
          this.$modal.msgError(this.$t("CMS.Content.SelectCatalogFirst"));
          return;
        }
        // let id
        // if (this.contentList.length > 0 && this.contentList[0].approveId !== undefined) {
        //   id = this.contentList[0].approveId
        // } else {
        //   id = 0
        // }
        this.openEditor(this.catalogId, 0, 'article', 0);
      },
      handleEdit(row) {
        // if (row.copyType < 2) {
        this.openEditor(row.catalogId, row.contentId, row.contentType, row.approveId, row.copyType);
        // }
      },

      closeExportDialog() {
        this.exportDialogShow = false
      },

      closeImportDialog() {
        this.importDialogShow = false
        this.loadContentList();
      },

      handleImport() {
        this.importDialogShow = true;
      },
      handleExport() {
        this.exportDialogShow = true
      },

      handleShare(row) {
        this.share_ids = row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId);
        this.shareType = 0
        this.openShareSelector = true
      },
      handleShareSelectorOk() {
        this.openShareSelector = false
        this.loadContentList();
      },
      handleShareSelectorClose() {
        this.openShareSelector = false
      },
      editorDialogClose() {
        this.editorDialogShow = false
      },
      editorDialogOk() {
        this.editorDialogShow = false
        this.loadContentList();
      },
      handleRowShare(row) {
        let type = row.copyType == 0 ? 1 : 0
        submissionTrace({
          contentId: row.contentId,
          type: type
        }).then(res => {
          this.htmlContent = res.data
          this.shareDialogVisible = true
        })
      },
      handleAccept() {
        this.shareType = 1
        this.openShareSelector = true
      },
      openEditor(catalogId, contentId, contentType, approveId = 0, copyType = 0) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType
        }
        // if (this.openEditorW) {
        //   let routeData = this.$router.resolve({
        //     path: "/cms/content/editorW",
        //     query: { type: contentType, catalogId: catalogId, id: contentId, approveId: approveId },
        //   });
        //   window.open(routeData.href, '_blank');
        // } else {
        //   this.$router.push({ path: "/cms/content/editorW", query: { type: contentType, catalogId: catalogId, id: contentId, w: this.openEditorW, approveId: approveId } });
        // }
      },


      handleDelete(row) {
        let parmas = {
          contentIds: row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId),
          ope: 0
        }
        this.$modal.confirm(this.$t("Common.ConfirmDelete")).then(function () {
          return delContent(parmas);
        }).then(() => {
          this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'));
          this.loadContentList();
        }).catch(function () { });
      },

      handlePublish(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId);
        // if (contentIds.length == 0) {
        //   this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'));
        //   return;
        // }
        let data = {
          contentIds,
          approveId: this.selectedRows[0].approveId
        }
        let that = this
        this.$modal.confirm(`您确定要发布这${contentIds.length}条记录吗`).then(function () {
          publishContent(data).then(response => {
            that.$modal.msgSuccess(that.$t('CMS.ContentCore.PublishSuccess'))
            that.loadContentList();
          })
        })
      },
      handleOffline(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        let that = this
        this.$modal.confirm(`您确定要撤稿这${contentIds.length}条记录吗`).then(function () {
          offlineContent(contentIds).then(response => {
            that.$modal.msgSuccess(that.$t('Common.OpSuccess'));
            that.loadContentList();
          })
        })
      },
      // -------------------------------
      handlePreview(row) {
        let contentId = undefined;
        if (row) {
          contentId = row.contentId;
        } else if (this.selectedRows.length > 0) {
          contentId = this.selectedRows[0].contentId;
        } else {
          this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'));
          return;
        }
        let routeData = this.$router.resolve({
          path: "/cms/preview",
          query: { type: "content", dataId: contentId },
        });
        window.open(routeData.href, '_blank');
      },
      handleDropdownBtn(command, row) {
      },
      changeTableHeight() {
        let height = document.body.offsetHeight // 网页可视区域高度
        this.tableHeight = height - 200;
        this.tableMaxHeight = this.tableHeight;
      },
      handleCreateIndex(row) {
        createIndexes(row.contentId).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
        });
      },
      handleCopy(row) {
        if (row.contentId) {
          this.selectedRows = [row];
        }
        this.isCopy = true;
        this.openCatalogSelector = true;
      },
      doCopy(catalogs, copyType) {
        const data = {
          contentIds: this.selectedRows.map(item => item.contentId),
          catalogIds: catalogs.map(item => item.id),
          copyType: copyType
        };
        copyContent(data).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.openCatalogSelector = false;
        });
      },
      handleMove(row) {
        if (row.contentId) {
          this.selectedRows = [row];
        }
        this.isCopy = false;
        this.openCatalogSelector = true;
      },
      doMove(catalogs) {
        const data = {
          contentIds: this.selectedRows.map(item => item.contentId),
          catalogId: catalogs[0].id
        };
        moveContent(data).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.openCatalogSelector = false;
          this.loadContentList();
        });
      },
      handleCatalogSelectorOk(catalogs, copyType) {
        if (this.isCopy) {
          this.doCopy(catalogs, copyType);
        } else {
          this.doMove(catalogs);
        }
      },
      handleCatalogSelectorClose() {
        this.openCatalogSelector = false;
      },
      handleSetTop(row) {
        if (row.contentId) {
          this.toggleAllCheckedRows();
          this.selectedRows.push(row);
        }
        this.topDialogVisible = true;
      },
      handleTopDialogOk() {
        const contentIds = this.selectedRows.map(item => item.contentId);
        if (contentIds.length == 0) {
          this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'));
          return;
        }
        this.$refs["top_form"].validate(valid => {
          if (valid) {
            setTopContent({ contentIds: contentIds, topEndTime: this.topForm.topEndTime }).then(response => {
              this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
              this.topDialogVisible = false;
              this.topForm.topEndTime = undefined;
              this.loadContentList();
            });
          }
        });
      },
      handleCancelTop(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        cancelTopContent(contentIds).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.loadContentList();
        });
      },
      handleSort(row) {
        if (row.contentId) {
          this.toggleAllCheckedRows();
          this.selectedRows.push(row);
        }
        this.openContentSortDialog = true;
      },
      handleContentSortDialogOk(contents) {
        if (contents && contents.length > 0) {
          this.doSort(contents[0].contentId);
        }
      },
      handleContentSortDialogClose() {
        this.openContentSortDialog = false;
      },
      doSort(targetContentId) {
        const data = { contentId: this.selectedRows[0].contentId, targetContentId: targetContentId };
        sortContent(data).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.openContentSortDialog = false;
          this.loadContentList();
        });
      },

      handleToPublish(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        this.$modal.confirm(`您确定要发布这${contentIds.length}条记录吗`).then(function () {
          toPublishContent(contentIds).then(response => {
            this.$modal.msgSuccess(this.$t('CMS.ContentCore.ToPublishSuccess'));
            this.loadContentList();
          });
        })
      },

      handleApprove(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        const approveIds = row.approveId ? [row.approveId] : this.selectedRows.map(item => item.approveId);
        let data = []
        if (contentIds.length > 0) {
          for (let i = 0; i < contentIds.length; i++) {
            data.push({
              contentId: contentIds[i],
              approveId: approveIds[i],
            })
          }
        } else {
          data = [{
            contentId: contentIds,
            approveId: approveIds,
          }]
        }
        toSubmitApprove(data).then(response => {
          this.$modal.msgSuccess('提交审批成功');
          this.loadContentList();
        });
      },

      handleArchive(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        archiveContent(contentIds).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.loadContentList();
        });
      },
      handleRecommend(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        addContentAttribute({ "contentIds": contentIds, "attr": "recommend" }).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.loadContentList();
        });
      },
      handleCancelRecommend(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        removeContentAttribute({ "contentIds": contentIds, "attr": "recommend" }).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.loadContentList();
        });
      },
      handleHot(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        addContentAttribute({ "contentIds": contentIds, "attr": "hot" }).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.loadContentList();
        });
      },
      handleCancelHot(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
        removeContentAttribute({ "contentIds": contentIds, "attr": "hot" }).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
          this.loadContentList();
        });
      }
    }
  };
</script>
<style scoped lang="scss">
  .cite {
    color: #fff;
    background: red;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
  }

  .link {
    color: #fff;
    background: #1890ff;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
  }

  .article {
    color: #000;
    background: #fff;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
    font-size: 20px;
  }

  .down-flex {
    display: flex;
    flex-wrap: wrap;

    p {
      margin-right: 20px;
      color: blue;
      text-decoration: underline;
      cursor: pointer;
    }
  }

  .mr10 {
    margin-right: 10px;
  }

  .cms-content-list .head-container .el-select .el-input {
    width: 110px;
  }

  .cms-content-list .el-divider {
    margin-top: 10px;
  }

  .cms-content-list .el-tabs__header {
    margin-bottom: 10px;
  }

  .cms-content-list .pagination-container {
    height: 30px;
  }

  .cms-content-list .row-more-btn {
    padding-left: 10px;
  }

  .cms-content-list .top-icon {
    font-weight: bold;
    font-size: 12px;
    color: green;
  }

  .cms-content-list .content_attr {
    margin-left: 2px;
  }

  .svg-style {
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
  }
</style>
