import request from '@/utils/request'

// 查询内容列表
export function getContentList(query) {
  return request({
    url: '/cms/content/list',
    method: 'get',
    params: query,
  })
}

export function pullListData(query) {
  return request({
    url: '/cms/content/pullListData',
    method: 'get',
    params: query,
  })
}

// 初始化内容编辑数据
export function getInitContentEditorData(catalogId, contentType, contentId) {
  return request({
    url: '/cms/content/init/' + catalogId + '/' + contentType + '/' + contentId,
    method: 'get',
  })
}

// 新增内容
export function addContent(data) {
  return request({
    url: '/cms/content?contentType=' + data.contentType,
    method: 'post',
    data: data,
  })
}

// 修改内容
export function saveContent(data) {
  return request({
    url: '/cms/content?contentType=' + data.contentType,
    method: 'put',
    data: data,
  })
}

// 删除内容
export function delContent(data) {
  return request({
    url: '/cms/content',
    method: 'delete',
    data: data,
  })
}

// 发布内容
export function publishContent(data) {
  return request({
    url: '/cms/content/publish',
    method: 'post',
    data: data,
  })
}

// 锁定内容
export function lockContent(contentId) {
  return request({
    url: '/cms/content/lock/' + contentId,
    method: 'post',
  })
}

// 解锁内容
export function unLockContent(contentId) {
  return request({
    url: '/cms/content/unlock/' + contentId,
    method: 'post',
  })
}

export function createIndexes(contentId) {
  return request({
    url: '/cms/search/build/' + contentId,
    method: 'post',
  })
}

export function copyContent(data) {
  return request({
    url: '/cms/content/copy',
    method: 'post',
    data: data,
  })
}

export function moveContent(data) {
  return request({
    url: '/cms/content/move',
    method: 'post',
    data: data,
  })
}

export function setTopContent(data) {
  return request({
    url: '/cms/content/set_top',
    method: 'post',
    data: data,
  })
}

export function cancelTopContent(data) {
  return request({
    url: '/cms/content/cancel_top',
    method: 'post',
    data: data,
  })
}

export function sortContent(data) {
  return request({
    url: '/cms/content/sort',
    method: 'post',
    data: data,
  })
}

export function offlineContent(data) {
  return request({
    url: '/cms/content/offline',
    method: 'post',
    data: data,
  })
}

export function toPublishContent(contentIds) {
  return request({
    url: '/cms/content/to_publish',
    method: 'post',
    data: contentIds,
  })
}

// 提交审批
export function toSubmitApprove(data) {
  return request({
    url: '/cms/content/approve',
    method: 'post',
    data: data,
  })
}

export function archiveContent(data) {
  return request({
    url: '/cms/content/archive',
    method: 'post',
    data: data,
  })
}

export function addContentAttribute(data) {
  return request({
    url: '/cms/content/attr',
    method: 'post',
    data: data,
  })
}

export function removeContentAttribute(data) {
  return request({
    url: '/cms/content/attr',
    method: 'delete',
    data: data,
  })
}

//导出模版
export function importTemplate() {
  return request({
    url: '/cms/content/importTemplate',
    method: 'get',
  })
}

//导入
export function importData(data) {
  return request({
    url: '/cms/content/importData',
    method: 'post',
    data: data,
  })
}

//导出
export function download(data) {
  return request({
    url: '/cms/content/download',
    method: 'post',
    data: data,
    responseType: 'blob',
  })
}

// 提交呈送
export function submitShare(data) {
  return request({
    url: '/cms/content/SubmitContent',
    method: 'post',
    data: data,
  })
}

// 提交接受
export function submitAccept(data) {
  return request({
    url: '/cms/content/pullContent',
    method: 'post',
    data: data,
  })
}

//行内直接分享
export function submissionTrace(query) {
  return request({
    url: '/cms/content/submissionTrace',
    method: 'get',
    params: query,
  })
}

// 标题查重
export function checkRepeat(query) {
  return request({
    url: '/cms/content/checkRepeat',
    method: 'get',
    params: query,
  })
}

export function getUserList(query) {
  return request({
    url: '/cms/content/getUserList',
    method: 'get',
    params: query,
  })
}

// 痕迹列表
export function getTraceList(query) {
  return request({
    url: '/monitor/operlog/listByContentId',
    method: 'get',
    params: query,
  })
}
// 合并
export function mergeContentEditor(data) {
  return request({
    url: '/cms/content/mergeContentEditor',
    method: 'post',
    data: data,
  })
}

// 批量申请
export function batchApplyFor(data) {
  return request({
    url: '/cms/content/approve',
    method: 'post',
    data: data,
  })
}

// 文件下载
export function downLoad(data) {
  return request({
    url: '/cms/resource/downloadFile',
    method: 'get',
    params: data,
  })
}

// 获取录入人信息
export function getInfoById(userId) {
  return request({
    url: '/system/user/getInfoById',
    method: 'get',
    params: userId,
  })
}

// 转移的栏目树
export function transferTreeData(data) {
  return request({
    url: '/cms/catalog/transferTreeData',
    method: 'get',
    params: data,
  })
}

// 获取排序列表
export function getSortlist(data) {
  return request({
    url: '/cms/content/listSort',
    method: 'get',
    params: data,
  })
}

// 按条件排序
export function reorder(data) {
  return request({
    url: '/cms/content/Reorder',
    method: 'post',
    data: data,
  })
}

// 排序
export function sortByContents(data) {
  return request({
    url: '/cms/content/sortByContents',
    method: 'post',
    data: data,
  })
}

// 删除（新）
export function deleteContent(data) {
  return request({
    url: '/cms/content',
    method: 'delete',
    data: data,
  })
}

// 查询是否有审核
export function getApproveByCatalogId(catalogId) {
  return request({
    url: '/cms/approve/getApproveByCatalogId/' + catalogId,
    method: 'get',
  })
}

// 查看权限
export function getUserRole(siteId) {
  return request({
    url: '/system/role/getUserRole?siteId=' + siteId,
    method: 'get',
  })
}
