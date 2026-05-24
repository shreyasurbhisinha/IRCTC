import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';

function todayIso() {
  return new Date().toISOString().split('T')[0];
}

export default function Search() {
  const [source, setSource] = useState('Patna');
  const [destination, setDestination] = useState('Delhi');
  const [date, setDate] = useState(todayIso());
  const [trains, setTrains] = useState([]);
  const [searched, setSearched] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSearch = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    setSearched(false);
    try {
      const { data } = await api.get('/trains/search', {
        params: { source, destination, date },
      });
      setTrains(data);
      setSearched(true);
    } catch (err) {
      setError(err.response?.data?.error || 'Search failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <h1>Search Trains</h1>
      <p className="subtitle">Find trains between stations and check availability</p>

      <form className="search-form card" onSubmit={handleSearch}>
        <label htmlFor="source">From</label>
        <input
          id="source"
          value={source}
          onChange={(e) => setSource(e.target.value)}
          required
          placeholder="Source station"
        />
        <label htmlFor="destination">To</label>
        <input
          id="destination"
          value={destination}
          onChange={(e) => setDestination(e.target.value)}
          required
          placeholder="Destination station"
        />
        <label htmlFor="date">Journey Date</label>
        <input
          id="date"
          type="date"
          value={date}
          onChange={(e) => setDate(e.target.value)}
          required
        />
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Searching...' : 'Search Trains'}
        </button>
      </form>

      {error ? <p className="alert alert-error">{error}</p> : null}

      {searched && trains.length === 0 ? (
        <p className="empty-state">No trains found for this route on the selected date.</p>
      ) : null}

      <section className="train-list">
        {trains.map((train) => (
          <article key={train.trainId} className="train-card card">
            <header>
              <h2>{train.trainName}</h2>
              <span className="train-number">{train.trainNumber}</span>
            </header>
            <p>
              {train.source} → {train.destination}
            </p>
            <p>
              Departure: {train.departure?.slice(0, 5)} | Arrival: {train.arrival?.slice(0, 5)}
            </p>
            <p className="seats">
              {train.availableSeats} / {train.totalSeats} seats available
            </p>
            <button
              type="button"
              className="btn btn-primary"
              disabled={train.availableSeats === 0}
              onClick={() =>
                navigate(`/book/${train.trainId}`, {
                  state: { train, journeyDate: date },
                })
              }
            >
              {train.availableSeats === 0 ? 'Full' : 'Book Ticket'}
            </button>
          </article>
        ))}
      </section>
    </main>
  );
}
