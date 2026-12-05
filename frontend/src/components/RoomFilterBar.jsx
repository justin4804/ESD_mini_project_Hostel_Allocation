export default function RoomFilterBar({ filters, hostelNames, floors, onChange, onReset }) {
  return (
    <div className="filter-bar">
      <div className="field">
        <label>Availability</label>
        <select value={filters.availability} onChange={(e) => onChange('availability', e.target.value)}>
          <option value="ALL">All</option>
          <option value="AVAILABLE">Available</option>
          <option value="ALLOCATED">Allocated</option>
        </select>
      </div>

      <div className="field">
        <label>Hostel</label>
        <select value={filters.hostelName} onChange={(e) => onChange('hostelName', e.target.value)}>
          <option value="">All hostels</option>
          {hostelNames.map((h) => <option key={h} value={h}>{h}</option>)}
        </select>
      </div>

      <div className="field">
        <label>Floor</label>
        <select value={filters.floor} onChange={(e) => onChange('floor', e.target.value)}>
          <option value="">All floors</option>
          {floors.map((f) => <option key={f} value={f}>{f}</option>)}
        </select>
      </div>

      <div className="field grow">
        <label>Search</label>
        <input
          type="text"
          placeholder="Room number, roll number or student name"
          value={filters.search}
          onChange={(e) => onChange('search', e.target.value)}
        />
      </div>

      <button className="btn" onClick={onReset}>Reset</button>
    </div>
  );
}
