import { useEffect, useState } from 'react';
import api from '../api/axios';

export default function MyBookings() {
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [cancellingId, setCancellingId] = useState(null);

  const loadBookings = async () => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.get('/bookings/me');
      setBookings(data);
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to load bookings');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadBookings();
  }, []);

  const handleCancel = async (id) => {
    if (!window.confirm('Cancel this booking?')) return;
    setCancellingId(id);
    setError('');
    try {
      await api.delete(`/bookings/${id}`);
      await loadBookings();
    } catch (err) {
      setError(err.response?.data?.error || 'Cancellation failed');
    } finally {
      setCancellingId(null);
    }
  };

  if (loading) {
    return (
      <main className="page">
        <p>Loading bookings...</p>
      </main>
    );
  }

  return (
    <main className="page">
      <h1>My Bookings</h1>
      {error ? <p className="alert alert-error">{error}</p> : null}

      {bookings.length === 0 ? (
        <p className="empty-state">You have no bookings yet.</p>
      ) : (
        <section className="booking-list">
          {bookings.map((booking) => (
            <article key={booking.id} className="card booking-card">
              <header>
                <h2>{booking.trainName}</h2>
                <span className={`status-badge status-${booking.status.toLowerCase()}`}>
                  {booking.status}
                </span>
              </header>
              <p>PNR: {booking.pnr}</p>
              <p>Seat: {booking.seatNumber}</p>
              <p>
                {booking.source} → {booking.destination}
              </p>
              <p>Date: {booking.journeyDate}</p>
              <p>
                Passenger: {booking.passengerName} ({booking.passengerAge})
              </p>
              {booking.status === 'CONFIRMED' ? (
                <button
                  type="button"
                  className="btn btn-danger"
                  disabled={cancellingId === booking.id}
                  onClick={() => handleCancel(booking.id)}
                >
                  {cancellingId === booking.id ? 'Cancelling...' : 'Cancel Booking'}
                </button>
              ) : null}
            </article>
          ))}
        </section>
      )}
    </main>
  );
}
