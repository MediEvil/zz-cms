<template>
  <el-table :data="data" :height="height" :max-height="maxHeight" size="small" @selection-change="selectionChange">
    <el-table-column :key="1" align="center" type="selection" width="50" />
    <el-table-column :key="2" align="center" width="32">
      <template slot-scope="scope">
        <show-icon-by-copy-type :copyType="scope.row.copyType" />
      </template>
    </el-table-column>
    <el-table-column
      :key="3"
      align="center"
      label="序号"
      prop="contentId"
      width="130"
      v-if="colData[11].istrue && catalogId > 0"
    />
    <el-table-column :key="4" align="center" label="预览" prop="contentType" width="50" v-if="colData[5].istrue">
      <template slot-scope="scope">
        <!--        <i class="el-icon-view" style="font-size: 14px; color: #409eff" @click="preview(scope.row)"></i>-->
        <img
          src="@/assets/images/preview.png"
          style="width: 14px; cursor: pointer; padding-top: 6px"
          class="behind-img"
          @click="preview(scope.row)"
        />
      </template>
    </el-table-column>
    <el-table-column
      :key="5"
      align="center"
      label="置顶"
      prop="topFlag"
      width="80"
      v-if="colData[9].istrue && catalogId > 0"
    >
      <template slot-scope="scope">
        <i
          v-if="scope.row.topFlag == '0'"
          class="el-icon-upload2"
          style="font-size: 14px"
          @click="setTop(scope.row)"
        ></i>
        <span v-else style="color: red" @click="setTop(scope.row)"> [置顶]</span>
      </template>
    </el-table-column>
    <el-table-column :key="6" :label="$t('CMS.Content.Title')" :show-overflow-tooltip="true" v-if="colData[0].istrue">
      <template slot-scope="scope">
        <el-link :title="scope.row.title" class="link-type" @click="edit(scope.row)">
          {{ scope.row.title }}
        </el-link>
      </template>
    </el-table-column>

    <el-table-column :key="7" align="center" label="显示时间" prop="displayTime" width="160" v-if="colData[1].istrue">
      <template slot-scope="scope">
        <span>{{ parseTime(scope.row.displayTime) }}</span>
      </template>
    </el-table-column>
    <el-table-column :key="8" align="center" label="录入人" prop="editor" width="90" v-if="colData[3].istrue">
      <template slot-scope="scope">
        <el-link @click="lookEditor(scope.row)">
          {{ scope.row.editor }}
        </el-link>
      </template>
    </el-table-column>
    <el-table-column
      :key="9"
      align="center"
      label="来源"
      prop="source"
      width="110"
      v-if="colData[2].istrue && catalogId > 0"
    />
    <el-table-column
      :key="10"
      align="center"
      label="审核"
      prop="approveStatus"
      width="80"
      v-if="catalogId == 0 || (showApproveStatus && colData[12].istrue)"
    >
      <template slot-scope="scope">
        <span @click="rowNotpass(scope.row)" v-if="scope.row.approveStatus == 0">
          <dict-tag :options="dict.type.CMSContentApproveStatus" :value="scope.row.approveStatus" />
        </span>
        <span @click="rowNotpass(scope.row)" v-else>
          <dict-tag
            :options="dict.type.CMSContentApproveStatus"
            :value="scope.row.approveStatus ? scope.row.approveStatus : 3"
          />
        </span>
      </template>
    </el-table-column>
    <el-table-column
      :key="11"
      align="center"
      label="审核人"
      prop="approveBy"
      width="90"
      v-if="catalogId == 0 || (showApproveStatus && colData[13].istrue)"
    />
    <el-table-column
      :key="12"
      align="center"
      label="审核时间"
      prop="approveTime"
      width="140"
      v-if="catalogId == 0 || (showApproveStatus && colData[14].istrue)"
    />
    <el-table-column :key="13" align="center" label="发布" prop="status" width="80" v-if="colData[4].istrue">
      <template slot-scope="scope">
        <dict-tag :options="dict.type.CMSContentPublishStatus" :value="scope.row.status" />
      </template>
    </el-table-column>
    <el-table-column
      :key="14"
      align="center"
      label="图示"
      prop="contentType"
      width="50"
      v-if="colData[10].istrue && catalogId > 0"
    >
      <template slot-scope="scope">
        <i class="el-icon-picture" v-if="scope.row.logoSrc" style="font-size: 20px" @click="rowShow(scope.row)"> </i>
      </template>
    </el-table-column>
    <el-table-column :key="15" align="center" label="附件" width="50" v-if="catalogId > 0">
      <template slot-scope="scope">
        <i
          class="el-icon-paperclip"
          v-if="scope.row.fileSrc"
          style="font-size: 20px"
          @click="rowDownload(scope.row)"
        ></i>
      </template>
    </el-table-column>
    <el-table-column :key="16" align="center" label="痕迹" prop="contentType" width="50" v-if="colData[6].istrue">
      <template slot-scope="scope">
        <i class="el-icon-printer" style="font-size: 20px" @click="rowTrace(scope.row)"></i>
      </template>
    </el-table-column>
    <el-table-column :key="17" align="center" label="呈送" prop="contentType" width="50">
      <template slot-scope="scope">
        <div v-if="scope.row.submissionTrace" class="svg-style" @click="rowShare(scope.row)">
          <svg
            class="icon"
            height="20"
            p-id="4224"
            t="1704761882315"
            version="1.1"
            viewBox="0 0 1024 1024"
            width="20"
            xmlns="http://www.w3.org/2000/svg"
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
    <el-table-column :key="18" align="center" label="备注" prop="remark" width="80" v-if="colData[8].istrue">
      <template slot-scope="scope">
        <el-popover v-if="scope.row.remark" placement="bottom" width="100" trigger="hover" :content="scope.row.remark">
          <span slot="reference" style="cursor: pointer">[查看]</span>
        </el-popover>
      </template>
    </el-table-column>
    <el-table-column :key="19" align="center" label="所属栏目" prop="source" width="110" v-if="catalogId <= 0">
      <template slot-scope="scope">
        <el-link class="link-type" @click="toClounm(scope.row)">
          {{ scope.row.catalogName }}
        </el-link>
      </template>
    </el-table-column>
  </el-table>
