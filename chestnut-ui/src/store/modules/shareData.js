const shareData = {
    state: {
        catalogId: '',
    },
    mutations: {
        SET_DATA(state, catalogId) {
            state.catalogId = catalogId; // 设置共享数据的值
        },
    },
}
export default shareData