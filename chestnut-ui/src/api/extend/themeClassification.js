import request from '@/utils/request'

export function getThemeList(data) {
  return request({
    url: '/cms/informationDisclosure/theme/list',
    method: 'get',
    params: data,
  })
}

export function addThemeList(data) {
  return request({
    url: '/cms/informationDisclosure/theme',
    method: 'post',
    data: data,
  })
}

export function editThemeList(data) {
  return request({
    url: '/cms/informationDisclosure/theme',
    method: 'put',
    data: data,
  })
}

export function deleteThemeList(themeId) {
  return request({
    url: `/cms/informationDisclosure/theme/${themeId}`,
    method: 'delete',
  })
}

export function themeListDetail(themeId) {
  return request({
    url: `/cms/informationDisclosure/theme/getInfo/${themeId}`,
    method: 'get',
  })
}
