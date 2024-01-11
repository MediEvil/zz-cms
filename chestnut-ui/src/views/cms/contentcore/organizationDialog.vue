<template>
    <el-dialog title="机构选择" :visible.sync="visible" :modal-append-to-body='false' width="800px" :before-close="cancel"
        append-to-body>
        <el-form :model="queryParams" ref="queryForm" :inline="false" label-width="110px" label-position="left">
            <el-form-item label="检索条件">
                <el-radio-group v-model="queryParams.dept">
                    <el-radio :label="1">机构名称</el-radio>
                    <el-radio :label="2">机构ID</el-radio>
                </el-radio-group>
            </el-form-item>

            <el-form-item label="检索关键字" style="margin-top: 20px;">
                <el-input v-model="queryParams.deptName" class="input-with-select" clearable>
                </el-input>
            </el-form-item>

            <el-form-item label="可选机构" style="margin-top: 20px;">
                <el-scrollbar wrap-class="scrollbar-wrapper" style="width: 100%;height: 320px;border: 1px solid #ccc;">
                    <el-tree :data="deptOptions" :props="defaultProps" :expand-on-click-node="false"
                        :filter-node-method="filterNode" ref="tree" node-key="id" default-expand-all highlight-current
                        @node-click="handleNodeClick" />
                </el-scrollbar>
            </el-form-item>
        </el-form>

        <div slot="footer" class="dialog-footer" style="text-align: right;margin-top: 20px;">
            <el-button type="primary" @click="handleSubmit">确认</el-button>
            <el-button @click="resetQuery">清空</el-button>
            <el-button @click="cancel">关闭</el-button>
        </div>
    </el-dialog>
</template>
<style lang="scss" scoped>
#current-site .el-dialog__body {
    padding-top: 0;
}

#current-site .el-form-item {
    margin-bottom: 0;
}

.el-form-item__content {
    margin-left: 0;
}
</style>
<script>
import { deptTreeSelect } from "@/api/system/user";

export default {
    data() {
        return {
            visible: false,
            // 遮罩层
            loading: true,
            // 总条数
            total: 0,
            // 表格数据
            siteList: [],
            // 弹出层标题
            title: "",
            // 是否显示弹出层
            open: false,
            queryParams: {
                dept: 1,
                deptName: undefined
            },
            deptOptions: undefined,
            defaultProps: {
                children: "children",
                label: "label"
            },
            filterType: 'deptName',

            selectData: null
        }
    },
    props: {
        openOrganization: {
            type: Boolean,
            default: false,
        },
    },
    watch: {
        openOrganization() {
            this.visible = this.openOrganization;
        },
        'queryParams.deptName'(val) {
            this.$refs.tree.filter(val);
        },
        "queryParams.dept"(val) {
            this.queryParams.deptName = undefined
            this.filterType = val == 1 ? 'deptName' : 'deptId'
        },
    },
    methods: {
        init() {
            this.loadDeptTree()
        },
        loadDeptTree() {
            /** 查询部门下拉树结构 */
            deptTreeSelect().then(response => {
                this.deptOptions = response.data;
            });
        },
        // 筛选节点
        filterNode(value, data) {
            if (this.filterType == 'deptName') {
                if (!value) return true;
                return data.label.indexOf(value) !== -1;
            }

            if (this.filterType == 'deptId') {
                if (!value) return true;
                return data.id.indexOf(value) !== -1;
            }
        },
        handleNodeClick(data) {
            this.selectData = data
        },
        handleSubmit() {
            this.$emit('ok', this.selectData)
        },
        /** 搜索按钮操作 */
        handleQuery() {
            this.loadDeptTree();
        },
        /** 重置按钮操作 */
        resetQuery() {
            this.queryParams = {
                dept: 1,
                deptName: undefined
            }
            this.handleQuery();
        },
        // 取消按钮
        cancel() {
            this.$emit('update:openOrganization', false)
        },
    }

}
</script>
  