import { useEffect, useState } from 'react';
import { deallocateRoom, getFloors, getHostelNames, listRooms } from '../api/hostelApi';
import RoomFilterBar from '../components/RoomFilterBar';
import RoomTable from '../components/RoomTable';
import Pagination from '../components/Pagination';
import Loader from '../components/Loader';
import EmptyState from '../components/EmptyState';
import AllocateRoomModal from '../components/AllocateRoomModal';
import ModifyRoomModal from '../components/ModifyRoomModal';
import ConfirmDialog from '../components/ConfirmDialog';
import { useToast } from '../components/Toast';
import useDebounce from '../hooks/useDebounce';
import { errorMessage } from '../utils/errorMessage';

const PAGE_SIZE = 10;
const DEFAULT_FILTERS = { availability: 'ALL', hostelName: '', floor: '', search: '' };

export default function RoomsPage() {
  const toast = useToast();

  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const [page, setPage] = useState(0);
  const [hostelNames, setHostelNames] = useState([]);
  const [floors, setFloors] = useState([]);

  const [data, setData] = useState(null);       // PagedResponse
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reloadKey, setReloadKey] = useState(0);

  const [allocateRoom, setAllocateRoom] = useState(null);
  const [modifyRoom, setModifyRoom] = useState(null);
  const [deallocRoom, setDeallocRoom] = useState(null);
  const [deallocBusy, setDeallocBusy] = useState(false);

  const debouncedSearch = useDebounce(filters.search, 400);
  const refresh = () => setReloadKey((k) => k + 1);

  // Options for the Hostel / Floor dropdowns
  useEffect(() => {
    Promise.all([getHostelNames(), getFloors()])
      .then(([h, f]) => { setHostelNames(h); setFloors(f); })
      .catch((e) => toast.error(errorMessage(e)));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Load rooms whenever a filter, the page, or the reload counter changes
  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError('');
    listRooms({
      availability: filters.availability,
      hostelName: filters.hostelName,
      floor: filters.floor,
      search: debouncedSearch,
      page,
      size: PAGE_SIZE,
    })
      .then((res) => {
        if (cancelled) return;
        // e.g. last room on the last page was just changed so that page no longer exists
        if (res.content.length === 0 && res.page > 0 && res.totalPages > 0) {
          setPage(res.totalPages - 1);
          return;
        }
        setData(res);
      })
      .catch((e) => !cancelled && setError(errorMessage(e)))
      .finally(() => !cancelled && setLoading(false));
    return () => { cancelled = true; };
  }, [filters.availability, filters.hostelName, filters.floor, debouncedSearch, page, reloadKey]);

  const updateFilter = (key, value) => {
    setFilters((f) => ({ ...f, [key]: value }));
    setPage(0);
  };

  const resetFilters = () => {
    setFilters(DEFAULT_FILTERS);
    setPage(0);
  };

  const handleDone = () => {
    setAllocateRoom(null);
    setModifyRoom(null);
    refresh();
  };

  const confirmDeallocate = async () => {
    setDeallocBusy(true);
    try {
      await deallocateRoom(deallocRoom.id);
      toast.success(`Room ${deallocRoom.roomNumber} (${deallocRoom.hostelName}) is now available.`);
      setDeallocRoom(null);
      refresh();
    } catch (e) {
      toast.error(errorMessage(e));
      setDeallocRoom(null);
      refresh();
    } finally {
      setDeallocBusy(false);
    }
  };

  return (
    <>
      <h2>Hostel Rooms</h2>

      <RoomFilterBar
        filters={filters}
        hostelNames={hostelNames}
        floors={floors}
        onChange={updateFilter}
        onReset={resetFilters}
      />

      {error && (
        <div className="inline-error">
          {error} <button className="btn sm" onClick={refresh}>Retry</button>
        </div>
      )}

      {loading && !data && <Loader text="Loading rooms..." />}

      {data && (
        <div className={loading ? 'dim' : ''}>
          {data.content.length === 0 ? (
            <EmptyState title="No rooms match your filters">
              Try changing or resetting the filters.
            </EmptyState>
          ) : (
            <RoomTable
              rooms={data.content}
              onAllocate={setAllocateRoom}
              onModify={setModifyRoom}
              onDeallocate={setDeallocRoom}
            />
          )}
          <Pagination
            page={data.page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            onChange={setPage}
          />
        </div>
      )}

      {allocateRoom && (
        <AllocateRoomModal
          room={allocateRoom}
          onClose={() => setAllocateRoom(null)}
          onDone={handleDone}
          onStale={refresh}
        />
      )}

      {modifyRoom && (
        <ModifyRoomModal
          room={modifyRoom}
          onClose={() => setModifyRoom(null)}
          onDone={handleDone}
          onStale={refresh}
        />
      )}

      {deallocRoom && (
        <ConfirmDialog
          title="Deallocate room?"
          message={`Remove ${deallocRoom.occupant?.fullName} (${deallocRoom.occupant?.rollNumber}) from ${deallocRoom.hostelName}, room ${deallocRoom.roomNumber}? The room will become available.`}
          confirmLabel="Deallocate"
          busy={deallocBusy}
          onConfirm={confirmDeallocate}
          onCancel={() => setDeallocRoom(null)}
        />
      )}
    </>
  );
}
