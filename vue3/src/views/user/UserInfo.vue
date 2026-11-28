<script setup>
import { ref } from 'vue'
import {userUserInfoStore} from '@/stores/userInfo.js';
import { ElMessage } from 'element-plus';
import { userUpdateService } from '@/api/user.js'
//用户数据模型
const userInfoStore = userUserInfoStore();

//用户数据表单
const userInfo = ref({...userInfoStore.info})

//表单校验
const rules = {
    nickname:[
        {required: true,message:'请输入用户名名称',trigger:'blur'},
        {pattern:/^\S{2,10}$/,message:'昵称必须是2-10位非空字符',trigger:'blur'}
    ],
    email:[
        {required: true,message:'请输入邮箱',trigger:'blur'},
        {type:'email',message:'邮箱格式不对',trigger:'blur'}
    ]
}

//修改用户个人信息
const updateUserInfo = async () => {
    let result = await userUpdateService(userInfo.value);
    ElMessage.success(result.message ? result.message : '修改成功');
    userInfoStore.setInfo(userInfo.value)
}

</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>基本资料</span>
            </div>
        </template>
        <el-row>
            <el-col :span="12">
                <el-form :model="userInfo" :rules="rules" label-width="100px" size="large">
                    <el-form-item label="登录名称">
                        <el-input  disabled v-model="userInfo.username"></el-input>
                    </el-form-item>
                    <el-form-item label="用户昵称" prop="nickname">
                        <el-input  v-model="userInfo.nickname"></el-input>
                    </el-form-item>
                    <el-form-item label="用户邮箱" prop="email">
                        <el-input  v-model="userInfo.email"></el-input>
                    </el-form-item>
                    <el-form-item>
                        <el-button type="primary" @click="updateUserInfo">提交修改</el-button>
                    </el-form-item>
                </el-form>
            </el-col>
        </el-row>
    </el-card>
</template>