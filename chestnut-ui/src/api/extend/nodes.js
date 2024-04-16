import request from '@/utils/request'

export function getNodesList(data) {
  return request({
    url: '/cms/informationDisclosure/node/list',
    method: 'get',
    params: data,
  })
}

export function addNodesList(data) {
  return request({
    url: '/cms/informationDisclosure/node',
    method: 'post',
    data: data,
  })
}

export function editNodesList(data) {
  return request({
    url: '/cms/informationDisclosure/node',
    method: 'put',
    data: data,
  })
}

export function deleteNodesList(nodeId) {
  return request({
    url: `/cms/informationDisclosure/node/${nodeId}`,
    method: 'delete',
  })
}

export function nodesListDetail(nodeId) {
  return request({
    url: `/cms/informationDisclosure/node/getInfo/${nodeId}`,
    method: 'get',
  })
}
