export default function StatusBadge({ status }) {
  const allocated = status === 'ALLOCATED';
  return <span className={`badge ${allocated ? 'badge-allocated' : 'badge-available'}`}>{allocated ? 'Allocated' : 'Available'}</span>;
}
