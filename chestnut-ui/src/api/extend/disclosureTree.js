import request from '@/utils/request'

// 组配分类tree
export function getGroupTreeData() {
  return request({
    url: '/cms/informationDisclosure/group/getTreeData',
    method: 'get',
  })
}
// 节点tree
export function getNodeTreeData() {
  return request({
    url: '/cms/informationDisclosure/node/getTreeData',
    method: 'get',
  })
}
// 主题分类tree
export function getThemeTreeData() {
  return request({
    url: '/cms/informationDisclosure/theme/getTreeData',
    method: 'get',
  })
}
// 发布机构tree
export function getAgencyTreeData() {
  return request({
    url: '/cms/informationDisclosure/publishAgency/getTreeData',
    method: 'get',
  })
}
