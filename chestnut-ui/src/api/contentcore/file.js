import request from '@/utils/request'

// 站点目录TreeData
export function getDirectoryTreeData() {
  return request({
    url: '/cms/resourceClass/getTreeData',
    method: 'get'
  })
}
// 获取指定目录下文件
export function getResourceList(classId = 0) {
  return request({
    url: '/cms/resourceClass/getRecords?classId=' + classId,
    method: 'get'
  })
}
// 通过路径获取列表
export function getRecordsByClassPath(classPath) {
  return request({
    url: '/cms/resourceClass/getRecordsByClassPath?classPath=' + classPath,
    method: 'get'
  })
}
// 搜索列表
export function searchRecords(data) {
  return request({
    url: '/cms/resourceClass/searchRecords',
    method: 'get',
    params: data
  })
}

// 新增
export function addFile(data) {
  return request({
    url: '/cms/resourceClass/addResourceOrClass',
    method: 'post',
    data: data
  })
}

// 删除
export function deleteFile(data) {
  return request({
    url: '/cms/resourceClass/delete',
    method: 'post',
    data: data
  })
}

// 修改
export function editFile(data) {
  return request({
    url: '/cms/resourceClass/editResourceOrClass',
    method: 'put',
    data: data
  })
}


// 移动
export function moveFile(data) {
  return request({
    url: '/cms/resourceClass/move',
    method: 'put',
    data: data
  })
}