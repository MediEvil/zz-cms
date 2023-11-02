<template>
    <div style="min-height: 400px;">
        <el-form :model="queryParams" ref="choose" :validate-on-rule-change="true" label-width="100px">
            <el-row :gutter="24">
                <el-col :span="14" :offset="5">
                    <el-form-item label="流程名称">
                        <el-input v-model.trim="queryParams.approveName" placeholder="输入流程名称搜索" clearable
                            @input="search()"></el-input>
                    </el-form-item>

                    <ul class="infinite-list" v-infinite-scroll="load" style="overflow:auto">
                        <li v-for="(item, index) in searchList" :key="item.id" class="infinite-list-item"
                            @click="chooseList(item)">
                            <div class="order">{{ index }}</div>
                            <div class="companyName">{{ item.approveName }}</div>
                            <div class="level">{{ item.approveLevel }}审</div>
                            <div>选择</div>
                        </li>
                    </ul>
                </el-col>
            </el-row>
        </el-form>
    </div>
</template>

<script>

import { list } from "@/api/process/definition";


export default {
    name: 'siteSearch',
    data() {
        return {
            searchList: [],
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                approveName: null,
                status: 0,
            },
        }
    },
    methods: {
        getList() {
            list(this.queryParams).then((res) => {
                console.log(res);
                this.searchList = res.data.rows
            })
        },
        search() {
            this.getList()
        },
        chooseList(chooseInfo) {
            console.log('选择', chooseInfo)
            let childData = {
                id: chooseInfo.id,
                name: chooseInfo.approveName,
            }
            // 修改父组件的值
            this.$emit('changeParent', childData);
        },
        load() {

        },
    }
}
</script>

<style lang="scss">
.infinite-list {
    margin-left: 20px;
    width: calc(100% - 20px);
    height: 470px;

    .infinite-list-item {
        width: 100%;
        height: 50px;
        border-radius: 10px;
        margin-top: 10px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 10px 20px;
        background: rgb(232, 243, 254);
        color: rgb(64, 158, 254);

        .order {
            width: 50px;
        }

        .companyName {
            flex: 1;
            text-align: center;
        }

        .level {
            width: 100px;
        }

    }
}

ul,
li {
    margin: 0;
    padding: 0;
    list-style: none;
}
</style>