import { useState } from 'react';
import { useLocation, useNavigate, useParams } from 'react-router-dom';
import api from '../api/axios';

export default function BookTicket() {
  const { trainId } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const train = location.state?.train;
  const journeyDate = location.state?.journeyDate;

  const [passengerName, setPassengerName] = useState('');
  const [passengerAge, setPassengerAge] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  if (!train || !journeyDate) {
    return (
      <main className="page">
        <p className="alert alert-error">Missing train details. Please search again.</p>
        <button type="button" className="btn btn-primary" onClick={() => navigate('/search')}>
          Back to Search
        </button>
      </main>
    );
  }

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await api.post('/bookings', {
        trainId: Number(trainId),
        journeyDate,
        passengerName,
        passengerAge: Number(passengerAge),
      });
      navigate('/booking-success', { state: { booking: data } });
    } catch (err) {
      setError(err.response?.data?.error || 'Booking failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <h1>Book Ticket</h1>
      <section className="card booking-summary">
        <h2>{train.trainName}</h2>
        <p>{train.trainNumber}</p>
        <p>
          {train.source} → {train.destination}
        </p>
        <p>Date: {journeyDate}</p>
        <p>Available seats: {train.availableSeats}</p>
      </section>

      {error ? <p className="alert alert-error">{error}</p> : null}

      <form className="card booking-form" onSubmit={handleSubmit}>
        <label htmlFor="passengerName">Passenger Name</label>
        <input
          id="passengerName"
          value={passengerName}
          onChange={(e) => setPassengerName(e.target.value)}
          required
          placeholder="Full name"
        />
        <label htmlFor="passengerAge">Passenger Age</label>
        <input
          id="passengerAge"
          type="number"
          min="1"
          max="120"
          value={passengerAge}
          onChange={(e) => setPassengerAge(e.target.value)}
          required
          placeholder="Age"
        />
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Booking...' : 'Confirm Booking'}
        </button>
      </form>
    </main>
  );
}
