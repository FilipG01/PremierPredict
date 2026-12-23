import api from './api'

export async function getPredictions(season, matchday) {
    const response = await api.get('/predictions', {
        params: {
            season,
            matchday
        }
    })

    return response.data
}

export async function createPrediction(fixtureId, prediction) {
    const response = await api.post(
        `/predictions/fixture/${fixtureId}`,
        prediction
    )

    return response.data
}

export async function updatePrediction(id, prediction) {
    const response = await api.put(
        `/predictions/${id}`,
        prediction
    )

    return response.data
}

export async function deletePrediction(id) {
    await api.delete(`/predictions/${id}`)
}