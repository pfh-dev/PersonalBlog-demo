import { defineStore } from "pinia";
import { ref } from "vue";


export const userUserInfoStore = defineStore('userInfo',() => {
    
    const info = ref({})    //获取


    const setInfo = (newInfo) => {  //修改
        info.value = newInfo
    }


    const removeInfo = () => {      //删除
        info.value = {}
    }

    return {info,setInfo,removeInfo}

},{persist:true})

export default userUserInfoStore;