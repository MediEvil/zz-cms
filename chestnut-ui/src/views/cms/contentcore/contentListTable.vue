<template>
  <el-table :data="data" :height="height" :max-height="maxHeight" size="small" @selection-change="selectionChange">
    <el-table-column align="center" type="selection" width="50" />
    <el-table-column align="center" width="30">
      <template slot-scope="scope">
        <div v-if="scope.row.copyType === 3" class="cite">引</div>
        <div v-else-if="scope.row.copyType === 4" class="link">链</div>
        <i v-else class="el-icon-document article"></i>
      </template>
    </el-table-column>
    <el-table-column align="center" label="序号" prop="contentId" width="130" v-if="colData[11].istrue" />
    <el-table-column align="center" label="预览" prop="contentType" width="50" v-if="colData[5].istrue">
      <template slot-scope="scope">
        <el-button icon="el-icon-view" size="small" type="text" @click="preview(scope.row)" />
      </template>
    </el-table-column>
    <el-table-column align="center" label="置顶" prop="topFlag" width="50" v-if="colData[9].istrue">
      <template slot-scope="scope">
        <el-button icon="el-icon-upload2" size="small" type="text" @click="setTop(scope.row)" />
      </template>
    </el-table-column>
    <el-table-column :label="$t('CMS.Content.Title')" :show-overflow-tooltip="true" v-if="colData[0].istrue">
      <template slot-scope="scope">
        <el-link :title="scope.row.title" class="link-type" @click="edit(scope.row)">
          {{ scope.row.title }}
        </el-link>
      </template>
    </el-table-column>

    <el-table-column align="center" label="显示时间" prop="displayTime" width="160" v-if="colData[1].istrue">
      <template slot-scope="scope">
        <!--        todo: time wrong-->
        <span>{{ parseTime(scope.row.createTime) }}</span>
      </template>
    </el-table-column>
    <el-table-column align="center" label="录入人" prop="contentType" width="90" v-if="colData[3].istrue" />
    <el-table-column align="center" label="来源" prop="source" width="110" v-if="colData[2].istrue" />
    <el-table-column align="center" label="审核" prop="approveStatus" width="80">
      <template slot-scope="scope">
        <el-tag v-if="scope.row.approveStatus === 0" type="primary">审核中 </el-tag>
        <el-tag v-if="scope.row.approveStatus === 1" type="success">通过 </el-tag>
        <el-tag v-if="scope.row.approveStatus === 2" type="danger">未通过 </el-tag>
        <el-tag v-if="scope.row.approveStatus === 3" type="warning">未申请 </el-tag>
      </template>
    </el-table-column>
    <el-table-column align="center" label="审核人" prop="approveBy " width="90" />
    <el-table-column align="center" label="审核时间" prop="approveTime" width="140" />
    <el-table-column align="center" label="发布" prop="status" width="80" v-if="colData[4].istrue">
      <template slot-scope="scope">
        <!--        todo: need component here-->
        <el-tag v-if="scope.row.status === 0" type="info">未发布</el-tag>
        <!-- <el-tag v-if="scope.row.status == 20">待发布</el-tag> -->
        <el-tag v-if="scope.row.status === 30" type="success">已发布</el-tag>
        <el-tag v-if="scope.row.status === 40" type="danger">已撤稿</el-tag>
        <el-tag v-if="scope.row.status === 60" type="warning">已修改</el-tag>
        <!-- <el-tag v-if="scope.row.status == 70">待审批</el-tag>
        <el-tag v-if="scope.row.status == 90" type="danger">审批驳回</el-tag> -->
      </template>
    </el-table-column>
    <el-table-column align="center" label="图示" prop="contentType" width="50" v-if="colData[10].istrue" />
    <!-- prop="file" -->
    <el-table-column align="center" label="附件" width="50" />
    <el-table-column align="center" label="痕迹" prop="contentType" width="50" v-if="colData[6].istrue" />
    <el-table-column align="center" label="呈送" prop="contentType" width="50">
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
    <el-table-column align="center" label="备注" prop="remark" width="50" v-if="colData[8].istrue" />
  </el-table>
</template>

<script>
  export default {
    name: 'contentListTable',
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
    },
  }
</script>

<style lang="scss" scoped>
  .svg-style {
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
  }
</style>
