<template>
  <div class="surround-box">
    <el-row
      >当前网站共有<span style="color: #42adf9">{{ dataList.length }}</span
      >条任务<span style="color: #42adf9; font-size: 18px">生成失败</span>
    </el-row>
    <el-row style="padding-top: 10px">
      <el-form :model="queryParams" ref="queryForm" size="small" class="el-form-search mb12" :inline="true">
        <el-form-item prop="remake">
          <el-input
            v-model="queryParams.remake"
            clearable
            placeholder="请输入任务名称"
            style="width: 240px"
            size="mini"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="mini" @click="handleQuery">检索</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <el-table
      v-loading="loading"
      :data="dataList"
      @selection-change="handleSelectionChange"
      @cell-mouse-enter="enterSelectionRows"
      @cell-mouse-leave="leaveSelectionRows"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="失败任务" prop="remark" />
      <el-table-column label="网站ID" prop="catalogId" width="220" />
      <el-table-column label="生成时间" align="center" prop="createTime" width="220" />
    </el-table>
  </div>
</template>

<script>
  import { list } from '@/api/release/release'

  export default {
    name: 'monitor',
    data() {
      return {
        loading: true,
        multiple: true,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          isInProgress: false,
        },
        dataList: [],
      }
    },
    created() {
      this.handleQuery()
    },
    methods: {
      // 鼠标进入表格行的回调函数
      enterSelectionRows(row, column, cell, event) {
        this.createTips(event, row, '网站名:' + row.siteName)
        return
      },
      // 鼠标离开表格行的回调函数
      leaveSelectionRows(row) {
        this.removeTips(row)
      },
      // 创建toolTip
      createTips(el, row, value) {
        const { id } = row
        const tooltipDom = document.createElement('div')
        tooltipDom.style.cssText = `
        display: inline-block;
        max-width: 400px;
        max-height: 400px;
        position: absolute;
        top: ${el.clientY + 5}px;
        left: ${el.clientX}px;
        padding:5px 10px;
        overflow: auto;
        font-size: 12px;
        font-family: PingFangSC-Regular, PingFang SC;
        font-weight: 400;
        color: #595959;
        background: #fff;
        border-radius: 5px;
        z-index: 19999;
        box-shadow: 0 4px 12px 1px #ccc;
      `
        tooltipDom.innerHTML = value
        tooltipDom.setAttribute('id', `tooltip-${id}`)
        // 将浮层插入到body中
        document.body.appendChild(tooltipDom)
      },
      // 删除tooltip
      removeTips(row) {
        const { id } = row
        const tooltipDomLeave = document.querySelectorAll(`#tooltip-${id}`)
        if (tooltipDomLeave.length) {
          tooltipDomLeave.forEach(dom => {
            document.body.removeChild(dom)
          })
        }
      },
      handleQuery() {
        this.loading = true
        list(this.queryParams).then(res => {
          this.dataList = res.data.rows
          this.loading = false
        })
      },
      handleSelectionChange(selection) {
        this.multiple = !selection.length
      },
    },
  }
</script>

<style scoped>
  .surround-box {
    margin: 10px;
  }
</style>
