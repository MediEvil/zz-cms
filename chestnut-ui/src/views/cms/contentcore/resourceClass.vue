<template>
    <div class="app-container cms-file">
        <el-container>
            <!-- 侧边栏 -->
            <!-- <el-aside width="220">
                <el-button type="text" class="tree-header" icon="el-icon-s-home" @click="handleTreeRootClick">{{
                    siteName }}</el-button>
                <el-scrollbar :style="treeSideStyle">
                    <el-tree :data="directoryTreeData" :props="defaultProps" :expand-on-click-node="false"
                        :filter-node-method="filterNode" v-loading="treeLoading" node-key="id" ref="tree" highlight-current
                        @node-click="handleNodeClick">
                    </el-tree>
                </el-scrollbar>
            </el-aside> -->

            <!-- 操作及搜索 -->
            <el-container>
                <el-header style="height: 40px;">
                    <el-row :gutter="24" class="mb12">
                        <el-col :span="8">
                            <el-row :gutter="10">
                                <el-col :span="1.5">
                                    <el-button plain type="primary" icon="el-icon-plus" size="mini" @click="handleAdd">{{
                                        $t("Common.Add")
                                    }}</el-button>
                                </el-col>
                                <el-col :span="1.5">
                                    <el-button plain type="danger" icon="el-icon-delete" size="mini" :disabled="multiple"
                                        @click="handleAllDelate">{{ $t("Common.Delete") }}</el-button>
                                </el-col>
                            </el-row>
                        </el-col>

                        <el-col :span="16">
                            <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini"
                                style="text-align:right" class="el-form-search">
                                <el-form-item prop="name">
                                    <el-input placeholder="资源名称" v-model="queryParams.sourceName">
                                        <el-select v-model="queryParams.sourceType" slot="prepend"
                                            :placeholder="$t('CMS.Resource.Type')" style="width:80px;">
                                            <el-option v-for="rt in resourceTypes" :key="rt.id" :label="rt.name"
                                                :value="rt.id" />
                                        </el-select>
                                    </el-input>
                                </el-form-item>
                                <el-form-item :label="$t('Common.CreateTime')">
                                    <el-date-picker v-model="dateRange" style="width: 240px" value-format="yyyy-MM-dd"
                                        type="daterange" range-separator="-" :start-placeholder="$t('Common.BeginDate')"
                                        :end-placeholder="$t('Common.EndDate')"></el-date-picker>
                                </el-form-item>
                                <el-form-item>
                                    <el-button-group>
                                        <el-button type="primary" icon="el-icon-search" @click="handleQuery">{{
                                            $t("Common.Search")
                                        }}</el-button>
                                        <el-button icon="el-icon-refresh" @click="resetQuery">{{ $t("Common.Reset")
                                        }}</el-button>
                                    </el-button-group>
                                </el-form-item>
                            </el-form>
                        </el-col>
                    </el-row>
                </el-header>
                <!-- 路径 -->
                <el-header style="height: 40px;">
                    <el-card shadow='hover' class="directory-toolbar" style="padding: 0, 10px">
                        <span class="span-path">
                            <el-button type="text" icon="el-icon-folder" @click="handlePathClick(-1)"></el-button>
                            <span class="path-spliter">/</span>
                        </span>
                        <span class="span-path" v-for="(item, index) in pathArr" :key="item">
                            <span v-if="index" class="path-spliter">/</span>
                            <el-button type="text" @click="handlePathClick(index, item)" style="margin-left:0;">{{ item
                            }}</el-button>
                        </span>
                    </el-card>
                </el-header>

                <!-- 列表 -->
                <el-main>
                    <el-table v-loading="loading" ref="tableContentList" :data="fileList" @row-click="handleRowClick"
                        @selection-change="handleSelectionChange" size="mini">
                        <el-table-column type="selection" width="50" align="center" />

                        <el-table-column label="名称" width="500" align="left">
                            <template slot-scope="scope">
                                <div v-if="scope.row.className">
                                    <i class="el-icon-folder"></i> <el-button type="text"
                                        @click="handleDirectoryClick(scope.row)">{{
                                            scope.row.className }}</el-button>
                                </div>

                                <div v-if="scope.row.name"> <svg-icon :icon-class="scope.row.iconClass" /> <el-link
                                        type="primary" target="_blank" :href="scope.row.src">{{ scope.row.name }}</el-link>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="资源类型" width="100" align="center">
                            <template slot-scope="scope">
                                <div v-if="scope.row.isClass">
                                    {{ scope.row.isClass }}
                                </div>
                                <div v-if="scope.row.resourceTypeName">
                                    {{ scope.row.resourceTypeName }}
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="大小" width="180" prop="fileSizeName" align="center" />

                        <el-table-column label="创建时间" width="180" prop="createTime" align="center" />

                        <el-table-column label="修改时间" width="180" prop="updateTime" align="center">
                            <template slot-scope="scope">
                                <span>{{ scope.row.updateTime ? scope.row.updateTime : scope.row.createTime }}</span>
                            </template>
                        </el-table-column>

                        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                            <template slot-scope="scope">
                                <el-button type="text" v-if="scope.row.id ? false : true" icon="el-icon-edit" size="small"
                                    @click="handleEdit(scope.row)">修改</el-button>
                                <el-button type="text" v-if="scope.row.id ? false : true" icon="el-icon-rank" size="small"
                                    @click="handleMove(scope.row)">移动</el-button>
                                <el-button type="text" v-if="scope.row.id ? false : true" icon="el-icon-delete" size="small"
                                    @click="handleDelete(scope.row)">删除</el-button>
                            </template>
                        </el-table-column>

                    </el-table>
                </el-main>
            </el-container>

        </el-container>
        <!-- 新增和修改的dialog -->
        <el-dialog :title="title" :visible.sync='openAddDialog' width="500px" append-to-body @close="handleCloseDialog">
            <el-form ref="addForm" :model="addForm" :rules="rules" label-width="80px">
                <el-form-item label="类型" prop="ope">
                    <el-radio-group v-model="addForm.ope" @input="radioChange" size="medium" :disabled="disabled">
                        <el-radio-button :label="0">分类</el-radio-button>
                        <el-radio-button :label="1">文件</el-radio-button>
                    </el-radio-group>
                </el-form-item>
                <div v-if="typeShow">
                    <el-form-item label="分类名称" prop="className">
                        <el-input v-model="addForm.className" size="medium" :disabled="disabled" />
                    </el-form-item>
                    <!-- <el-form-item label="排序" prop="sort">
              <el-input-number v-model="addForm.sort" :min="1" :max="128"></el-input-number>
            </el-form-item> -->
                </div>

                <div v-else>
                    <el-form-item label="上传资源" prop="uploadForm">
                        <!-- :accept="upload.accept" -->
                        <el-upload ref="upload" drag :data="addForm.uploadForm" :action="upload.url"
                            :headers="upload.headers" :file-list="upload.fileList" :on-progress="handleFileUploadProgress"
                            :on-success="handleFileSuccess" :auto-upload="false" :on-change="handleUploadChange" :limit="1"
                            :disabled="disabled">
                            <i class="el-icon-upload"></i>
                            <div class="el-upload__text">{{ $t('CMS.File.UploadTip') }}</div>
                        </el-upload>
                    </el-form-item>
                    <el-form-item label="文件名称" prop="name">
                        <el-input v-model="addForm.name" size="medium" />
                    </el-form-item>
                    <el-form-item label="备注" prop="remark">
                        <el-input v-model="addForm.remark" size="medium" />
                    </el-form-item>
                </div>

            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitForm">{{ $t("Common.Confirm") }}</el-button>
                <el-button @click="handleDialogClose">{{ $t("Common.Cancel") }}</el-button>
            </div>
        </el-dialog>

        <!-- 移动的dialog -->
        <el-dialog title="移动文件" :visible.sync='openMoveDialog' width="500px" append-to-body @close="handleCloseDialog">
            <el-form ref="moveForm" :model="moveForm" :rules="moveFormRules" label-width="80px">

                <el-form-item label="选择路径" prop="path">
                    <el-scrollbar>
                        <el-tree :data="directoryTreeData" :props="defaultProps" :expand-on-click-node="false"
                            :filter-node-method="filterNode" v-loading="treeLoading" node-key="id" ref="tree"
                            highlight-current @node-click="chooseMovePath">
                        </el-tree>
                    </el-scrollbar>
                </el-form-item>

                <el-form-item label="所选路径" prop="moveName">
                    <el-input v-model="moveForm.moveName" :disabled='true'></el-input>
                </el-form-item>

            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitMoveForm">{{ $t("Common.Confirm") }}</el-button>
                <el-button @click="handleDialogClose">{{ $t("Common.Cancel") }}</el-button>
            </div>
        </el-dialog>
    </div>
