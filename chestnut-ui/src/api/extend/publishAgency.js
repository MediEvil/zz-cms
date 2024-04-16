import request from '@/utils/request'

export function getPublishAgencyList(data) {
  return request({
    url: '/cms/informationDisclosure/publishAgency/list',
    method: 'get',
    params: data,
  })
}

export function addPublishAgencyList(data) {
  return request({
    url: '/cms/informationDisclosure/publishAgency',
    method: 'post',
    data: data,
  })
}

export function editPublishAgencyList(data) {
  return request({
    url: '/cms/informationDisclosure/publishAgency',
    method: 'put',
    data: data,
  })
}

export function deletePublishAgencyList(publishAgencyId) {
  return request({
    url: `/cms/informationDisclosure/publishAgency/${publishAgencyId}`,
    method: 'delete',
  })
}

export function publishAgencyListDetail(publishAgencyId) {
  return request({
    url: `/cms/informationDisclosure/publishAgency/getInfo/${publishAgencyId}`,
    method: 'get',
  })
}
