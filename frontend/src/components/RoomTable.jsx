import StatusBadge from './StatusBadge';

export default function RoomTable({ rooms, onAllocate, onModify, onDeallocate }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Hostel</th>
            <th>Floor</th>
            <th>Room</th>
            <th>Status</th>
            <th>Occupant</th>
            <th className="right">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rooms.map((r) => (
            <tr key={r.id}>
              <td>{r.hostelName}</td>
              <td>{r.floor}</td>
              <td>{r.roomNumber}</td>
              <td><StatusBadge status={r.status} /></td>
              <td>
                {r.occupant ? (
                  <>
                    <strong>{r.occupant.rollNumber}</strong>
                    <div className="muted">{r.occupant.fullName}</div>
                  </>
                ) : (
                  <span className="muted">—</span>
                )}
              </td>
              <td className="right actions">
                {r.status === 'AVAILABLE' ? (
                  <button className="btn primary sm" onClick={() => onAllocate(r)}>Allocate</button>
                ) : (
                  <>
                    <button className="btn sm" onClick={() => onModify(r)}>Modify</button>
                    <button className="btn danger sm" onClick={() => onDeallocate(r)}>Deallocate</button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
