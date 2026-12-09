let auth = sessionStorage.getItem('auth') || '';

export const saved = () => (auth ? sessionStorage.getItem('role') : null);
export const logout = () => { auth = ''; sessionStorage.clear(); };

export async function api(method, path, body) {
  const res = await fetch('/api' + path, {
    method,
    headers: {
      Authorization: auth,
      // makes Spring answer 401 without the browser's native password prompt
      'X-Requested-With': 'XMLHttpRequest',
      ...(body ? { 'Content-Type': 'application/json' } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { /* non-JSON body */ }
  if (!res.ok) {
    const fields = data?.validationErrors && Object.values(data.validationErrors).join(' ');
    const err = new Error(fields || data?.message || `Request failed (${res.status})`);
    err.status = res.status;
    throw err;
  }
  return data;
}

// Valid credentials = 200 on /memberships (both roles may read it).
// Role probe: deleting a closed day that cannot exist is 403 for librarians and 404 for admins.
export async function login(user, pass) {
  auth = 'Basic ' + btoa(unescape(encodeURIComponent(`${user}:${pass}`)));
  try {
    await api('GET', '/memberships');
    const role = await api('DELETE', '/closed-days/1900-01-01').then(() => 'ADMIN', (e) => (e.status === 403 ? 'LIBRARIAN' : 'ADMIN'));
    sessionStorage.setItem('auth', auth);
    sessionStorage.setItem('role', role);
    return role;
  } catch (e) { auth = ''; throw e; }
}
