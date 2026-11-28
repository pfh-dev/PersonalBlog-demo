import request from '@/util/request.js'

//注册
export const userRegisterService = (registerData) => {
    const params = new URLSearchParams()
    for (let key in registerData) {       //转换成表单对象
        params.append(key, registerData[key])
    }
    return request.post('/user/register', params);
}

//登录
export const userLoginService = (loginData) => {
    const params = new URLSearchParams();
    for (let key in loginData) {      //转换成表单对象
        params.append(key, loginData[key]);
    }
    return request.post('/user/login', params);
}

//获取用户详细信息
export const userInfoService = () => {
    return request.get('/user/userInfo')
}

//修改用户个人信息
export const userUpdateService = (userInfoData) => {
    return request.put('/user/update', userInfoData)
}

//修改用户个人头像
export const userAvatarUpdateService = (avatarUrl) => {
    return request.patch('/user/updateAvatar?avatarUrl=' + encodeURIComponent(avatarUrl))
}

//修改密码
export const userUpdatePwdService = (pwdData) => {
    return request.patch('/user/updatePwd', pwdData)
}
