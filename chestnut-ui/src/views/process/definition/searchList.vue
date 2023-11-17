<template>
    <div style="min-height: 400px;">
        <el-form :model="choose" ref="choose" :validate-on-rule-change="true" label-width="100px">
            <el-row :gutter="24">
                <el-col :span="14" :offset="5" v-if="parentData.type == 1">

                    <el-form-item label="角色搜索">
                        <el-input v-model.trim="choose.roleName" placeholder="输入角色搜索" clearable
                            @input="search(parentData.type)"></el-input>
                    </el-form-item>

                    <ul class="infinite-list" v-infinite-scroll="load" style="overflow:auto">
                        <li v-for="(item, index) in searchList" :key="item.id" class="infinite-list-item"
                            @click="chooseList(item)">
                            <div class="order">{{ index }}</div>
                            <div class="name">{{ item.roleName }}</div>
                            <div>选择</div>
                        </li>
                    </ul>
                </el-col>


                <el-col :span="14" :offset="5" v-else>

                    <el-form-item label="用户搜索">
                        <el-input v-model.trim="choose.nickName" placeholder="输入用户搜索" clearable
                            @input="search(parentData.type)"></el-input>
                    </el-form-item>

                    <ul class="infinite-list" v-infinite-scroll="load" style="overflow:auto">
                        <li v-for="(item, index) in searchList" :key="item.id" class="infinite-list-item"
                            @click="chooseList(item)">
                            <div class="order">{{ index }}</div>
                            <div class="name">{{ item.nickName }}</div>
                            <div>选择</div>
                        </li>
                    </ul>
                </el-col>
            </el-row>
        </el-form>
    </div>
</template>

<script>

import { roleList, userList } from "@/api/process/definition";

export default {
    name: 'searchList',
    data() {
        return {
            parentData: {},
            choose: {
                nickName: '',
                roleName: ''
            },
            searchList: []
        }
    },
    props: {
        typeData: {
            type: Object,
            default: ''
        }
    },
    watch: {
        //监听props里父页面传的参数的变化
        'typeData': {
            immediate: true,   //
            deep: true,
            handler(val) {
                this.parentData = {
                    index: val.index,
                    type: Number(val.type)
                }
                if (Number(this.parentData.type) == 0) {
                    this.getUserList()
                } else {
                    this.getRoleList()
                }
            }
        }
    },
    methods: {
        getRoleList() {
            roleList({
                roleName: this.choose.roleName
            }).then((res) => {
                this.searchList = res.data.rows
            })
        },
        getUserList() {
            userList({
                nickName: this.choose.nickName
            }).then((res) => {
                this.searchList = res.data.rows
            })
        },
        search(type) {
            if (type == 0) {
                this.getUserList()
            } else {
                this.getRoleList()
            }
        },
        chooseList(chooseInfo) {
            let childData = {
                id: '',
                index: this.parentData.index,
                name: ''
            }
            if (this.parentData.type == 0) {
                childData.id = chooseInfo.userId
                childData.name = chooseInfo.nickName

            } else {
                childData.id = chooseInfo.roleId
                childData.name = chooseInfo.roleName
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

        .name {
            flex: 1;
            text-align: center;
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