import { useEffect, useState } from 'react';
import { getMyRoom } from '../api/hostelApi';
import Loader from '../components/Loader';
import EmptyState from '../components/EmptyState';
import StatusBadge from '../components/StatusBadge';
import { errorCode, errorMessage } from '../utils/errorMessage';

export default function MyRoomPage() {
  const [room, setRoom] = useState(null);
  const [loading, setLoading] = useState(true);
  const [noRoom, setNoRoom] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyRoom()
      .then(setRoom)
      .catch((e) => (errorCode(e) === 'NO_ROOM_ALLOCATED' ? setNoRoom(true) : setError(errorMessage(e))))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Loader text="Loading your room..." />;

  return (
    <>
      <h2>My Hostel Room</h2>
      {error && <div className="inline-error">{error}</div>}
      {noRoom && (
        <EmptyState title="No room allocated yet">
          You have not been allocated a hostel room. Please contact the Estate office.
        </EmptyState>
      )}
      {room && (
        <div className="card">
          <dl className="details">
            <dt>Hostel</dt><dd>{room.hostelName}</dd>
            <dt>Floor</dt><dd>{room.floor}</dd>
            <dt>Room number</dt><dd>{room.roomNumber}</dd>
            <dt>Status</dt><dd><StatusBadge status={room.status} /></dd>
          </dl>
        </div>
      )}
    </>
  );
}
