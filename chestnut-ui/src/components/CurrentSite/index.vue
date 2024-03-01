<template>
  <div style="padding: 0 20px 20px">
    <el-form :model="queryParams" ref="queryForm" :inline="false" label-width="110px" label-position="left">
      <el-form-item label="检索条件">
        <el-radio-group v-model="queryParams.searchType">
          <el-radio :label="1">网站名称</el-radio>
          <el-radio :label="2" :disabled="true">网站ID</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="检索关键字" style="margin-top: 20px">
        <el-input v-model="queryParams.siteName" class="input-with-select" @input="handleQuery"> </el-input>
      </el-form-item>

      <el-form-item label="可选网站" style="margin-top: 20px">
        <el-scrollbar wrap-class="scrollbar-wrapper" style="width: 100%; height: 320px; border: 1px solid #ccc">
          <el-table
            v-loading="loading"
            :data="siteList"
            highlight-current-row
            @current-change="handleSelectionChange"
            @row-dblclick="handleRowDblclick"
            style="line-height: normal"
          >
            <el-table-column type="index" :label="$t('Common.RowNo')" width="80" align="center" />
            <el-table-column :label="$t('CMS.Site.Name')" align="left" prop="name">
              <template slot-scope="scope">
                <div slot="reference" class="name-wrapper">
                  <el-tag v-if="scope.row.siteId == currentSite" size="medium">{{ scope.row.name }}</el-tag>
                  <span v-else>{{ scope.row.name }}</span>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </el-scrollbar>
      </el-form-item>

      <el-form-item label="当前网站" style="margin-top: 20px">
        <b>{{ currentSiteName }}</b>
      </el-form-item>
    </el-form>

    <div slot="footer" class="dialog-footer" style="text-align: right; margin-top: 20px">
      <el-button type="primary" @click="handleChangeCurrentSite">切换</el-button>
      <el-button @click="cancel">{{ $t('Common.Cancel') }}</el-button>
    </div>
  </div>
</template>
<style lang="scss">
  #current-site .el-dialog__body {
    padding-top: 0;
  }

  #current-site .el-form-item {
    margin-bottom: 0;
  }
</style>
<script>
  import { listSite, getCurrentSite, setCurrentSite } from '@/api/contentcore/site'
  import { getConfigKey } from '@/api/system/config'

  export default {
    data() {
      return {
        // 遮罩层
        loading: true,
        // 选中行站点ID
        selectedRow: undefined,
        // 总条数
        total: 0,
        // 表格数据
        siteList: [],
        // 弹出层标题
        title: '',
        // 是否显示弹出层
        open: false,
        currentSite: this.$cache.local.get('CurrentSite'),
        currentSiteName: undefined,
        showCurrentSite: false,
        queryParams: {
          searchType: 1,
          siteName: undefined,
        },
      }
    },
    props: {
      closeDialog: {
        type: Boolean,
      },
    },
    methods: {
      initSite() {
        getConfigKey('CMSModuleEnable').then(res => {
          this.showCurrentSite = res.data == 'true'
          if (this.showCurrentSite) {
            this.loadCurrentSite()
            this.loadSiteList()
          }
        })
      },
      // 当前站点，如果未设置，后台会默认取数据库第一个站点数据作为当前站点
      loadCurrentSite() {
        getCurrentSite().then(response => {
          this.currentSite = response.data.siteId
          this.currentSiteName = response.data.siteName
          this.$ELEMENT.currentSite = this.currentSite
          this.$cache.local.set('CurrentSite', this.currentSite)
          this.showCurrentSite = true
        })
      },
      resetCurrentSite(changed) {
        setCurrentSite(this.currentSite).then(response => {
          if (response.code == 200 && response.data != undefined) {
            this.currentSite = response.data.siteId
            this.currentSiteName = response.data.siteName
            this.$ELEMENT.currentSite = this.currentSite
            this.$cache.local.set('CurrentSite', this.currentSite)
            this.showCurrentSite = true
            location.reload()
            if (changed) {
              this.$emit('update:closeDialog', false)
              this.refreshView()
            }
          } else {
            this.showCurrentSite = false
          }
        })
      },
      handleChangeCurrentSite() {
        if (this.selectedRow == undefined) {
          this.$modal.msgError(this.$t('Common.SelectFirst'))
          return
        }
        if (this.currentSite == this.selectedRow.siteId) {
          this.$modal.msgError(this.$t('CMS.Site.AlreayCurrentSite'))
          return
        }
        this.currentSite = this.selectedRow.siteId
        this.resetCurrentSite(true)
      },
      loadSiteList() {
        this.loading = true
        listSite(this.queryParams).then(response => {
          this.siteList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.loadSiteList()
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm('queryForm')
        this.handleQuery()
      },
      // 选中数据
      handleSelectionChange(currentRow) {
        this.selectedRow = currentRow
      },
      handleRowDblclick(row) {
        this.selectedRow = row
        this.handleChangeCurrentSite()
      },
      handleOpenSiteList() {
        this.open = true
        this.loadSiteList()
      },
      // 取消按钮
      cancel() {
        this.$emit('update:closeDialog', false)
      },
      refreshView() {
        // In order to make the cached page re-rendered
        this.$store.dispatch('tagsView/delAllCachedViews', this.$route)

        const { fullPath } = this.$route

        this.$nextTick(() => {
          this.$router.replace({
            path: '/redirect' + fullPath,
          })
        })
      },
    },
  }
</script>
