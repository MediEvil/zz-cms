<template>
    <div id="share-dialog">
        <el-dialog :title="title" :visible.sync="show" width="650px" :close-on-click-modal="false" append-to-body
            class="share-dialog" style="padding: 10px 20px;">
            <el-transfer v-model="transfer_value" :data="transfer_data" :titles="transfer_titles" filterable
                @change="handleTransfer">
            </el-transfer>

            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="handleOk">确定</el-button>
                <el-button @click="handleCancel">关闭</el-button>
            </div>
        </el-dialog>
    </div>
</template>
<script>
import { listSite } from "@/api/contentcore/site";
import { getSelectedSite, adddShare } from "@/api/contentcore/share";

export default {
    name: "shareDialog",
    props: {
        open: {
            type: Boolean,
            default: false,
            required: true
        },
        cid: {
            default: undefined,
            required: true,
        },
    },
    data() {
        return {
            title: undefined,
            show: undefined,
            transfer_data: [],
            transfer_value: [],
            transfer_titles: ['可选网站', '已选网站'],
            params: {
                sourceCatalogId: this.cid,
                shareAndAcceptType: 0,
                ids: []
            }
        };
    },
    watch: {
        open() {
            this.show = this.open
        },
        show(newVal) {
            if (!newVal) {
                this.handleCancel();
            }
        },
        cid(newVal) {
            this.params.sourceCatalogId = newVal;
        },
    },
    methods: {
        initTranferData(type) {
            if (type == 0) {
                this.title = '共享站点'
                this.params.shareAndAcceptType = 0
            } else {
                this.title = '接收站点'
                this.params.shareAndAcceptType = 1
            }

            this.transfer_data = this.transfer_value = []
            listSite().then(res => {
                // not allow add current site
                let arr = []
                res.data.rows.map(item => {
                    if (item.siteId !== this.$cache.local.get("CurrentSite")) {
                        arr.push({
                            key: item.siteId,
                            label: item.name,
                        })
                    }
                })
                this.transfer_data = arr
            })

            getSelectedSite(this.cid, type).then(res => {
                let arr = []
                res.data.map(item => {
                    arr.push(item.targetSiteId)
                })
                this.transfer_value = arr
            })
        },
        // 穿梭框选中的数据
        handleTransfer(all_data, position, selected_data) {
            this.params.ids = selected_data
        },
        handleOk() {
            this.params.ids = this.transfer_value
            adddShare(this.params).then((res) => {
                if (res.code == 200) {
                    this.$modal.msgSuccess(res.msg);
                    this.$emit("ok");
                }
            })
        },
        handleCancel() {
            this.$emit("close");
        }
    }
};
</script>
<style lang="scss" scoped>
.share-dialog {
    .el-transfer-panel__body {
        height: 430px;
    }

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

    .el-input {
        width: 90%;
    }
}


.share-dialog .el-dialog__body {
    padding: 10px 20px;
}

.share-dialog .header-toolbar {
    margin-bottom: 10px;
}

.share-dialog .tree-container {
    margin: 10px 0;
}

.share-dialog .tree-container .el-tree {
    height: 400px;
}

.share-dialog .tree-container .el-scrollbar__wrap {
    overflow-x: hidden;
}

.share-dialog .tree-container .tree-root {
    width: 100%;
    text-align: left;
}

.share-dialog .tree-container .tree-root {
    width: 100%;
    text-align: left;
    border-radius: 0;
    padding: 5px;
}

.share-dialog .tree-container .is-current {
    background-color: #edf6ff;
}

.share-dialog .tree-container .tree-root:hover {
    background-color: #F5F7FA;
}
</style>