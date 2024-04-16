import request from '@/utils/request'

export function getBasicSetting() {
  return request({
    url: '/cms/informationDisclosure/basicSetting/getBasicSetting',
    method: 'get',
  })
}

export function SaveBasicSetting(data) {
  return request({
    url: '/cms/informationDisclosure/basicSetting',
    method: 'put',
    data: data,
  })
}
