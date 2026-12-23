import api from './api'

export async function getParticipants() {

    const response = await api.get('/admin/participants')

    return response.data
}

export async function updateMembershipStatus(id, membershipStatus) {

    const response = await api.patch(
        `/admin/participants/${id}/status`,
        { membershipStatus }
    )

    return response.data
}

export async function synchroniseFootballData() {

    const response = await api.post('/admin/football/sync')

    return response.data
}