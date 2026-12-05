import { useState } from 'react';
import Modal from './Modal';
import StudentPicker from './StudentPicker';
import { allocateRoom } from '../api/hostelApi';
import { errorMessage } from '../utils/errorMessage';
import { useToast } from './Toast';

export default function AllocateRoomModal({ room, onClose, onDone, onStale }) {
  const toast = useToast();
  const [studentId, setStudentId] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const submit = async () => {
    setBusy(true);
    setError('');
    try {
      await allocateRoom({ roomId: room.id, studentId });
      toast.success(`Room ${room.roomNumber} (${room.hostelName}) allocated.`);
      onDone();
    } catch (e) {
      setError(errorMessage(e));
      const status = e.response?.status;
      if (status === 404 || status === 409) onStale?.();   // data on screen is probably outdated -> refresh list
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      title={`Allocate ${room.hostelName} — Room ${room.roomNumber}`}
      onClose={busy ? () => {} : onClose}
      footer={
        <>
          <button className="btn" onClick={onClose} disabled={busy}>Cancel</button>
          <button className="btn primary" onClick={submit} disabled={busy || studentId == null}>
            {busy ? 'Allocating...' : 'Allocate'}
          </button>
        </>
      }
    >
      <StudentPicker value={studentId} onChange={setStudentId} />
      {error && <div className="inline-error">{error}</div>}
    </Modal>
  );
}
