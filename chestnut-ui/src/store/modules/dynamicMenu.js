const state = {
  catalog: {
    id: '0',
    parentId: '',
    name: '无',
  },
  resource: {},
}

const mutations = {
  SET_CATALOG: (state, catalog) => {
    state.catalog = catalog
  },
  SET_RESOURCE: (state, resource) => {
    state.resource = resource
  },
}

const actions = {
  setCatalog({ commit }, catalog) {
    commit('SET_CATALOG', catalog)
  },
  setResource({ commit }, resource) {
    commit('SET_RESOURCE', resource)
  },
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
}
