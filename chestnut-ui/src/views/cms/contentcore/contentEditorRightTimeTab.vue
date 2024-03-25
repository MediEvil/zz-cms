<template>
  <div>
    <el-form-item label="截止日期" prop="offlineDate">
      <el-date-picker
        v-model="form.offlineDate"
        value-format="yyyy-MM-dd HH:mm:ss"
        type="datetime"
        :picker-options="pickerOptions"
      />
    </el-form-item>
    <el-form-item label="创建时间" prop="createTime">
      <el-date-picker v-model="form.createTime" value-format="yyyy-MM-dd HH:mm:ss" type="datetime" disabled />
    </el-form-item>
    <el-form-item label="显示时间" prop="displayTimeType" style="width: 56%">
      <el-select style="width: 100%" v-model="form.displayTimeType" filterable allow-create default-first-option>
        <el-option v-for="item in dateOptions" :key="item.value" :label="item.label" :value="item.value"> </el-option>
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
      <el-switch v-model="form.timedTasks" active-value="1" inactive-value="0" @change="showPublishTimeShow" />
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
  </div>
</template>

<script>
  export default {
    name: 'contentEditorRightTimeTab',
    props: {
      form: {
        type: Object,
        default: () => {},
      },
      onType: {
        type: String,
        default: 'Add',
      },
    },
    data() {
      return {
        dateOptions: [
          {
            label: '创建时间',
            value: 0,
          },
          {
            label: '审核时间',
            value: 1,
          },
          {
            label: '发布时间',
            value: 2,
          },
          {
            label: '自定义',
            value: 3,
          },
        ],
        displayTimeShow: false,
        publishTimeShow: false,
        tipShow: false,
        pickerOptions: {
          disabledDate(time) {
            return time.getTime() < Date.now() - 8.64e7 //如果没有后面的-8.64e7就是不可以选择今天的
          },
        },
      }
    },
    watch: {
      'form.displayTimeType'(val) {
        if (val == 3) {
          this.displayTimeShow = true
        }
        if (val == 2) {
          this.tipShow = true
        }
      },
      'form.timedTasks'(val) {
        this.publishTimeShow = val == 1 ? true : false
      },
      onType(val) {
        if (val == 'Add') {
          this.dateOptions = [
            {
              label: '创建时间',
              value: 0,
            },
            {
              label: '发布时间',
              value: 2,
            },
            {
              label: '自定义',
              value: 3,
            },
          ]
        }
      },
    },
    methods: {
      showPublishTimeShow() {
        this.publishTimeShow = !this.publishTimeShow
      },
      // 自定义时间
      displayTimeChange(val) {
        this.form.displayTime = val
      },
      // 记录发布时间是否改动过
      onlineDateChange(val) {
        this.form.onlineDate = val
        this.form.tempTime = val
      },
    },
  }
</script>

<style scoped></style>
