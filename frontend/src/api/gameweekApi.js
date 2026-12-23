import api from './api'

export async function getGameweekResults(season, matchday) {

    const response = await api.get(
        `/gameweeks/${season}/${matchday}/results`
    )

    return response.data
}