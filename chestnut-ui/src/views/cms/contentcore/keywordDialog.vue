<template>
    <el-dialog title="选择关键字" :visible.sync="visible" width="40%" :close-on-click-modal="false" :before-close="handleClose" append-to-body>

        <div class="mb12" style="float: right;">
            <el-input v-model="queryParams.keyWord" size="mini" placeholder="请输入名称" clearable style="width: 200px;"
                class="mr10" />
            <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
        </div>

        <el-button class="mb12" size="mini" icon="el-icon-check" @click="handleSubmit">选择</el-button>

        <el-table v-loading="loading" size="small" ref="selectList" :data="keywordList" @selection-change="selectedChange">
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column label="关键字" :show-overflow-tooltip="true" prop="dictValue" />

        </el-table>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
            @pagination="loadkeywordList" />
    </el-dialog>
</template>
  
<script>
import { listData } from "@/api/system/dict/data";

export default {
    name: "keywordDialog",
    props: {
        open: {
            type: Boolean,
            default: false,
        },
    },
    data() {
        return {
            loading: false,
            keywordList: null,
            selectList: [],
            // 总条数
            total: 0,
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                dictType: "CMSContentKeyword" + this.$cache.local.get("CurrentSite"),
                keyWord: undefined
            },
            visible: this.open,
        };
    },
    watch: {
        open() {
            this.visible = this.open;
            this.loadkeywordList()
        },
    },
    methods: {
        loadkeywordList() {
            this.loading = true;
            listData(this.queryParams).then(response => {
                this.keywordList = response.data.rows;
                this.total = parseInt(response.data.total);
                this.loading = false;
            });
        },
        selectedChange(selection) {
            this.selectList = [];
            if (selection.length > 1) {
                this.$refs.selectList.clearSelection();
                this.$refs.selectList.toggleRowSelection(
                    selection[selection.length - 1]
                );
            }
            this.selectList = [selection[selection.length - 1]];
        },
        handleQuery() {
            this.queryParams.pageNum = 1;
            this.loadkeywordList();
        },
        handleSubmit() {
            this.$emit("ok", this.selectList);
        },
        handleClose(done) {
            this.visible = false
            this.$emit('close')
            done()
        },

    }
}
</script>
  

  