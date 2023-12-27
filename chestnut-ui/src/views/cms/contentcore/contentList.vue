<template>
  <div class="cms-content-list">
    <div>
      <div class="mb12" v-show="showSearch">
        <el-form :model="queryParams" ref="queryForm" size="small" class="el-form-search" style="text-align:left;"
          :inline="true" label-width="80px">
          <div class="mb12">
            <el-form-item prop="title" label="关键字">
              <el-input v-model="queryParams.title" :placeholder="$t('CMS.Content.Placeholder.Title')" clearable
                style="width: 200px" @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item prop="contentType" label="搜索范围">
              <el-select v-model="queryParams.contentType" :placeholder="$t('CMS.Content.ContentType')" clearable
                style="width: 125px">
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
              <el-select v-model="queryParams.status" :placeholder="$t('CMS.Content.Status')" clearable
                style="width: 110px">
                <el-option v-for="dict in dict.type.CMSContentStatus" :key="dict.value" :label="dict.label"
                  :value="dict.value" />
              </el-select>
            </el-form-item>
            <el-form-item prop="status" label="发布状态">
              <el-select v-model="queryParams.status" :placeholder="$t('CMS.Content.Status')" clearable
                style="width: 110px">
                <el-option v-for="dict in dict.type.CMSContentStatus" :key="dict.value" :label="dict.label"
                  :value="dict.value" />
              </el-select>
            </el-form-item>
          </div>

          <div class="mb12">
            <el-form-item label="显示时间">
              <el-date-picker v-model="dateRange" style="width: 240px" value-format="yyyy-MM-dd" type="daterange"
                range-separator="-" :start-placeholder="$t('Common.BeginDate')"
                :end-placeholder="$t('Common.EndDate')"></el-date-picker>
            </el-form-item>
          </div>

          <div class="mb12">
            <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
            <el-button icon="el-icon-back" size="mini" class="ml10" @click="showSearch = !showSearch">返回</el-button>
          </div>
        </el-form>
      </div>

      <div style="display: flex;justify-content: space-between;align-items: center;" class="mb12">
        <div>
          <el-popover placement="bottom-start" :width="350" trigger="click" class="mr10">
            <el-row style="margin-bottom:20px;text-align:right;">
              <el-radio-group v-model="addContentType">
                <el-radio-button v-for="ct in contentTypeOptions" :key="ct.id" :label="ct.id">{{ ct.name
                }}</el-radio-button>
              </el-radio-group>
            </el-row>
            <el-row style="text-align:right;">
              <el-button plain type="primary" size="small" @click="handleAdd">{{ $t('Common.Confirm') }}</el-button>
            </el-row>
            <el-button type="primary" slot="reference" size="mini" plain>{{ $t("Common.Add") }}<i
                class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
          </el-popover>

          <el-button plain type="primary" size="mini" :disabled="multiple" @click="handleDelete">删除
          </el-button>

          <el-button plain type="primary" size="mini" :disabled="multiple" @click="handleDelete">申请
          </el-button>

          <!-- <el-button plain type="primary" size="mini" :disabled="multiple"
            @click="handleToPublish">{{
              $t("CMS.ContentCore.ToPublish") }}
          </el-button>

          <el-button plain type="primary"  size="mini" :disabled="multiple"
            @click="handleApprove">提交审批
          </el-button> -->

          <el-button plain type="primary" size="mini" :disabled="multiple" @click="handlePublish">{{
            $t("CMS.ContentCore.Publish") }}
          </el-button>

          <el-button plain class="mr10" type="danger" size="mini" :disabled="multiple" @click="handleDelete">撤稿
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
              <el-dropdown-item @click.native="handleHot">分享到微信</el-dropdown-item>
              <el-dropdown-item @click.native="handleHot">分享到微博</el-dropdown-item>
              <el-dropdown-item @click.native="handleHot">分享到微信及微博</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>

          <el-button plain class="mr10" type="primary" size="mini" :disabled="multiple" @click="handleDelete">可见栏
          </el-button>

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
              <el-dropdown-item :disabled="multiple" @click.native="handleEdit">批量修改</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>

        <div v-show="!showSearch">
          <el-input v-model="queryParams.title" size="mini" placeholder="输入关键字" clearable style="width: 200px;"
            @keyup.enter.native="handleQuery" class="mr10" />
          <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
          <el-button icon="el-icon-plus" size="mini" class="ml10" @click="showSearch = !showSearch">高级搜索</el-button>
        </div>
      </div>
    </div>


    <el-table v-loading="loading" ref="tableContentList" size="small" :data="contentList" :height="tableHeight"
      :max-height="tableMaxHeight" @row-click="handleRowClick" @cell-dblclick="handleEdit"
      @selection-change="handleSelectionChange">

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
          <span class="content_attr" v-if="scope.row.topFlag > 0" :title="$t('CMS.Content.SetTop')">[<svg-icon
              icon-class="top" />]</span>
          <span v-for="dict in dict.type.CMSContentAttribute" :key="dict.value" :title="dict.label">
            <span class="content_attr" v-if="scope.row.attributes.indexOf(dict.value) > -1">[<svg-icon
                :icon-class="dict.value" />]</span>
          </span>
          {{ scope.row.title }}
          <!-- <el-link type="primary" @click="handleEdit(scope.row)" :title="scope.row.title" class="link-type">
            {{ scope.row.title }}
          </el-link> -->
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
          <el-button size="small" type="text" icon="el-icon-share" @click="handleShare(scope.row)"></el-button>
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
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="loadContentList" />

    <!-- 置顶时间设置弹窗 -->
    <el-dialog :title="$t('CMS.Content.SetTop')" width="400px" :visible.sync="topDialogVisible"
      :close-on-click-modal="false" append-to-body>
      <el-form ref="top_form" label-width="100px" :model="topForm">
        <el-form-item :label="$t('CMS.Content.TopEndTime')" prop="topEndTime">
          <el-date-picker v-model="topForm.topEndTime" :picker-options="topEndTimePickerOptions"
            value-format="yyyy-MM-dd HH:mm:ss" type="datetime">
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="handleTopDialogOk">{{ $t("Common.Confirm") }}</el-button>
        <el-button @click="this.topDialogVisible = false">{{ $t("Common.Cancel") }}</el-button>
      </div>
    </el-dialog>

    <!-- 用户导出对话框 -->
    <el-dialog title="信息导出" :visible.sync="exportShow" width="700px" append-to-body>
      <el-form :model="exportForm" label-width="80px">
        <el-form-item label="文件格式">
          <el-radio-group v-model="exportForm.fileType">
            <el-radio :label="1" :disabled="true">xml (支持xxgk) </el-radio>
            <el-radio :label="2" :disabled="true">txt</el-radio>
            <el-radio :label="3">excel (支持xxgk)</el-radio>
            <el-radio :label="4" :disabled="true">word (支持xxgk)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="信息范围" v-if="exportNumbers">
          <el-input-number v-model="exportForm.pageSizeBegin" controls-position="right" :min="1" :max="9999"
            style="width: 110px;"></el-input-number>
          至
          <el-input-number v-model="exportForm.pageSizeEnd" controls-position="right" :min="2" :max="10000"
            style="width: 110px;"></el-input-number>
          条
        </el-form-item>
      </el-form>
      <p style="color:red;padding:0 60px 0 12px;line-height: 30px;">注意: 导出excel表格由于单元格有字符限制，故超过32003个字符先去除html标签，依然超出即截取内容
      </p>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitExport">导出</el-button>
        <el-button @click="exportShow = false">关闭</el-button>
      </div>
    </el-dialog>
    <!-- 用户导入对话框 -->
    <el-dialog title="信息导入" :visible.sync="upload.open" width="700px" append-to-body>
      <div style="padding:0 80px;">
        <div class="mb20">导入文件必须为UTF-8编码的信息文件(文件名后缀:.xml;.txt;”xls;”.xlsx)</div>
        <div style="display: flex;">
          <div class="mb20">导入信息样本: <span @click="importTemplate"
              style="color: blue;text-decoration: underline;cursor: pointer;">1.导入excel格式样本文件示例</span> </div>
          <!-- <div class="down-flex">
            <p>1.导入XML格式样本文件示例</p>
            <p>2.导入TXT格式样本文件示例</p>
            <p>3.导入excel格式样本文件示例</p>
          </div> -->
        </div>
        <div class="mb20">导入文件大小限制在20MB以内</div>
        <div class="mb20">文件格式 (xml .txt xls .xlsx)</div>

        <el-upload ref="upload" class="mb20" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
          :action="upload.url + '?catalogId=' + catalogId" :disabled="upload.isUploading"
          :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :auto-upload="false" drag>
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">{{ $t('System.User.ImportTip1') }}</div>
          <div class="el-upload__tip text-center" slot="tip">
          </div>
        </el-upload>

        <el-checkbox-group v-model="checkList" :disabled="true">
          <el-checkbox style="width: 130px;" class="mb20" :label="1">替换敏感词</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="2">立即发布</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="3">标题查重</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="4">匹配文件中录入人</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="5">关键词自动相关</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="6">过滤word</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="7">过滤hmi</el-checkbox>
          <el-checkbox style="width: 130px;" class="mb20" :label="8">替换附件下载路径</el-checkbox>
        </el-checkbox-group>

        <el-radio-group v-model="radio" class="mb20" :disabled="true">
          <el-radio style="width: 130px;" :label="1">导入后不做操作</el-radio>
          <el-radio style="width: 130px;" :label="2">导入后申请审核</el-radio>
          <el-radio style="width: 130px;" :label="3">导入后不审核</el-radio>
        </el-radio-group>

        <el-checkbox style="width: 130px;" :disabled="true" class="mb20" v-model="checkList2">导入排序</el-checkbox>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">{{ $t('Common.Submit') }}</el-button>
        <el-button @click="upload.open = false">{{ $t('Common.Cancel') }}</el-button>
      </div>
    </el-dialog>
    <!-- openShareSelector -->
    <!-- 栏目选择组件 -->
    <share-selector :open="openShareSelector" :type="shareType" :shareIds="share_ids" :cid="catalogId"
      @ok="handleShareSelectorOk" @close="handleShareSelectorClose"></share-selector>
    <!-- 内容排序组件 -->
    <cms-content-sort :open="openContentSortDialog" :cid="catalogId" @ok="handleContentSortDialogOk"
      @close="handleContentSortDialogClose"></cms-content-sort>
  </div>
