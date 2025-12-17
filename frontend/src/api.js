const API_URL = 'http://localhost:8080/api'

async function parseError(response, fallbackMessage) {
  const raw = await response.text()

  if (!raw) {
    return fallbackMessage
  }

  try {
    const data = JSON.parse(raw)
    return data.message || data.error || fallbackMessage
  } catch {
    return raw
  }
}

export async function searchRoutes(fromPlanet, toPlanet) {
  const response = await fetch(
    `${API_URL}/routes?from=${fromPlanet}&to=${toPlanet}`
  )
  
  if (!response.ok) {
    const message = await parseError(response, 'Failed to fetch routes')
    throw new Error(message)
  }
  
  return response.json()
}

export async function createReservation(reservationData) {
  const response = await fetch(`${API_URL}/reservations`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(reservationData),
  })

  if (!response.ok) {
    const message = await parseError(response, 'Failed to create reservation')
    throw new Error(message)
  }

  return response.json()
}

export async function fetchReservations(priceListId) {
  const url = priceListId
    ? `${API_URL}/reservations?priceListId=${priceListId}`
    : `${API_URL}/reservations`

  const response = await fetch(url)

  if (!response.ok) {
    const message = await parseError(response, 'Failed to fetch reservations')
    throw new Error(message)
  }

  return response.json()
}
