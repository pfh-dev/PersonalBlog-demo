<script setup>
import { User, Lock } from '@element-plus/icons-vue'
import { nextTick, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { userRegisterService,userLoginService } from '@/api/user.js'
import { useRouter } from 'vue-router'
import { useTokenStore } from '@/stores/token.js'
//控制注册与登录表单的显示， 默认显示登录
const isRegister = ref(false)

//表单实例，用于提交前校验
const formRef = ref()

//登录表单的密码输入框，注册成功后自动聚焦
const pwdRef = ref()

//路由实例
const router = useRouter();

//token实例
const tokenStore = useTokenStore();

//数据模型
const registerData = ref({
    username:'',
    password:'',
    rePassword:''
})

//校验密码的函数
const checkRePassword = (rules,value,callback) => {
    if(value == '') {
        callback(new Error('请再次确认密码'))
    } else if(value !== registerData.value.password) {
        callback(new Error('两次密码不一致请重新输入'))
    } else {
        callback();
    }
}

//表单校验
const rules = ref({
    username:[
        {required:true,message:'请输入用户名',trigger:'blur'},
        {min:5,max:16, message:"用户名长度为5-16非空字符",trigger:'blur'}],
    password:[
        {required:true,message:'请输入密码',trigger:'blur'},
        {min:5,max:16, message:"密码长度为5-16非空字符",trigger:'blur'}
    ],
    rePassword:[
        {validator:checkRePassword,trigger:'blur'}
    ]
})

//注册接口
const register = async () => {
    try {
        await formRef.value.validate()
    } catch (e) {
        return  //表单校验未通过，直接返回
    }
    let result = await userRegisterService(registerData.value);
    ElMessage.success(result.message ? result.message : '注册成功，请使用新账号登录');

    // 注册成功后自动切回登录表单：保留用户名，清空密码，便于直接登录
    const username = registerData.value.username
    registerData.value = { username, password: '', rePassword: '' }
    isRegister.value = false
    await nextTick()
    // 新表单已挂载，清掉注册表单遗留的校验状态并聚焦密码框
    if (formRef.value) {
        formRef.value.clearValidate()
    }
    if (pwdRef.value) {
        pwdRef.value.focus()
    }
}

//登录接口
const login = async () => {
    try {
        await formRef.value.validate()
    } catch (e) {
        return
    }
    let result = await userLoginService(registerData.value);
    ElMessage.success(result.message ? result.message : '登录成功');
    //把获取到的token存入实例对象中
    tokenStore.setToken(result.data)
    router.push('/')
}

//清空登录注册表单
const clearRegisterData = () => {
    registerData.value = {
        username:'',
        password:'',
        rePassword:''
    }
}
</script>

<template>
    <el-row class="login-page">
        <el-col :span="12" class="bg"></el-col>
        <el-col :span="6" :offset="3" class="form">
            <!-- 注册表单 -->
            <el-form ref="formRef" size="large" autocomplete="off" v-if="isRegister" :model="registerData" :rules="rules">
                <el-form-item>
                    <h1>注册</h1>
                </el-form-item>
                <el-form-item prop="username">
                    <el-input :prefix-icon="User" placeholder="请输入用户名" v-model="registerData.username"></el-input>
                </el-form-item>
                <el-form-item prop="password">
                    <el-input :prefix-icon="Lock" type="password" placeholder="请输入密码"  v-model="registerData.password"></el-input>
                </el-form-item>
                <el-form-item prop="rePassword">
                    <el-input :prefix-icon="Lock" type="password" placeholder="请输入再次密码" v-model="registerData.rePassword"></el-input>
                </el-form-item>
                <!-- 注册按钮 -->
                <el-form-item>
                    <el-button class="button" type="primary" auto-insert-space @click="register" >
                        注册
                    </el-button>
                </el-form-item>
                <el-form-item class="flex">
                    <el-link type="info" :underline="false" @click="isRegister = false; clearRegisterData()">
                        ← 返回
                    </el-link>
                </el-form-item>
            </el-form>
            <!-- 登录表单 -->
            <el-form ref="formRef" size="large" autocomplete="off" v-else :model="registerData" :rules="rules">
                <el-form-item>
                    <h1>登录</h1>
                </el-form-item>
                <el-form-item prop="username">
                    <el-input :prefix-icon="User" placeholder="请输入用户名" v-model="registerData.username"></el-input>
                </el-form-item>
                <el-form-item prop="password">
                    <el-input ref="pwdRef" name="password" :prefix-icon="Lock" type="password"
                              placeholder="请输入密码" v-model="registerData.password"></el-input>
                </el-form-item>
                <el-form-item class="flex">
                    <div class="flex">
                        <span class="tip">账号由本人注册，登录状态 12 小时内有效</span>
                    </div>
                </el-form-item>
                <!-- 登录按钮 -->
                <el-form-item>
                    <el-button class="button" type="primary" auto-insert-space @click="login">登录</el-button>
                </el-form-item>
                <el-form-item class="flex">
                    <el-link type="info" :underline="false" @click="isRegister = true; clearRegisterData()">
                        注册 →
                    </el-link>
                </el-form-item>
                <el-form-item class="flex">
                    <el-link type="primary" :underline="false" @click="router.push('/blog')">
                        先去博客看看 →
                    </el-link>
                </el-form-item>
            </el-form>
        </el-col>
    </el-row>
</template>

<style lang="scss" scoped>
/* 样式 */
.login-page {
    height: 100vh;
    background-color: #fff;

    .bg {
        background: url('@/assets/logo2.png') no-repeat 60% center / 240px auto,
            url('@/assets/login_bg.jpg') no-repeat center / cover;
        border-radius: 0 20px 20px 0;
    }

    .form {
        display: flex;
        flex-direction: column;
        justify-content: center;
        user-select: none;

        .title {
            margin: 0 auto;
        }

        .button {
            width: 100%;
        }

        .flex {
            width: 100%;
            display: flex;
            justify-content: space-between;

            .tip {
                font-size: 12px;
                color: #909399;
            }
        }
    }
}
</style>