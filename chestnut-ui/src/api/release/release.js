import request from '@/utils/request'

// 查询任务列表 参数  remake (查询的参数 字符串) isInProgress（true 是进行中的  false 失败任务）
export function list(data) {
  return request({
    url: '/cms/timedTaskRecord/List',
    method: 'get',
    params: data,
  })
}

// 删除任务
export function deleteByIds(data) {
  return request({
    url: '/cms/timedTaskRecord/deleteByIds',
    method: 'post',
    data: data,
  })
}

// 清空任务
export function clearTask() {
  return request({
    url: '/cms/timedTaskRecord/clearTask',
    method: 'get',
  })
}
