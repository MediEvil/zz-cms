import request from '@/utils/request'

// 获取已经分享的站点
export function getSelectedSite(catalogId, type) {
    return request({
        url: '/contentcore/copyAuth/' + catalogId + '/' + type,
        method: 'get',
    })
}

// 提交分享
export function adddShare(data) {
    return request({
        url: '/contentcore/copyAuth',
        method: 'post',
        data: data
    })
}