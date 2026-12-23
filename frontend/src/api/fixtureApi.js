import api from './api'

export async function getCurrentGameweek() {
    const response = await api.get('/fixtures/current')

    return response.data
}

export async function getFixtures(season, matchday) {
    const response = await api.get('/fixtures', {
        params: {
            season,
            matchday
        }
    })

    return response.data
}

export async function getFixture(id) {
    const response = await api.get(`/fixtures/${id}`)

    return response.data
}