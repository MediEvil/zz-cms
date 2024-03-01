import request from '@/utils/request'

// 站点目录TreeData
export function getDirectoryTreeData() {
  return request({
    url: '/cms/resourceClass/getTreeData',
    method: 'get',
  })
}
// 获取指定目录下文件
// export function getResourceList(classId = 0) {
//   return request({
//     url: '/cms/resourceClass/getRecords?classId=' + classId,
//     method: 'get',
//   })
// }
// 通过路径获取列表
export function getRecordsByClassPath(classPath) {
  return request({
    url: '/cms/resourceClass/getRecordsByClassPath?classPath=' + classPath,
    method: 'get',
  })
}
// 搜索列表
export function searchRecords(data) {
  return request({
    url: '/cms/resourceClass/searchRecords',
    method: 'get',
    params: data,
  })
}

// 新增
export function addFile(data) {
  return request({
    url: '/cms/resource',
    method: 'post',
    data: data,
    timeout: 60000,
  })
}

// 删除
export function deleteType(data) {
  return request({
    url: '/cms/resourceClass/delete',
    method: 'post',
    data: data,
  })
}

// 删除
export function deleteFile(data) {
  return request({
    url: '/cms/resource',
    method: 'delete',
    data: data,
  })
}

// 修改
export function editFile(data) {
  return request({
    url: '/cms/resourceClass/editResourceOrClass',
    method: 'put',
    data: data,
  })
}

// 修改
export function editListFile(data) {
  return request({
    url: '/cms/resource/editResourceOrClass',
    method: 'put',
    data: data,
  })
}

// 移动
export function moveFile(data) {
  return request({
    url: '/cms/resourceClass/move',
    method: 'put',
    data: data,
  })
}

// 文件重命名
export function renameFile(data) {
  return request({
    url: '/cms/file/rename',
    method: 'post',
    data: data,
  })
}

// 获取文件内容
export function readFile(data) {
  return request({
    url: '/cms/file/read',
    method: 'post',
    data: data,
  })
}

// 获取资源列表
export function getResource(query) {
  return request({
    url: '/cms/resourceClass/getResource',
    method: 'get',
    params: query,
  })
}

// 获取资源列表
export function getResourceTypeList(query) {
  return request({
    url: '/cms/resourceClass/searchRecords',
    method: 'get',
    params: query,
  })
}

// 获取资源列表
export function getResourceList(query) {
  return request({
    url: '/cms/resource',
    method: 'get',
    params: query,
  })
}

// 回收站列表
export function recycleList(query) {
  return request({
    url: '/cms/resource/deletedList',
    method: 'get',
    params: query,
  })
}

// 新增分类
export function addResourceOrClass(data) {
  return request({
    url: '/cms/resourceClass/addResourceOrClass',
    method: 'post',
    data: data,
  })
}

// 清空还原回收站
export function restoreEmptyRecycleBin(data) {
  return request({
    url: '/cms/resource/restoreEmptyRecycleBin',
    method: 'post',
    data: data,
  })
}

// 批量还原
export function restoreRecycleBin(data) {
  return request({
    url: '/cms/resource/restoreRecycleBin',
    method: 'post',
    data: data,
  })
}

// 下次次数列表
export function getDownloadList(query) {
  return request({
    url: '/fileDownload/record/getResource',
    method: 'get',
    params: query,
  })
}

// 获取分类ID
export function getResourceClassId(query) {
  return request({
    url: '/cms/resourceClass/getRecords',
    method: 'get',
    params: query,
  })
}

// 获取分类数组数据 --下拉框
export function getClassOptions(query) {
  return request({
    url: '/cms/resourceClass/editorSearchRecords',
    method: 'get',
    params: query,
  })
}

// 文件下载
export function downLoadFile(data) {
  return request({
    url: '/fileDownload/record/add',
    method: 'post',
    data: data,
  })
}

// 文件类别下载
export function downLoad(data) {
  return request({
    url: '/cms/resource/downloadResource',
    method: 'get',
    params: data,
  })
}