</template>
<script>
import { getUserPreference } from "@/api/system/user";
import { getContentTypes } from "@/api/contentcore/catalog";
import {
  getContentList, delContent, publishContent, createIndexes,
  copyContent, moveContent, setTopContent, cancelTopContent, sortContent,
  offlineContent, archiveContent, toPublishContent, addContentAttribute, removeContentAttribute, toSubmitApprove, importTemplate, download
} from "@/api/contentcore/content";
import CMSCatalogSelector from "@/views/cms/contentcore/catalogSelector";
import CMSContentSort from "@/views/cms/contentcore/contentSortDialog";
import CMSProgress from '@/views/components/Progress';

import shareSelector from "@/views/cms/contentcore/shareSelector";

import { saveAs } from 'file-saver'
import { blobValidate } from "@/utils/chestnut";
import { getToken } from "@/utils/auth";


export default {
  name: "CMSContentList",
  components: {
    'cms-catalog-selector': CMSCatalogSelector,
    'cms-content-sort': CMSContentSort,
    'cms-progress': CMSProgress,
    'share-selector': shareSelector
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
      // catalogId: this.cid,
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
      exportNumbers: true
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
    'selectedRows'(newVal) {
      if (newVal.length > 0) {
        this.exportNumbers = false
      } else {
        this.exportNumbers = true

      }
    }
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
      this.toggleAllCheckedRows();
      this.$refs.tableContentList.toggleRowSelection(currentRow);
      this.selectedRows.push(currentRow);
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
      let id
      if (this.contentList.length > 0 && this.contentList[0].approveId !== undefined) {
        id = this.contentList[0].approveId
      } else {
        id = 0
      }
      this.openEditor(this.catalogId, 0, this.addContentType, id);
    },

    handleEdit(row) {
      // if (row.copyType < 2) {
        this.openEditor(row.catalogId, row.contentId, row.contentType, row.approveId);
      // }
    },
    // 提交上传文件
    submitFileForm() {
      this.$refs.upload.submit();
    },
    // 文件上传中处理
    handleFileUploadProgress(event, file, fileList) {
      this.upload.isUploading = true;
    },
    // 文件上传成功处理
    handleFileSuccess(response, file, fileList) {
      this.upload.open = false;
      this.upload.isUploading = false;
      this.$refs.upload.clearFiles();
      this.loadContentList();
    },
    importTemplate() {
      this.download('cms/content/importTemplate', {
      }, `calalog_template_${new Date().getTime()}.xlsx`)
    },
    handleImport() {
      this.upload.open = true;
    },
    handleExport() {
      this.exportShow = true
    },
    //提交导出
    submitExport() {
      let params = {
        contentIds: this.selectedRows.map(row => row.contentId),
        pageSizeBegin: this.exportForm.pageSizeBegin,
        pageSizeEnd: this.exportForm.pageSizeEnd,
        title: this.queryParams.title,
        catalogId: this.catalogId
      }
      if (this.selectedRows.length > 0) {
        if (params.contentIds.length > 0) {
          params.pageSizeBegin = 0
          params.pageSizeEnd = 0
          params.title = ''
          this.downloadExport(params)
        }
      } else {
        params.contentIds = []
        this.downloadExport(params)
      }
    },
    //下载excel处理
    downloadExport(params) {
      download(params).then(async (data) => {
        const isLogin = await blobValidate(data);
        if (isLogin) {
          saveAs(new Blob([data]), `信息导出_${new Date().getTime()}.xlsx`)
          this.exportShow = false
        } else {
          const resText = await data.text();
          const rspObj = JSON.parse(resText);
          const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default']
          Message.error(errMsg);
        }
      })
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
    handleAccept() {
      this.shareType = 1
      this.openShareSelector = true
    },
    openEditor(catalogId, contentId, contentType, approveId = 0) {
      if (this.openEditorW) {
        let routeData = this.$router.resolve({
          path: "/cms/content/editorW",
          query: { type: contentType, catalogId: catalogId, id: contentId, approveId: approveId },
        });
        window.open(routeData.href, '_blank');
      } else {
        this.$router.push({ path: "/cms/content/editor", query: { type: contentType, catalogId: catalogId, id: contentId, w: this.openEditorW, approveId: approveId } });
      }

    },
    handleDelete(row) {
      const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId);
      this.$modal.confirm(this.$t("Common.ConfirmDelete")).then(function () {
        return delContent(contentIds);
      }).then(() => {
        this.loadContentList();
        this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'));
      }).catch(function () { });
    },
    handlePublish(row) {
      const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId);
      if (contentIds.length == 0) {
        this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'));
        return;
      }
      let data = {
        contentIds,
        approveId: this.selectedRows[0].approveId
      }
      this.$modal.loading("Loading...");
      publishContent(data).then(response => {
        this.$modal.closeLoading();
        this.$modal.msgSuccess(this.$t('CMS.ContentCore.PublishSuccess'))
        this.loadContentList();
      }).catch(() => {
        this.$modal.closeLoading();
      });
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
    handleOffline(row) {
      const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
      offlineContent(contentIds).then(response => {
        this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
        this.loadContentList();
      });
    },
    handleToPublish(row) {
      const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId);
      toPublishContent(contentIds).then(response => {
        this.$modal.msgSuccess(this.$t('CMS.ContentCore.ToPublishSuccess'));
        this.loadContentList();
      });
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


:deep(input::-webkit-outer-spin-button),
:deep(input::-webkit-inner-spin-button) {
  -webkit-appearance: none !important;
}

:deep(.el-input input[type="number"]) {
  -moz-appearance: textfield;
}

:deep(.el-input .el-input__inner) {
  line-height: 1px !important;
}
</style>