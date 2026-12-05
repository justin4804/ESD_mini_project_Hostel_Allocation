import { useEffect, useState } from 'react';
import { getUnallocatedStudents } from '../api/hostelApi';
import useDebounce from '../hooks/useDebounce';
import { errorMessage } from '../utils/errorMessage';

/** Search box + list of students who currently have no room. Calls onChange(studentId). */
export default function StudentPicker({ value, onChange }) {
  const [search, setSearch] = useState('');
  const debounced = useDebounce(search, 300);
  const [options, setOptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError('');
    getUnallocatedStudents(debounced)
      .then((data) => !cancelled && setOptions(data))
      .catch((e) => !cancelled && setError(errorMessage(e)))
      .finally(() => !cancelled && setLoading(false));
    return () => { cancelled = true; };
  }, [debounced]);

  return (
    <div className="picker">
      <label>Student (only students without a room are listed)</label>
      <input
        type="text"
        placeholder="Search by roll number or name"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
      />
      {error && <div className="inline-error">{error}</div>}
      <select size={6} value={value ?? ''} onChange={(e) => onChange(Number(e.target.value))}>
        <option value="" disabled>— Select a student —</option>
        {options.map((s) => (
          <option key={s.id} value={s.id}>{s.rollNumber} — {s.fullName}</option>
        ))}
      </select>
      {!loading && !error && options.length === 0 && <div className="muted">No unallocated students found.</div>}
      {loading && <div className="muted">Loading students...</div>}
    </div>
  );
}