</template>
<script>
import { getToken } from "@/utils/auth";
import { isImage, getFileSvgIconClass } from "@/utils/chestnut";
import { getDirectoryTreeData, getResourceList, getRecordsByClassPath, searchRecords, moveFile, addFile, editFile, deleteFile } from "@/api/contentcore/resourceClass";

export default {
    name: "CMSResourceClass",
    data() {
        return {
            siteName: '',
            treeSideHeight: 600,
            // 遮罩层
            treeLoading: false,
            loading: false,
            // 选中数组
            selectedRows: [],
            // 非单个禁用
            single: true,
            // 弹出框标题
            title: "",
            // 非多个禁用
            multiple: true,
            // 树结构默认配置
            defaultProps: {
                children: "children",
                label: "label"
            },
            // 查询参数
            queryParams: {
                parentId: 0,
                sourceType: 'all',
                sourceName: '',
                beginTime: '',
                endTime: '',
            },
            // 分类列表
            resourceTypes: [{
                id: "all",
                name: "全部"
            }, {
                id: "class",
                name: "分类"
            }, {
                id: "image",
                name: "图文"
            }, {
                id: "file",
                name: "文件"
            }, {
                id: "audio",
                name: "音频"
            }, {
                id: "video",
                name: "视频"
            }],
            dateRange: [],
            // 目录树
            directoryTreeData: [],
            selectedDirectory: 0,
            // 路径数组
            pathArr: [],
            // 文件列表
            fileList: [],
            // 搜索文件名
            fileName: "",
            // 新建文件/目录弹窗
            openAddDialog: false,
            openMoveDialog: false,
            // 新增数据
            addForm: {
                ope: 0,
                sort: 1,
                className: undefined,
                name: undefined,
                remark: undefined,
                uploadForm: {},
            },
            moveForm: {
                resourceId: undefined,
                moveId: undefined,
                moveName: undefined,
            },
            disabled: false,
            typeShow: true,
            // 表单校验
            rules: {
                className: [
                    { required: true, message: '分类名称不能为空', trigger: "blur" }
                ],
                name: [
                    { required: true, message: '文件名称不能为空', trigger: "blur" }
                ]
            },
            moveFormRules: {
                moveName: [
                    { required: true, message: '请选择想要移动到的路径', trigger: "blur" }
                ]
            },
            // 上传参数
            upload: {
                // 是否禁用上传
                isUploading: false,
                // accept: ".jpg,.png,.mp3,.mp4,.pdf,.mp3,.ogg", // 文件类型限制
                // 设置上传的请求头部
                headers: {
                    Authorization: "Bearer " + getToken(),
                    CurrentSite: this.$cache.local.get("CurrentSite")
                },
                // 上传的地址
                url: process.env.VUE_APP_BASE_API + "/cms/file/upload",
                // 上传的文件列表
                fileList: [],
            },
        };
    },
    computed: {
        treeSideStyle() {
            return { height: this.treeSideHeight + 'px' };
        },
    },
    created() {
        let height = document.body.offsetHeight;
        this.treeSideHeight = height - 150;
        this.loadDirectory();
        this.loadFileList();
    },
    methods: {
        // 点击树结构标题
        handleTreeRootClick() {
            this.selectedDirectory = 0;
            this.loadFileList();
        },
        /** 重置按钮 */
        resetQuery() {
            this.resetForm("queryForm");
            this.queryParams.resourceType = undefined;
            this.dateRange = [];
            this.loadFileList();
        },
        // 下拉框默认值
        filterNode(value, data) {
            if (!value) return true;
            return data.label.indexOf(value) > -1;
        },
        // 点击树列表
        handleNodeClick(data) {
            // 删掉开头的/，然后切割成数组
            this.pathArr = data.props.classPath.slice(1).split("/")
            this.queryParams.parentId = data.id
            this.selectedDirectory = data.id;
            this.loadFileList();
        },
        // 点击树列表子类
        handleDirectoryClick(row) {
            this.pathArr = row.classPath.slice(1).split("/")
            this.selectedDirectory = row.id;
            this.queryParams.parentId = row.id
            this.loadFileList();
        },
        // 点击路径
        handlePathClick(index, item) {
            let path = ''
            if (index == -1) {
                path = '/';
                this.pathArr = []
            } else {
                for (let i = 0; i <= index; i++) {
                    path += ('/' + this.pathArr[i])
                }
                this.pathArr = this.pathArr.slice(0, index + 1)
            }
            this.loading = true;
            getRecordsByClassPath(path).then(response => {
                this.handleResponseData(response)
                this.queryParams.parentId = response.data.classId
            })
        },
        // 树状图初始化
        loadDirectory() {
            this.treeLoading = true;
            getDirectoryTreeData().then(response => {
                this.directoryTreeData = response.data.rows;
                this.siteName = response.data.siteName
                this.treeLoading = false;
            });
        },
        // 列表初始化
        loadFileList() {
            if (this.selectedDirectory === '') {
                this.$modal.msgError(this.$t('Common.SelectFirst'));
                return;
            }
            this.loading = true;
            getResourceList(this.selectedDirectory).then(response => {
                this.handleResponseData(response)
            });
        },
        // 点击搜索
        handleQuery() {
            if (this.dateRange && this.dateRange.length == 2) {
                this.queryParams.beginTime = this.dateRange[0];
                this.queryParams.endTime = this.dateRange[1];
            } else {
                this.queryParams.beginTime = '';
                this.queryParams.endTime = '';
            }
            this.loading = true;
            searchRecords(this.queryParams).then(response => {
                this.handleResponseData(response)
            })
        },
        // 点击新增
        handleAdd() {
            this.title = '新增'
            this.openAddDialog = true;
        },
        // 点击修改
        handleEdit(row) {
            this.title = '修改'
            this.disabled = true
            if (row.id) {
                this.typeShow = true
                this.addForm.ope = 0
                this.addForm.className = row.className
                // this.addForm.sort = row.sort
            } else {
                this.typeShow = false
                this.addForm.ope = 1
                this.addForm.file = row.file
                this.addForm.name = row.name
                this.addForm.remark = row.remark !== "undefined" ? row.remark : ''
                this.addForm.resourceId = row.resourceId
            }
            this.openAddDialog = true;
        },
        // 点击删除
        handleDelete(row) {
            let params = []
            row.id ? params.push({ id: row.id }) : params.push({ resourceId: row.resourceId })
            this.deleteFile(params)
        },
        // 多选删除
        handleAllDelate() {
            let params = []
            // this.selectedRows.forEach(item => {
            //   item.id ? params.push({ id: item.id }) : params.push({ resourceId: item.resourceId })
            // })
            this.selectedRows.forEach(item => {
                if (item.resourceId) {
                    params.push({ resourceId: item.resourceId })
                }
            })
            this.deleteFile(params)
        },
        // 点击移动
        handleMove(row) {
            this.moveForm.resourceId = row.resourceId
            this.openMoveDialog = true;
        },
        // 不同接口,处理相同的返回数据
        handleResponseData(response) {
            if (response.data.classifications !== undefined && response.data.classifications.length > 0) {
                this.fileList = response.data.classifications;
            } else {
                this.fileList = []
            }
            if (response.data.resources !== undefined && response.data.resources.length > 0) {
                response.data.resources.map((item) => {
                    this.fileList.push(item)
                });
            }
            if (this.fileList.length > 0) {
                this.fileList.forEach(f => {
                    f.isImage = isImage(f.fileName);
                    f.iconClass = getFileSvgIconClass(f.fileName);
                });
            }
            this.loading = false;
        },
        // 多选框选中数据
        handleSelectionChange(selection) {
            this.selectedRows = selection.map(item => item);
            this.single = selection.length != 1;
            this.multiple = !selection.length;
        },
        // 表单选择类型
        radioChange(val) {
            if (val == 1) {
                this.typeShow = false
            } else {
                this.typeShow = true
            }
        },

        // mp3，ogg，
        // 文件上传
        handleUploadChange(file) {
            file.name = file.name.toLowerCase();
            // if (!file.name.endsWith(".png") && !file.name.endsWith(".jpg") && !file.name.endsWith(".jpeg") && !file.name.endsWith(".gif") && !file.name.endsWith(".mp4") && !file.name.endsWith(".mp3") && !file.name.endsWith(".ogg")) {
            //   this.$modal.msgError(this.$t('CMS.Resource.FileTypeErrMsg'));
            //   this.addForm.upload.fileList = [];
            //   return;
            // }
            this.addForm.name = file.name;
            this.addForm.file = file.raw;
        },
        // 选择移动路径
        chooseMovePath(data) {
            this.moveForm.moveName = data.label
            this.moveForm.moveId = data.id
        },
        // 关闭dialog
        handleDialogClose() {
            this.openAddDialog = false;
            this.openMoveDialog = false;
        },
        // 监听dialog关闭
        handleCloseDialog() {
            this.disabled = false
            this.typeShow = true
            this.addForm = {
                ope: 0,
                // sort: 1,
                className: '',
                name: '',
                remark: '',
                uploadForm: {},
            }
        },
        // 提交修改或新增
        submitForm() {
            this.$refs["addForm"].validate(valid => {
                if (valid) {
                    let params
                    let format = new FormData();
                    // 修改
                    if (this.disabled) {
                        if (this.typeShow) {
                            params = {
                                ope: 0,
                                id: this.selectedDirectory,
                                className: this.addForm.className,
                                // sort: this.addForm.sort,
                            }
                        } else {
                            params = {
                                ope: 1,
                                resourceId: this.addForm.resourceId,
                                name: this.addForm.name,
                                remark: this.addForm.remark,
                            }
                        }
                        editFile(params).then(response => {
                            this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
                            this.openAddDialog = false;
                            this.loadDirectory();
                            this.loadFileList();
                        });

                    } else {
                        // 新增
                        if (this.typeShow) {
                            params = {
                                ope: 0,
                                parentId: this.selectedDirectory,
                                className: this.addForm.className,
                                // sort: this.addForm.sort,
                            }
                        } else {
                            params = {
                                ope: 1,
                                id: this.selectedDirectory,
                                file: this.addForm.file,
                                name: this.addForm.name,
                                remark: this.addForm.remark,
                            }
                        }
                        for (let key in params) {
                            format.append(key, params[key]);
                        }
                        addFile(format).then(response => {
                            this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
                            this.openAddDialog = false;
                            this.loadDirectory();
                            this.loadFileList();
                        });
                    }
                }
            });
        },
        // 提交删除
        deleteFile(params) {
            this.$modal.confirm(this.$t('Common.ConfirmDelete')).then(function () {
                return deleteFile(params);
            }).then(() => {
                this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'));
                this.loadFileList();
            })
        },
        // 提交移动
        submitMoveForm() {
            this.$refs["moveForm"].validate(valid => {
                if (valid) {
                    let params = {
                        id: this.moveForm.moveId,
                        resourceId: this.moveForm.resourceId,
                        ope: 1
                    }
                    moveFile(params).then(response => {
                        this.$modal.msgSuccess(this.$t('Common.OpSuccess'));
                        this.openMoveDialog = false;
                        this.loadDirectory();
                        this.loadFileList();
                    });
                }
            });
        },

        handleRowClick(currentRow) {
            // this.toggleAllCheckedRows();
            // this.$refs.tableContentList.toggleRowSelection(currentRow);
            // this.selectedRows.push(currentRow);
        },
        toggleAllCheckedRows() {
            this.selectedRows.forEach(row => {
                this.$refs.tableContentList.toggleRowSelection(row, false);
            });
            this.selectedRows = [];
        },

        handleUpload() {
            this.openUploadDialog = true;
        },
        handleFileUploadProgress(event, file, fileList) {
            this.upload.isUploading = true;
        },
        handleFileSuccess(response, file, fileList) {
            if (response.code == 200) {
                this.$modal.msgSuccess(this.$t('Common.SaveSuccess'));
                this.open = false;
                this.loadFileList();
            } else {
                this.$modal.msgError(response.msg)
            }
            this.upload.isUploading = false;
            this.$refs.upload.clearFiles();
            this.resetForm("uploadForm");
        },
    }
};
</script>
<style>
.tree-header {
    font-size: 16px;
    font-weight: 700;
    line-height: 22px;
    color: #424242;
    width: 100%;
    text-align: left;
    padding-left: 4px;
}

.cms-file .el-card__body {
    padding: 0 10px;
}

.cms-file .el-aside {
    width: 220px;
    padding: 0;
    border-radius: 4px;
    border: 1px solid #e6ebf5;
    background-color: #fff;
}

.cms-file .btn-toolbar {
    margin-bottom: 10px;
}

.cms-file .btn-toolbar .el-button {
    margin-right: 10px;
    margin-left: 0;
}

.cms-file .el-scrollbar__wrap {
    overflow-x: hidden;
}

.cms-file .span-path {
    line-height: 30px;
}

.cms-file .path-spliter {
    display: inline-block;
    padding: 0 5px;
}
</style>