</template>

<script>
  import showIconByCopyType from '@/views/cms/contentcore/showIconByCopyType'

  export default {
    name: 'contentListTable',
    dicts: ['CMSContentPublishStatus', 'CMSContentApproveStatus'],
    components: {
      showIconByCopyType: showIconByCopyType,
    },
    props: {
      data: {
        type: Array,
        required: false,
        default: () => [],
      },
      height: {
        type: [String, Number],
        required: true,
      },
      maxHeight: {
        type: [String, Number],
        required: true,
      },
      selectionChange: {
        type: Function,
        required: true,
      },
      preview: {
        type: Function,
        required: true,
      },
      setTop: {
        type: Function,
        required: true,
      },
      edit: {
        type: Function,
        required: true,
      },
      rowShare: {
        type: Function,
        required: true,
      },
      colData: {
        type: Array,
        required: true,
      },
      lookEditor: {
        type: Function,
        required: false,
      },
      rowShow: {
        type: Function,
        required: false,
      },
      rowDownload: {
        type: Function,
        required: false,
      },
      rowTrace: {
        type: Function,
        required: false,
      },
      rowNotpass: {
        type: Function,
        required: false,
      },
      catalogId: {
        type: String,
        required: false,
        default: '',
      },
      showApproveStatus: {
        type: Boolean,
        required: false,
        default: false,
      },
      toClounm: {
        type: Function,
        required: false,
      },
    },
  }
</script>

<style lang="scss" scoped>
  .cite {
    color: #fff;
    background: red;
    border-radius: 2px;
    width: 18px;
    height: 18px;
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
  .svg-style {
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
  }
</style>
