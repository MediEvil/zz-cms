import request from '@/utils/request'

export function getStyle() {
  return request({
    url: '/cms/informationDisclosure/style/getStyle',
    method: 'get',
  })
}

export function saveStyle(data) {
  return request({
    url: '/cms/informationDisclosure/style',
    method: 'put',
    data: data,
  })
}
