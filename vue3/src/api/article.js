import request from '@/util/request.js'

//文章分类查询
export const articleCategoryListService = () => {
    return request.get('/category');
}

//添加文章分类
export const articleCategoryAddService = (categoryData) => {
    return request.post('/category', categoryData)
}

//修改文章分类
export const articleCategoryUpdateService = (categoryData) => {
    return request.put('/category', categoryData)
}

//删除文章分类
export const articleCategoryDeleteService = (id) => {
    return request.delete('/category?id=' + id)
}

//文章列表查询
export const articleListService = (params) => {
    return request.get('/article', { params: params })
}

//新增文章
export const articleAddService = (articleData) => {
    return request.post('/article', articleData)
}

//修改文章
export const articleUpdateService = (articleData) => {
    return request.put('/article', articleData)
}

//删除文章
export const articleDeleteService = (id) => {
    return request.delete('/article?id=' + id)
}
