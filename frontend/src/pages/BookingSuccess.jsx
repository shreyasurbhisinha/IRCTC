import { useLocation, useNavigate } from 'react-router-dom';

export default function BookingSuccess() {
  const location = useLocation();
  const navigate = useNavigate();
  const booking = location.state?.booking;

  if (!booking) {
    return (
      <main className="page">
        <p className="alert alert-error">No booking details found.</p>
        <button type="button" className="btn btn-primary" onClick={() => navigate('/search')}>
          Search Trains
        </button>
      </main>
    );
  }

  return (
    <main className="page">
      <section className="card success-card">
        <h1>Booking Confirmed!</h1>
        <p className="status-badge">{booking.status}</p>
        <dl className="booking-details">
          <dt>PNR</dt>
          <dd>{booking.pnr}</dd>
          <dt>Seat Number</dt>
          <dd>{booking.seatNumber}</dd>
          <dt>Train</dt>
          <dd>
            {booking.trainName} ({booking.trainNumber})
          </dd>
          <dt>Route</dt>
          <dd>
            {booking.source} → {booking.destination}
          </dd>
          <dt>Journey Date</dt>
          <dd>{booking.journeyDate}</dd>
          <dt>Passenger</dt>
          <dd>
            {booking.passengerName}, age {booking.passengerAge}
          </dd>
        </dl>
        <section className="actions">
          <button type="button" className="btn btn-primary" onClick={() => navigate('/bookings')}>
            View My Bookings
          </button>
          <button type="button" className="btn btn-outline" onClick={() => navigate('/search')}>
            Book Another
          </button>
        </section>
      </section>
    </main>
  );
}
