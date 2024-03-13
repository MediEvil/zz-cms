import request from '@/utils/request'

export function getRecycleContentList(query) {
  return request({
    url: '/cms/content/recycle',
    method: 'get',
    params: query,
  })
}

// 还原
export function recoverRecycleContent(backupIds) {
  return request({
    url: '/cms/content/recycle/recover',
    method: 'post',
    data: backupIds,
  })
}

// 还原所有
export function recoverRecycleAllContent(data) {
  return request({
    url: '/cms/content/recycle/recoverAll',
    method: 'post',
    data: data,
  })
}
export function deleteRecycleContents(backupIds) {
  return request({
    url: '/cms/content/recycle',
    method: 'delete',
    data: backupIds,
  })
}

export function deleteRecycleAllContents(catalogId) {
  return request({
    url: '/cms/content/recycle/deleteAll?catalogId=' + catalogId,
    method: 'delete',
  })
}
