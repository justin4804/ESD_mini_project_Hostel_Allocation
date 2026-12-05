import client from './axiosClient';

// Drop empty filter values so they are not sent as "?floor=&search="
const clean = (params) =>
  Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined));

export const listRooms = (params) =>
  client.get('/api/rooms', { params: clean(params) }).then((r) => r.data);

export const allocateRoom = (body) => client.post('/api/rooms/allocate', body).then((r) => r.data);
export const modifyAllocation = (body) => client.put('/api/rooms/modify', body).then((r) => r.data);
export const deallocateRoom = (roomId) => client.delete(`/api/rooms/${roomId}/allocation`).then((r) => r.data);

export const getHostelNames = () => client.get('/api/rooms/hostels').then((r) => r.data);
export const getFloors = () => client.get('/api/rooms/floors').then((r) => r.data);
export const getUnallocatedStudents = (search) =>
  client.get('/api/students/unallocated', { params: clean({ search }) }).then((r) => r.data);

export const getMyRoom = () => client.get('/api/rooms/my-room').then((r) => r.data);
