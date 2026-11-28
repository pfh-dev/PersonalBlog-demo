import request from '@/util/request.js'

// 前台：已发布文章分页列表（可按分类、关键词筛选）
export const publicArticleListService = (params) => {
    return request.get('/article/public/list', { params: params })
}

// 前台：文章详情
export const publicArticleDetailService = (id) => {
    return request.get('/article/public/detail/' + id)
}

// 前台：分类列表（免登录）
export const publicCategoryListService = () => {
    return request.get('/category/public/list')
}
