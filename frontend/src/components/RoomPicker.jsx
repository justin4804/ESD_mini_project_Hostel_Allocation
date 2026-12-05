import { useEffect, useState } from 'react';
import { listRooms } from '../api/hostelApi';
import useDebounce from '../hooks/useDebounce';
import { errorMessage } from '../utils/errorMessage';

/** Search box + list of AVAILABLE rooms (excluding excludeId). Calls onChange(roomId). */
export default function RoomPicker({ value, excludeId, onChange }) {
  const [search, setSearch] = useState('');
  const debounced = useDebounce(search, 300);
  const [options, setOptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError('');
    listRooms({ availability: 'AVAILABLE', search: debounced, page: 0, size: 50 })
      .then((data) => !cancelled && setOptions(data.content.filter((r) => r.id !== excludeId)))
      .catch((e) => !cancelled && setError(errorMessage(e)))
      .finally(() => !cancelled && setLoading(false));
    return () => { cancelled = true; };
  }, [debounced, excludeId]);

  return (
    <div className="picker">
      <label>Target room (only available rooms are listed)</label>
      <input
        type="text"
        placeholder="Search by room number"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
      />
      {error && <div className="inline-error">{error}</div>}
      <select size={6} value={value ?? ''} onChange={(e) => onChange(Number(e.target.value))}>
        <option value="" disabled>— Select a room —</option>
        {options.map((r) => (
          <option key={r.id} value={r.id}>{r.hostelName} — Room {r.roomNumber} (Floor {r.floor})</option>
        ))}
      </select>
      {!loading && !error && options.length === 0 && <div className="muted">No available rooms found.</div>}
      {loading && <div className="muted">Loading rooms...</div>}
    </div>
  );
}
