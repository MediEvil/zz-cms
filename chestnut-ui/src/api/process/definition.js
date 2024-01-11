import request from '@/utils/request'

// 列表
export function list(data) {
  return request({
    url: '/cms/approve/list',
    method: 'get',
    params: data,
  })
}

// 查看
export function reviewList(approveId) {
  return request({
    url: '/cms/approve/' + approveId,
    method: 'get',
  })
}

// 新增
export function addList(data) {
  return request({
    url: '/cms/approve',
    method: 'post',
    data: data,
  })
}

// 修改
export function editList(data) {
  return request({
    url: '/cms/approve/edit',
    method: 'put',
    data: data,
  })
}

// 角色搜索
export function roleList(data) {
  return request({
    url: '/cms/approve/roleList',
    method: 'get',
    params: data,
  })
}

// 用户搜索
export function userList(data) {
  return request({
    url: '/cms/approve/userList',
    method: 'get',
    params: data,
  })
}

// 冻结和启动
export function freezeList(data) {
  return request({
    url: '/cms/approve/freeze',
    method: 'put',
    data: data,
  })
}

// 删除
export function deleteList(approveId) {
  return request({
    url: '/cms/approve/' + approveId,
    method: 'delete',
  })
}
