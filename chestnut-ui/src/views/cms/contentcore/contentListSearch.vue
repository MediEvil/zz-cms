<template>
  <el-form
    v-show="showSearch"
    ref="queryForm"
    :inline="true"
    :model="queryParams"
    class="el-form-search"
    label-width="80px"
    size="small"
    style="text-align: left"
  >
    <div class="mb12">
      <el-form-item label="关键字" prop="title">
        <el-input v-model="queryParams.title" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="检索范围" prop="searchRange">
        <el-select v-model="queryParams.fieldOfSearch" clearable style="width: 160px">
          <el-option v-for="(label, key) in searchRanges" :key="key" :label="label" :value="key" />
        </el-select>
      </el-form-item>
    </div>

    <div class="mb12">
      <el-form-item label="审核状态" prop="status" v-if="showApproveStatus">
        <el-select
          v-model="queryParams.approveStatus"
          :placeholder="$t('CMS.Content.Status')"
          clearable
          style="width: 120px"
        >
          <el-option v-for="(label, key) in approveStatus" :key="key" :label="label" :value="key" />
        </el-select>
      </el-form-item>
      <el-form-item label="发布状态" prop="status" v-if="showPublishStatus">
        <el-select v-model="queryParams.status" :placeholder="$t('CMS.Content.Status')" clearable style="width: 120px">
          <el-option v-for="(label, key) in publishStatus" :key="key" :label="label" :value="key" />
        </el-select>
      </el-form-item>
    </div>

    <div class="mb12">
      <el-form-item label="显示时间">
        <el-date-picker
          v-model="dateRange"
          :end-placeholder="$t('Common.EndDate')"
          :start-placeholder="$t('Common.BeginDate')"
          range-separator="-"
          style="width: 260px"
          type="daterange"
          value-format="yyyy-MM-dd"
          @change="dataChange"
        />
      </el-form-item>
    </div>

    <div class="mb12">
      <el-button size="mini" type="primary" @click="handleQuery">检索 </el-button>
      <el-button class="ml10" size="mini" @click="handleBack">返回 </el-button>
    </div>
  </el-form>
</template>

<script>
  export default {
    name: 'contentListSearch',
    props: {
      showSearch: {
        type: Boolean,
        default: false,
      },
      showApproveStatus: {
        type: Boolean,
        default: false,
      },
      showPublishStatus: {
        type: Boolean,
        default: false,
      },
      queryParams: {
        type: Object,
        require: true,
      },
      searchRanges: {
        type: Object,
        default: () => {},
      },
      publishStatus: {
        type: Object,
        default: () => {},
      },
      approveStatus: {
        type: Object,
        default: () => {},
      },
    },
    data() {
      return {
        dateRange: '',
      }
    },
    methods: {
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
          this.queryParams.beginTime = undefined
          this.queryParams.endTime = undefined
        }
        this.$emit('search')
      },
      handleBack() {
        this.queryParams.beginTime = undefined
        this.queryParams.endTime = undefined
        this.queryParams.fieldOfSearch = undefined
        this.queryParams.approveStatus = undefined
        this.queryParams.status = undefined
        this.dateRange = undefined
        this.queryParams.title = undefined
        this.$emit('back')
      },
      dataChange(val) {
        if (val) {
          this.queryParams.beginTime = val[0]
          this.queryParams.endTime = val[1]
        } else {
          this.queryParams.beginTime = undefined
          this.queryParams.endTime = undefined
        }
      },
    },
  }
</script>

<style scoped></style>
