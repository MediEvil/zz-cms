import request from '@/utils/request'

// 列表
export function listApprove(data) {
  return request({
    url: '/cms/approve/list',
    method: 'get',
    params: data,
  })
}

// 查看
export function getApprove(approveId) {
  return request({
    url: '/cms/approve/' + approveId,
    method: 'get',
  })
}

// 新增
export function addApprove(data) {
  return request({
    url: '/cms/approve',
    method: 'post',
    data: data,
  })
}

// 修改
export function editApprove(data) {
  return request({
    url: '/cms/approve/edit',
    method: 'put',
    data: data,
  })
}

// 状态切换
export function approveStatusSwitch(data) {
  return request({
    url: '/cms/approve/statusSwitch',
    method: 'put',
    data: data,
  })
}

// 删除
export function deleteApprove(approveId) {
  return request({
    url: '/cms/approve/' + approveId,
    method: 'delete',
  })
}

// 查询流程节点列表
export function getNode(approveId) {
  return request({
    url: '/cms/approve/getNode/' + approveId,
    method: 'get',
  })
}

// 新增流程节点
export function addApproveNode(data) {
  return request({
    url: '/cms/approve/addNode',
    method: 'put',
    data: data,
  })
}

// 编辑流程节点
export function editApproveNode(data) {
  return request({
    url: '/cms/approve/editNode',
    method: 'post',
    data: data,
  })
}

// 删除流程节点
export function deleteApproveNode(nodeId) {
  return request({
    url: '/cms/approve/deleteNode/' + nodeId,
    method: 'delete',
  })
}

// 查询用户
export function listUser(data) {
  return request({
    url: '/cms/approve/userList',
    method: 'get',
    params: data,
  })
}

// 查询角色
export function listRole(data) {
  return request({
    url: '/cms/approve/roleList',
    method: 'get',
    params: data,
  })
}
