<template>
  <el-card shadow="hover">
    <div slot="header" class="clearfix">
      <span>同步属性</span>
    </div>

    <el-form-item label="接收未审核信息" prop="approvedItemAuditType" v-show="approveFlag === 'Y'">
      <el-radio-group v-model="form_info.approvedItemAuditType">
        <el-radio label="0">不申请</el-radio>
        <el-radio label="1">申请审核</el-radio>
        <el-radio label="2">直接通过</el-radio>
      </el-radio-group>
    </el-form-item>

    <el-form-item label="接收已审核信息" prop="unapprovedItemAuditType" v-show="approveFlag === 'Y'">
      <el-radio-group v-model="form_info.unapprovedItemAuditType">
        <el-radio label="0">不申请</el-radio>
        <el-radio label="1">申请审核</el-radio>
        <el-radio label="2">直接通过</el-radio>
      </el-radio-group>
    </el-form-item>

    <el-form-item label="呈送条件" prop="syncType" v-show="approveFlag === 'Y'">
      <el-radio-group v-model="form_info.syncType">
        <el-radio label="0">录入后星送</el-radio>
        <el-radio label="1">通过后呈送</el-radio>
      </el-radio-group>
    </el-form-item>

    <catalog-info-sync-select-dialog
      v-if="siteList.length > 0"
      ref="syncSelectDialog"
      :handle-close="handleClose"
      :site-list="siteList"
    />

    <el-row>
      <el-col :span="7">
        <catalog-info-sync-list-card
          :sync-catalog-list="syncCatalogList.submitEntityList"
          label="呈送实体"
          prop="submitEntity"
          type="submitEntityList"
          @add="handleAdd"
        />
      </el-col>

      <el-col :span="7">
        <catalog-info-sync-list-card
          :sync-catalog-list="syncCatalogList.submitReferencesList"
          label="呈送引用"
          prop="submitReferences"
          type="submitReferencesList"
          @add="handleAdd"
        />
      </el-col>

      <el-col :span="8">
        <catalog-info-sync-list-card
          :sync-catalog-list="syncCatalogList.submissionLinkList"
          label="呈送链接"
          prop="submissionLink"
          type="submissionLinkList"
          @add="handleAdd"
        />
      </el-col>
    </el-row>

    <el-row>
      <el-col :span="7">
        <catalog-info-sync-list-card
          :sync-catalog-list="syncCatalogList.getReferencesList"
          label="获取引用"
          prop="getReferences"
          type="getReferencesList"
          @add="handleAdd"
        />
      </el-col>

      <el-col :span="7">
        <catalog-info-sync-list-card
          :sync-catalog-list="syncCatalogList.getLinkList"
          label="获取链接"
          prop="getLink"
          type="getLinkList"
          @add="handleAdd"
        />
      </el-col>
    </el-row>
  </el-card>
</template>

<script>
  import catalogInfoSyncSelectDialog from '@/views/cms/contentcore/catalogInfoSyncSelectDialog'
  import catalogInfoSyncListCard from '@/views/cms/contentcore/catalogInfoSyncListCard'
  import { getCatalogData } from '@/api/contentcore/catalog'
  import { listSite } from '@/api/contentcore/site'
  export default {
    name: 'catalogInfoSync',
    components: {
      catalogInfoSyncSelectDialog,
      catalogInfoSyncListCard,
    },
    props: {
      form_info: {
        type: Object,
        required: true,
      },
      cid: {
        type: String,
        default: undefined,
        required: false,
      },
      approveName: {
        type: String,
        default: undefined,
        required: false,
      },
      approveFlag: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    data() {
      return {
        catalogId: this.cid,
        dialogVisible: false,
        siteList: [],
        typeEnum: [
          'submitEntityList',
          'submitReferencesList',
          'submissionLinkList',
          'getReferencesList',
          'getLinkList',
        ],
        syncCatalogList: {
          submitEntityList: [],
          submitReferencesList: [],
          submissionLinkList: [],
          getReferencesList: [],
          getLinkList: [],
        },
      }
    },
    created() {
      this.load()
    },
    watch: {
      cid(newVal) {
        this.catalogId = newVal
      },
      catalogId(newVal) {
        if (newVal && newVal > 0) {
          this.load()
        }
      },
      approveName: {
        handler(newVal) {
          if (newVal != '' || newVal != undefined) {
            this.radioShow = true
            if (!this.form_info.approvedItemAuditType) {
              this.$set(this.form_info, 'approvedItemAuditType', '0')
              this.$set(this.form_info, 'unapprovedItemAuditType', '0')
              this.$set(this.form_info, 'syncType', '0')
            }
          } else {
            this.radioShow = false
            delete this.form_info.approvedItemAuditType
            delete this.form_info.unapprovedItemAuditType
            delete this.form_info.syncType
          }
        },
        immediate: true,
      },
    },
    methods: {
      load() {
        ;(this.syncCatalogList = {
          submitEntityList: [],
          submitReferencesList: [],
          submissionLinkList: [],
          getReferencesList: [],
          getLinkList: [],
        }),
          listSite().then(res => {
            this.siteList = res.data.rows
            for (let i in this.typeEnum) {
              this.setSyncCatalogList(this.typeEnum[i])
            }
          })
      },
      handleClose() {
        this.form_info.submitEntity = this.syncCatalogList.submitEntityList.map(catalog => catalog.catalogId)
        this.form_info.submitReferences = this.syncCatalogList.submitReferencesList.map(catalog => catalog.catalogId)
        this.form_info.submissionLink = this.syncCatalogList.submissionLinkList.map(catalog => catalog.catalogId)
        this.form_info.getReferences = this.syncCatalogList.getReferencesList.map(catalog => catalog.catalogId)
        this.form_info.getLink = this.syncCatalogList.getLinkList.map(catalog => catalog.catalogId)
      },
      setSyncCatalogList(type) {
        for (let i in this.form_info[type.slice(0, type.length - 4)]) {
          getCatalogData(this.form_info[type.slice(0, type.length - 4)][i]).then(res => {
            let site = this.siteList.find(site => site.siteId === res.data.siteId)
            this.syncCatalogList[type].push({
              ...res.data,
              nameWithSite: site.name + '/' + res.data.name,
            })
          })
        }
      },
      handleAdd(type) {
        let occupiedCatalogList = []
        for (let key in this.syncCatalogList) {
          if (key !== type) {
            occupiedCatalogList.push(...this.syncCatalogList[key])
          }
        }
        let occupiedCatalogIdList = occupiedCatalogList.map(catalog => catalog.catalogId)
        this.$refs.syncSelectDialog.openDialog(type, {
          checkedCatalogList: this.syncCatalogList[type],
          occupiedCatalogIdList,
          currentCid: this.catalogId,
        })
      },
    },
  }
</script>
