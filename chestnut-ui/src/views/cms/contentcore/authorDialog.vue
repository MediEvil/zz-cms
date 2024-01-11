<template>
    <el-dialog title="信息管理/信息维护/作者选择" :visible.sync="visible" width="40%" :close-on-click-modal="false"
        :before-close="handleClose" append-to-body>

        <div class="mb12" style="float: right;">
            <el-input v-model="queryParams.dictLabel" size="mini" placeholder="请输入名称" clearable style="width: 200px;"
                class="mr10" />
            <el-button type="primary" size="mini" icon="el-icon-search" @click="handleQuery">检索</el-button>
        </div>

        <el-button class="mb12" size="mini" icon="el-icon-check" @click="handleSubmit">选择</el-button>

        <el-table v-loading="loading" size="small" ref="selectList" :data="authorList" @selection-change="selectedChange">
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column label="作者姓名" :show-overflow-tooltip="true" prop="dictValue" />

        </el-table>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
            @pagination="loadauthorList" />
    </el-dialog>
</template>
  
<script>
import { listData } from "@/api/system/dict/data";

export default {
    name: "authorDialog",
    props: {
        open: {
            type: Boolean,
            default: false,
        },
    },
    data() {
        return {
            loading: false,
            authorList: null,
            selectList: [],
            // 总条数
            total: 0,
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                dictType: "CMSContentAuthor" + this.$cache.local.get("CurrentSite"),
                dictLabel:undefined
            },
            visible: this.open,
        };
    },
    watch: {
        open() {
            this.visible = this.open;
            this.loadauthorList()
        },
    },
    methods: {
        loadauthorList() {
            this.loading = true;
            listData(this.queryParams).then(response => {
                this.authorList = response.data.rows;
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
            this.loadauthorList();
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
  
<style scoped lang="scss">
::v-deep .el-table .el-table__header-wrapper .el-checkbox {
    display: none;

}
</style>
  