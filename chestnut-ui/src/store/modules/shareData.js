const shareData = {
  state: {
    catalogId: '',
    resourceData: null,
  },
  mutations: {
    SET_DATA(state, catalogId) {
      state.catalogId = catalogId // 设置共享数据的值
    },
    SET_RESOURCE(state, data) {
      state.resourceData = data // 设置共享数据的值
    },
  },
}
export default shareData
