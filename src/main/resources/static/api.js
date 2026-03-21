const BASE = '/api';

async function req(method, path, body) {
  const opts = {
    method,
    headers: { 'Content-Type': 'application/json' },
  };
  if (body !== undefined) opts.body = JSON.stringify(body);
  const res = await fetch(BASE + path, opts);
  const text = await res.text();
  let data;
  try { data = JSON.parse(text); } catch { data = text; }
  if (!res.ok) throw { status: res.status, data };
  return { data, status: res.status };
}

export const register  = (body)              => req('POST', '/register', body);
export const login     = (body)              => req('POST', '/login', body);

export const getDetails  = (id)              => req('GET',  `/get-details/${id}`);
export const updateUser  = (body)            => req('POST', '/update', body);
export const getAllUsers  = (sortBy='name', order='asc') =>
                                               req('GET',  `/users?sortBy=${sortBy}&order=${order}`);
export const searchUsers = (keyword)         => req('GET',  `/users/${keyword}`);
export const addUser     = (adminId, body)   => req('POST', `/add/${adminId}`, body);
export const deleteUser  = (userId, adminId) => req('DELETE', `/delete-user/${userId}/admin/${adminId}`);

export const deposit    = (body)   => req('POST', '/deposit', body);
export const withdraw   = (body)   => req('POST', '/withdraw', body);
export const transfer   = (body)   => req('POST', '/transfer', body);
export const getPassbook = (userId) => req('GET', `/passbook/${userId}`);

export const getHistory = () => req('GET', '/history');

export const session = {
  save(user)  { localStorage.setItem('vbs_user', JSON.stringify(user)); },
  load()      { const s = localStorage.getItem('vbs_user'); return s ? JSON.parse(s) : null; },
  clear()     { localStorage.removeItem('vbs_user'); },
};
