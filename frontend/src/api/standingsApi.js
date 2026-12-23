import api from './api'

export async function getStandings(season) {

    const response = await api.get('/standings', {
        params: {
            season
        }
    })

    return response.data
}