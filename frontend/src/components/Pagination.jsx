export default function Pagination({ page, totalPages, totalElements, onChange }) {
  return (
    <div className="pagination">
      <span className="muted">{totalElements} room{totalElements === 1 ? '' : 's'}</span>
      <div>
        <button className="btn sm" disabled={page <= 0} onClick={() => onChange(page - 1)}>Previous</button>
        <span className="page-label">Page {totalPages === 0 ? 0 : page + 1} of {totalPages}</span>
        <button className="btn sm" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</button>
      </div>
    </div>
  );
}
