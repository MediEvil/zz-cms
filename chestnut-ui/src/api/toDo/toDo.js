import request from '@/utils/request'

// 待办事项列表
export function toDolist(data) {
  return request({
    url: '/cms/todo/list',
    method: 'get',
    params: data,
  })
}

// 待办事项批量操作 (approveOperate 2 通过  3  终止)
export function batchApprove(data) {
  return request({
    url: '/cms/todo/batchApprove',
    method: 'post',
    data: data,
  })
}

// 我的申请列表
export function myApplicationList(data) {
  return request({
    url: '/cms/todo/myApplication',
    method: 'get',
    params: data,
  })
}

// 我的申请退回
export function applyReturn(data) {
  return request({
    url: '/cms/todo/applyReturn',
    method: 'post',
    data: data,
  })
}

// 已办事项列表
export function finishApproveList(data) {
  return request({
    url: '/cms/todo/finishApprove',
    method: 'get',
    params: data,
  })
}

// 退回事项列表
export function returnApproveList(data) {
  return request({
    url: '/cms/todo/returnApprove',
    method: 'get',
    params: data,
  })
}

// 我的信息列表
export function myContentList(data) {
  return request({
    // url: '/cms/todo/myContentList',
    url: '/cms/content/list',
    method: 'get',
    params: data,
  })
}

// 流程跟踪
export function approveTrack(contentApproveId) {
  return request({
    url: '/cms/todo/approveTrack?contentApproveId=' + contentApproveId,
    method: 'get',
  })
}

// 处理详情
export function approveInfo(contentApproveId) {
  return request({
    url: '/cms/todo/approveInfo?contentApproveId=' + contentApproveId,
    method: 'get',
  })
}

// 获取操作人列表
export function getNodeUser(contentApproveId, nodeLevel) {
  return request({
    url: '/cms/todo/getNodeUser?contentApproveId=' + contentApproveId + '&nodeLevel=' + nodeLevel,
    method: 'get',
  })
}

// 流程处理
export function doApproveNew(data) {
  return request({
    url: '/cms/todo/doApproveNew',
    method: 'post',
    data: data,
  })
}

// 重新申请
export function reApprove(data) {
  return request({
    url: '/cms/content/reApprove',
    method: 'post',
    data: data,
  })
}

// 管理事宜列表
export function approveManagementList(data) {
  return request({
    url: '/cms/todo/approveManagementList',
    method: 'get',
    params: data,
  })
}
