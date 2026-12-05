import { useState } from 'react';
import Modal from './Modal';
import StudentPicker from './StudentPicker';
import RoomPicker from './RoomPicker';
import { modifyAllocation } from '../api/hostelApi';
import { errorMessage } from '../utils/errorMessage';
import { useToast } from './Toast';

export default function ModifyRoomModal({ room, onClose, onDone, onStale }) {
  const toast = useToast();
  const [mode, setMode] = useState('replace');          // 'replace' | 'move'
  const [studentId, setStudentId] = useState(null);
  const [targetRoomId, setTargetRoomId] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const ready = mode === 'replace' ? studentId != null : targetRoomId != null;

  const changeMode = (m) => {
    setMode(m);
    setError('');
  };

  const submit = async () => {
    setBusy(true);
    setError('');
    try {
      const body = mode === 'replace'
        ? { roomId: room.id, newStudentId: studentId }
        : { roomId: room.id, targetRoomId };
      await modifyAllocation(body);
      toast.success(mode === 'replace' ? 'Occupant replaced.' : 'Student moved to the new room.');
      onDone();
    } catch (e) {
      setError(errorMessage(e));
      const status = e.response?.status;
      if (status === 404 || status === 409) onStale?.();
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      title={`Modify ${room.hostelName} — Room ${room.roomNumber}`}
      onClose={busy ? () => {} : onClose}
      footer={
        <>
          <button className="btn" onClick={onClose} disabled={busy}>Cancel</button>
          <button className="btn primary" onClick={submit} disabled={busy || !ready}>
            {busy ? 'Saving...' : 'Save changes'}
          </button>
        </>
      }
    >
      <p className="muted">
        Current occupant: <strong>{room.occupant?.rollNumber}</strong> — {room.occupant?.fullName}
      </p>

      <div className="radio-row">
        <label>
          <input type="radio" checked={mode === 'replace'} onChange={() => changeMode('replace')} />
          Replace occupant with another student
        </label>
        <label>
          <input type="radio" checked={mode === 'move'} onChange={() => changeMode('move')} />
          Move current occupant to another room
        </label>
      </div>

      {mode === 'replace'
        ? <StudentPicker value={studentId} onChange={setStudentId} />
        : <RoomPicker value={targetRoomId} excludeId={room.id} onChange={setTargetRoomId} />}

      {error && <div className="inline-error">{error}</div>}
    </Modal>
  );
}
