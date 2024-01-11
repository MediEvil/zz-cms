<template>
    <div>
        <el-form v-show="showSearch" :model="queryParams" ref="queryForm" size="small" class="el-form-search"
            style="text-align:left;" :inline="true" label-width="80px">
            <div class="mb12">
                <el-form-item prop="title" label="关键字">
                    <el-input v-model="queryParams.title" :placeholder="$t('CMS.Content.Placeholder.Title')" clearable
                        style="width: 200px" />
                </el-form-item>
                <el-form-item prop="contentType" label="搜索范围">
                    <el-select v-model="queryParams.contentType" :placeholder="$t('CMS.Content.ContentType')" clearable
                        style="width: 125px">
                        <el-option v-for="ct in contentTypeOptions" :key="ct.id" :label="ct.name" :value="ct.id" />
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

        <div v-show="!showSearch" class="mb12">
            <el-input v-model="queryParams.title" size="mini" placeholder="输入关键字" clearable style="width: 200px;"
                @keyup.enter.native="handleQuery" class="mr10" />
            <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
            <el-button icon="el-icon-plus" size="mini" class="ml10" @click="showSearch = !showSearch">高级搜索</el-button>
        </div>

        <el-button type="primary" class="mb12" size="mini" icon="el-icon-check" @click="handleSubmit">选择</el-button>

        <el-table v-loading="loading" ref="shareContentList" size="small" :data="contentList" :height="tableHeight"
            :max-height="tableMaxHeight" @row-click="handleRowClick" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column width="40" align="center">
                <template slot-scope="scope">
                    <div v-if="scope.row.copyType == 3" class="cite">引</div>
                    <div v-if="scope.row.copyType == 4" class="link">链</div>
                    <i v-if="scope.row.copyType < 3" class="el-icon-document article"></i>
                </template>
            </el-table-column>
            <el-table-column label="信息标题" :show-overflow-tooltip="true" prop="title" />

            <el-table-column label="显示时间" align="center" prop="displayTime" width="160">
                <template slot-scope="scope">
                    <span>{{ parseTime(scope.row.createTime) }}</span>
                </template>
            </el-table-column>

            <el-table-column label="发布" width="80" align="center" prop="status">
                <template slot-scope="scope">
                    <el-tag v-if="scope.row.status == 0" type="info">未发布</el-tag>
                    <el-tag v-if="scope.row.status == 30" type="success">已发布</el-tag>
                    <el-tag v-if="scope.row.status == 40" type="danger">已撤稿</el-tag>
                    <el-tag v-if="scope.row.status == 60" type="warning">已修改</el-tag>
                </template>
            </el-table-column>
        </el-table>
        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
            @pagination="loadContentList" />
    </div>
</template>
<script>
import { pullListData } from "@/api/contentcore/content";

export default {
    name: "shareConetentList",
    dicts: ['CMSContentStatus', 'CMSContentAttribute'],
    props: {
        contentListId: {
            type: String,
            default: undefined,
            required: false,
        },
        siteId: {
            type: String,
            default: undefined,
            required: false,
        },
    },
    data() {
        return {
            showSearch: false,
            loading: false,
            contentList: null,
            total: 0,
            tableHeight: 400, // 表格高度
            tableMaxHeight: 400, // 表格最大高度
            selectedRows: [], // 表格选中行
            single: true,
            multiple: true,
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
                contentIds: [],
                siteId: ''
            },
            dateRange: [],
            contentTypeOptions: [],
        };
    },
    watch: {
        contentListId(newVal) {
            this.queryParams.catalogId = newVal
            this.loadContentList()
        },
        siteId: {
            handler(newVal, oldVal) {
                if (newVal) {
                    this.queryParams.siteId = newVal
                } else {
                    this.queryParams.siteId = oldVal
                }
            },
            immediate: true
        }
    },
    methods: {
        loadContentList() {
            this.loading = true;
            pullListData(this.queryParams).then(response => {
                this.contentList = response.data.rows;
                this.total = parseInt(response.data.total);
                this.loading = false;
            });
        },
        handleSelectionChange(selection) {
            this.selectedRows = selection;
            this.single = selection.length != 1;
            this.multiple = !selection.length;
        },
        handleRowClick(currentRow) {
            // this.toggleAllCheckedRows();
            // this.$refs.shareContentList.toggleRowSelection(currentRow);
            // this.selectedRows = []
            // this.selectedRows.push(currentRow);
        },
        toggleAllCheckedRows() {
            this.selectedRows.forEach(row => {
                this.$refs.shareContentList.toggleRowSelection(row, false);
            });
            this.selectedRows = [];
        },
        handleQuery() {
            this.queryParams.page = 1;
            this.loadContentList();
        },
        handleSubmit() {
            let contentIds = this.selectedRows.map(row => row.contentId);
            this.$emit("ok", contentIds);
        },
        reset() {
            this.contentList = []
            this.showSearch = false
            this.total = 0
            this.selectedRows = []
            this.queryParams.pageNum = 1
        }
    }
};
</script>
<style scoped>
.flex {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    height: 30px;

    .label {
        width: 60px;
        color: #6A6A6A;
    }
}

.tree-flex {
    width: 100%;
    height: 100%;
    display: flex;
}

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
</style>