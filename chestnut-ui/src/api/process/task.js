import request from '@/utils/request'

// 查询task列表
export function list(query) {
  return request({
    url: '/cms/waitForApprove/list',
    method: 'get',
    params: query
  })
}

// 审批
export function doApprove(data) {
  return request({
    url: '/cms/waitForApprove/doApprove' ,
    method: 'post',
    data: data
  })
}




