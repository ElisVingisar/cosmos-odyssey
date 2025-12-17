import './App.css'
import { useState } from 'react'
import { createReservation, fetchReservations, searchRoutes } from './api'

function App() {
  const [fromPlanet, setFromPlanet] = useState('')
  const [toPlanet, setToPlanet] = useState('')
  const [routes, setRoutes] = useState([])
  const [selectedRoute, setSelectedRoute] = useState(null)
  const [sortBy, setSortBy] = useState('price') // 'price', 'time', 'distance'
  const [filterCompany, setFilterCompany] = useState('')
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [priceListInfo, setPriceListInfo] = useState(null)
  const [reservations, setReservations] = useState([])
  const [status, setStatus] = useState(null)
  const [isBooking, setIsBooking] = useState(false)
  const [isSearching, setIsSearching] = useState(false)

  const planets = [
    'Mercury',
    'Venus',
    'Earth',
    'Mars',
    'Jupiter',
    'Saturn',
    'Uranus',
    'Neptune',
  ]

  const selectedRouteDetails = routes.find(
    (route) => route.routeNumber === selectedRoute
  )

  const isPriceListExpired = priceListInfo
    ? new Date(priceListInfo.validUntil) < new Date()
    : false

  const loadReservations = async () => {
    try {
      const data = await fetchReservations()
      setReservations(data)
    } catch (error) {
      console.error(error)
      setStatus({
        type: 'error',
        text: 'Could not load reservations.',
      })
    }
  }

  const handleSearch = async () => {
    setStatus(null)
    if (!fromPlanet || !toPlanet) {
      alert('Please select both planets')
      return
    }

    if (fromPlanet === toPlanet) {
      alert('Origin and destination planets must be different')
      return
    }

    try {
      setIsSearching(true)
      const fetchedRoutes = await searchRoutes(fromPlanet, toPlanet)
      setRoutes(fetchedRoutes)
      setSelectedRoute(null)

      if (fetchedRoutes.length > 0) {
        const { priceListId, priceListValidUntil } = fetchedRoutes[0]
        const info = {
          id: priceListId,
          validUntil: priceListValidUntil,
        }
        setPriceListInfo(info)
        await loadReservations()
      } else {
        setPriceListInfo(null)
        setReservations([])
      }
    } catch (error) {
      console.error(error)
      setStatus({
        type: 'error',
        text: error.message || 'Failed to fetch routes.',
      })
    } finally {
      setIsSearching(false)
    }
  }

  const handleReserve = async () => {
    setStatus(null)

    if (!selectedRouteDetails) {
      setStatus({ type: 'error', text: 'Please select a route to reserve.' })
      return
    }

    if (!firstName.trim() || !lastName.trim()) {
      setStatus({ type: 'error', text: 'Add your first and last name.' })
      return
    }

    if (!priceListInfo) {
      setStatus({
        type: 'error',
        text: 'No pricelist attached to these routes. Search again.',
      })
      return
    }

    setIsBooking(true)
    try {
      const savedReservation = await createReservation({
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        fromPlanet,
        toPlanet,
        routeNumber: selectedRouteDetails.routeNumber,
        priceListId: priceListInfo.id,
      })

      setStatus({
        type: 'success',
        text: `Reserved ${savedReservation.routePath} for ${savedReservation.firstName} ${savedReservation.lastName}.`,
      })

      setFirstName('')
      setLastName('')
      setSelectedRoute(null)
      await loadReservations()
    } catch (error) {
      console.error(error)
      setStatus({
        type: 'error',
        text: error.message || 'Reservation failed.',
      })
    } finally {
      setIsBooking(false)
    }
  }

  const allCompanies = [
    ...new Set(routes.flatMap((route) => route.companiesUsed || [])),
  ].sort()

  const filteredAndSortedRoutes = routes
    .filter((route) => {
      if (!filterCompany) return true
      return route.companiesUsed && route.companiesUsed.includes(filterCompany)
    })
    .sort((a, b) => {
      if (sortBy === 'price') {
        return a.totalPrice - b.totalPrice
      } else if (sortBy === 'time') {
        return a.totalTravelTimeMs - b.totalTravelTimeMs
      } else if (sortBy === 'distance') {
        return a.totalDistance - b.totalDistance
      }
      return 0
    })

  const formatHours = (ms = 0) => ((ms || 0) / 3600000).toFixed(1)
  const formatDateTime = (value) =>
    value ? new Date(value).toLocaleString() : 'N/A'
  const formatDateShort = (value) =>
    value
      ? new Date(value).toLocaleString(undefined, {
          month: 'short',
          day: 'numeric',
          hour: '2-digit',
          minute: '2-digit',
        })
      : 'N/A'

  return (
    <div className="app">
      <header className="header">
        <h1>Cosmos Odyssey</h1>
        <p className="muted">
          Pick your planets, compare routes, and reserve the one that works best for you.
        </p>
      </header>

      {priceListInfo && (
        <div className={`info-banner ${isPriceListExpired ? 'expired' : 'active'}`}>
          Pricelist valid until {new Date(priceListInfo.validUntil).toLocaleString()}
          {isPriceListExpired && <span className="note">Expired — search again</span>}
        </div>
      )}

      <section className="panel">
        <div className="planet-selectors">
          <div className="selector-group">
            <label htmlFor="from-planet">From</label>
            <select
              id="from-planet"
              value={fromPlanet}
              onChange={(e) => setFromPlanet(e.target.value)}
            >
              <option value="">Select origin planet</option>
              {planets.map((planet) => (
                <option key={planet} value={planet}>
                  {planet}
                </option>
              ))}
            </select>
          </div>
          <div className="selector-group">
            <label htmlFor="to-planet">To</label>
            <select
              id="to-planet"
              value={toPlanet}
              onChange={(e) => setToPlanet(e.target.value)}
            >
              <option value="">Select destination planet</option>
              {planets.map((planet) => (
                <option key={planet} value={planet}>
                  {planet}
                </option>
              ))}
            </select>
          </div>
          <button className="primary" onClick={handleSearch} disabled={isSearching}>
            {isSearching ? 'Searching...' : 'Search routes'}
          </button>
        </div>

        <div className="controls">
          <div className="sort-controls">
            <span>Sort by:</span>
            <button
              className={sortBy === 'price' ? 'active' : ''}
              onClick={() => setSortBy('price')}
            >
              Price
            </button>
            <button
              className={sortBy === 'time' ? 'active' : ''}
              onClick={() => setSortBy('time')}
            >
              Time
            </button>
            <button
              className={sortBy === 'distance' ? 'active' : ''}
              onClick={() => setSortBy('distance')}
            >
              Distance
            </button>
          </div>

          <div className="filter-controls">
            <label htmlFor="company-filter">Company:</label>
            <select
              id="company-filter"
              value={filterCompany}
              onChange={(e) => setFilterCompany(e.target.value)}
            >
              <option value="">All</option>
              {allCompanies.map((company) => (
                <option key={company} value={company}>
                  {company}
                </option>
              ))}
            </select>
          </div>
        </div>
      </section>

      {status && <div className={`status ${status.type}`}>{status.text}</div>}

      {routes.length > 0 ? (
        <>
          <div className="routes-header">
            <h2>Routes</h2>
            <span className="muted small">
              {filteredAndSortedRoutes.length} option
              {filteredAndSortedRoutes.length === 1 ? '' : 's'} found
            </span>
          </div>

          <div className="routes-list">
            {filteredAndSortedRoutes.map((route) => (
              <div
                key={route.routeNumber}
                className={`route-card ${
                  selectedRoute === route.routeNumber ? 'selected' : ''
                }`}
              >
                <div className="route-header">
                  <div>
                    <p className="muted small">Route {route.routeNumber}</p>
                    <p className="path">{route.path}</p>
                  </div>
                  <div className="stats">
                    <span>€{route.totalPrice.toLocaleString()}</span>
                    <span>{formatHours(route.totalTravelTimeMs)} hrs</span>
                    <span>{route.totalDistance.toLocaleString()} km</span>
                  </div>
                </div>

                <div className="segment-timeline">
                  {route.legTimings && route.legTimings.length > 0 ? (
                    route.legTimings.map((segment, idx) => (
                      <div key={`${route.routeNumber}-${idx}`} className="segment-row">
                        <div>
                          <strong>
                            {segment.from} → {segment.to}
                          </strong>
                          <div className="muted small">
                            {segment.companyName || 'Unknown company'}
                          </div>
                        </div>
                        <div className="segment-times">
                          <span>{formatDateShort(segment.departureTime)}</span>
                          <span className="segment-arrow">→</span>
                          <span>{formatDateShort(segment.arrivalTime)}</span>
                        </div>
                      </div>
                    ))
                  ) : (
                    <p className="muted small">
                      Departure: {formatDateTime(route.departureTime)} • Arrival:{' '}
                      {formatDateTime(route.arrivalTime)}
                    </p>
                  )}
                </div>

                <div className="route-meta">
                  <span>
                    Stops: <strong>{route.stops}</strong>
                  </span>
                  <span className="muted small">
                    {route.companiesUsed && route.companiesUsed.length > 0
                      ? route.companiesUsed.join(', ')
                      : 'No carriers listed'}
                  </span>
                </div>

                <button
                  className="secondary"
                  onClick={() => setSelectedRoute(route.routeNumber)}
                >
                  {selectedRoute === route.routeNumber ? 'Selected' : 'Select this route'}
                </button>

                {selectedRoute === route.routeNumber && (
                  <div className="inline-reservation">
                    <p className="muted small">Reserve this route</p>
                    <div className="name-inputs">
                      <input
                        type="text"
                        placeholder="First name"
                        value={firstName}
                        onChange={(e) => setFirstName(e.target.value)}
                      />
                      <input
                        type="text"
                        placeholder="Last name"
                        value={lastName}
                        onChange={(e) => setLastName(e.target.value)}
                      />
                    </div>
                    <button
                      className="primary"
                      onClick={handleReserve}
                      disabled={
                        isBooking ||
                        !firstName.trim() ||
                        !lastName.trim() ||
                        isPriceListExpired
                      }
                    >
                      {isPriceListExpired
                        ? 'Pricelist expired'
                        : isBooking
                        ? 'Reserving...'
                        : 'Reserve route'}
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>

          <div className="panel reservations">
            <h3>
              All current reservations{' '}
              {reservations.length > 0 && `(${reservations.length})`}
            </h3>
            <p className="muted small">
              Stored while each reservation&apos;s pricelist stays among the last 15.
            </p>

            {reservations.length === 0 && (
              <p className="muted">No reservations yet.</p>
            )}

            {reservations.map((reservation) => (
              <div key={reservation.id} className="reservation-row">
                <div>
                  <strong>
                    {reservation.firstName} {reservation.lastName}
                  </strong>
                  <p className="muted small">{reservation.routePath}</p>
                  <p className="muted small">
                    {reservation.companiesUsed?.join(', ') || 'N/A'}
                  </p>
                </div>
                <div className="reservation-meta">
                  <div className="reservation-price">
                    €
                    {reservation.totalPrice.toLocaleString(undefined, {
                      minimumFractionDigits: 2,
                      maximumFractionDigits: 2,
                    })}
                  </div>
                  <div className="muted small">
                    {formatHours(reservation.totalTravelTimeMs)} hrs
                  </div>
                </div>
              </div>
            ))}
          </div>
        </>
      ) : (
        <div className="panel empty">
          <h3>Ready to search?</h3>
          <p className="muted">
            Pick an origin and destination to see available routes.
          </p>
        </div>
      )}
    </div>
  )
}

export default App
