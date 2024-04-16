import request from '@/utils/request'

export function getGroupList(data) {
  return request({
    url: '/cms/informationDisclosure/group/list',
    method: 'get',
    params: data,
  })
}

export function addGroupList(data) {
  return request({
    url: '/cms/informationDisclosure/group',
    method: 'post',
    data: data,
  })
}

export function editGroupList(data) {
  return request({
    url: '/cms/informationDisclosure/group',
    method: 'put',
    data: data,
  })
}

export function deleteGroupList(groupId) {
  return request({
    url: `/cms/informationDisclosure/group/${groupId}`,
    method: 'delete',
  })
}

export function groupListDetail(groupId) {
  return request({
    url: `/cms/informationDisclosure/group/getInfo/${groupId}`,
    method: 'get',
  })
}
