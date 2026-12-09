import { useState, useEffect } from 'react';
import { api, login, logout, saved } from './api';

const TYPES = ['BRONZE', 'SILVER', 'GOLD'];
const clean = (v, nums = []) => Object.fromEntries(Object.entries(v)
    .filter(([, x]) => x !== '' && x != null).map(([k, x]) => [k, nums.includes(k) ? Number(x) : x]));
const qs = (o) => new URLSearchParams(o).toString();
const money = (n) => (n == null ? '' : Number(n).toFixed(2));

// fields: [key, label, type = 'text', options (for select)]
function Form({ fields, onSubmit, submit, init = {}, ghost }) {
  const [v, setV] = useState(() => ({
    ...Object.fromEntries(fields.filter((f) => f[2] === 'select').map((f) => [f[0], f[3][0]])), ...init }));
  const set = (k) => (e) => setV({ ...v, [k]: e.target.value });
  return (
      <form className="form" onSubmit={(e) => { e.preventDefault(); onSubmit(v); }}>
        {fields.map(([k, label, type = 'text', opts]) => (
            <label key={k}>{label}
              {type === 'select'
                  ? <select value={v[k] ?? ''} onChange={set(k)}>{opts.map((o) => <option key={o}>{o}</option>)}</select>
                  : <input type={type} value={v[k] ?? ''} onChange={set(k)} min={type === 'number' ? 0 : undefined} step={type === 'number' ? 'any' : undefined} />}
            </label>
        ))}
        <button className={ghost ? 'ghost' : ''}>{submit}</button>
      </form>
  );
}

function Table({ cols, rows, empty = 'Nothing to show.' }) {
  if (!rows?.length) return <p className="empty">{empty}</p>;
  return (
      <div className="scroll"><table>
        <thead><tr>{cols.map((c) => <th key={c[0]}>{c[0]}</th>)}</tr></thead>
        <tbody>{rows.map((r, i) => <tr key={i}>{cols.map((c) => <td key={c[0]}>{c[1](r)}</td>)}</tr>)}</tbody>
      </table></div>
  );
}

const Badge = ({ s }) => <span className={'badge ' + String(s).toLowerCase()}>{String(s).toLowerCase()}</span>;

function Login({ onDone }) {
  const [err, setErr] = useState('');
  return (
      <div className="login">
        <h1>Vivlio</h1>
        <p className="empty">Sign in to the library desk.</p>
        <Form fields={[['u', 'Username'], ['p', 'Password', 'password']]} submit="Sign in"
              onSubmit={async (v) => {
                try { onDone(await login(v.u, v.p)); }
                catch (e) { setErr(e.status === 401 ? 'Wrong username or password.' : e.message); }
              }} />
        {err && <p className="msg">{err}</p>}
      </div>
  );
}

function Books({ admin, run }) {
    const [q, setQ] = useState({});
    const [res, setRes] = useState(null);
    const [edit, setEdit] = useState(null);
    const search = async (query = q, page = 0) => {
        const r = await run(() => (query.id
            ? api('GET', '/books/' + query.id).then((b) => ({ content: [b], totalPages: 1, number: 0 }))
            : api('GET', '/books?' + qs({ ...clean(query), page, size: 10 }))));
        if (r) { setQ(query); setRes(r); }
    };
    const save = async (v) => {
        const body = clean({ title: v.title, author: v.author, edition: v.edition, language: v.language,
            ...(edit.bookId ? {} : { availableCopies: v.availableCopies }) }, ['edition', 'availableCopies']);
        const r = await run(() => (edit.bookId ? api('PATCH', '/books/' + edit.bookId, body) : api('POST', '/books', body)), 'Book saved.');
        if (r) { setEdit(null); if (res) search(); }
    };
    const del = async (b) => {
        if (window.confirm(`Delete "${b.title}"?`) && await run(() => api('DELETE', '/books/' + b.bookId), 'Book deleted.')) search();
    };
    const total = res?.totalPages ?? res?.page?.totalPages ?? 0;
    const n = res?.number ?? res?.page?.number ?? 0;
    return (
        <>
            <h2>Books</h2>
            <div className="panel">
                <Form fields={[['id', 'Book ID', 'number'], ['title', 'Title'], ['author', 'Author']]} submit="Search books" onSubmit={(v) => search(v)} />
                {admin && <p><button className="ghost small" onClick={() => setEdit({})}>Add a book</button></p>}
            </div>
            {edit && (
                <div className="panel">
                    <h3>{edit.bookId ? 'Edit book' : 'Add a book'}</h3>
                    <Form key={edit.bookId || 'new'} init={edit} submit="Save book" onSubmit={save}
                          fields={[['title', 'Title'], ['author', 'Author'], ['edition', 'Edition', 'number'], ['language', 'Language'],
                              ...(edit.bookId ? [] : [['availableCopies', 'Copies', 'number']])]} />
                </div>
            )}
            {res && (
                <div className="panel">
                    <Table empty="No books match that search." rows={res.content} cols={[
                        ['ID', (b) => b.bookId], ['Title', (b) => b.title], ['Author', (b) => b.author], ['Ed.', (b) => b.edition],
                        ['Language', (b) => b.language], ['Copies', (b) => b.availableCopies],
                        ...(admin ? [['', (b) => <span className="row">
              <button className="ghost small" onClick={() => setEdit(b)}>Edit</button>
              <button className="danger small" onClick={() => del(b)}>Delete</button></span>]] : [])]} />
                    {total > 1 && (
                        <div className="pager">
                            <button className="ghost small" disabled={n === 0} onClick={() => search(q, n - 1)}>Previous</button>
                            Page {n + 1} of {total}
                            <button className="ghost small" disabled={n + 1 >= total} onClick={() => search(q, n + 1)}>Next</button>
                        </div>
                    )}
                </div>
            )}
        </>
    );
}

function Members({ admin, run }) {
  const [m, setM] = useState(null);
  const [data, setData] = useState({ loans: [], fines: [] });
  const [mode, setMode] = useState('');
  const open = async (r) => {
    const d = await run(() => Promise.all([api('GET', '/loans/member/' + r.memberId), api('GET', '/fines/member/' + r.memberId)]));
    setM(r); setMode(''); setData(d ? { loans: d[0], fines: d[1] } : { loans: [], fines: [] });
  };
  const find = async (v) => {
    if (!v.id && !v.phone) return run(() => Promise.reject(new Error('Enter a member ID or a phone number.')));
    const r = await run(() => api('GET', v.phone ? '/members/phone/' + encodeURIComponent(v.phone) : '/members/' + v.id));
    if (r) open(r);
  };
  const reload = async () => { const r = await run(() => api('GET', '/members/' + m.memberId)); if (r) open(r); };
  const act = async (fn, ok) => { if (await run(fn, ok)) reload(); };
  const remove = async () => {
    if (window.confirm(`Delete ${m.name} ${m.surname}?`) && await run(() => api('DELETE', '/members/' + m.memberId), 'Member deleted.')) setM(null);
  };
  return (
      <>
        <h2>Members</h2>
        <div className="panel">
          <Form fields={[['id', 'Member ID', 'number'], ['phone', 'or phone (+994…)']]} submit="Find member" onSubmit={find} />
          <p><button className="ghost small" onClick={() => { setM(null); setMode('new'); }}>Register a new member</button></p>
        </div>
        {mode === 'new' && (
            <div className="panel">
              <h3>Register a new member</h3>
              <Form submit="Register member" fields={[['name', 'First name'], ['surname', 'Last name'], ['phoneNumber', 'Phone (+994…)'],
                ['emailAddress', 'Email', 'email'], ['membershipType', 'Plan', 'select', TYPES]]}
                    onSubmit={async (v) => { const r = await run(() => api('POST', '/members', clean(v)), 'Member registered.'); if (r) open(r); }} />
            </div>
        )}
        {m && (
            <div className="panel">
              <h3>{m.name} {m.surname} <Badge s={m.membershipStatus} /></h3>
              <dl className="card">
                {[['Member ID', m.memberId], ['Plan', m.membershipType.toLowerCase()], ['Phone', m.phoneNumber], ['Email', m.emailAddress || 'none'],
                  ['Subscribed', m.subscriptionDate], ['Late returns', m.lateReturns], ['Open loans', m.openLoans]]
                    .map(([k, x]) => <div key={k}><dt>{k}</dt><dd>{x}</dd></div>)}
              </dl>
              <p className="row">
                <button className="ghost small" onClick={() => setMode('edit')}>Edit details</button>{' '}
                <button className="ghost small" onClick={() => setMode('renew')}>Renew plan</button>{' '}
                {admin && <button className="danger small" onClick={remove}>Delete member</button>}
              </p>
              {mode === 'edit' && <Form init={m} submit="Save changes"
                                        fields={[['name', 'First name'], ['surname', 'Last name'], ['phoneNumber', 'Phone'], ['emailAddress', 'Email', 'email']]}
                                        onSubmit={(v) => act(() => api('PATCH', '/members/' + m.memberId, clean({ name: v.name, surname: v.surname, phoneNumber: v.phoneNumber, emailAddress: v.emailAddress })), 'Member updated.')} />}
              {mode === 'renew' && <Form init={{ membershipType: m.membershipType }} submit="Renew plan"
                                         fields={[['membershipType', 'Plan', 'select', TYPES]]}
                                         onSubmit={(v) => act(() => api('PATCH', `/members/${m.memberId}/renew?${qs({ membershipType: v.membershipType })}`), 'Plan renewed.')} />}
              <h3>Open loans</h3>
              <Table empty="No open loans." rows={data.loans} cols={[
                ['Loan', (l) => l.loanId], ['Book', (l) => l.bookId], ['Checked out', (l) => l.checkOutDate], ['Due', (l) => l.dueDate],
                ['Status', (l) => <Badge s={l.loanStatus} />],
                ['', (l) => <button className="ghost small" onClick={() => act(() => api('PATCH', `/loans/member/${l.memberId}/book/${l.bookId}`), 'Book returned.')}>Return</button>]]} />
              <h3>Unpaid fines</h3>
              <Table empty="No unpaid fines." rows={data.fines} cols={[
                ['Fine', (f) => f.fineId], ['Loan', (f) => f.loanId], ['Days late', (f) => f.lateDays], ['Amount', (f) => money(f.amount)],
                ['', (f) => <button className="ghost small" onClick={() => act(() => api('PATCH', '/fines/pay/' + f.fineId), 'Fine paid.')}>Mark paid</button>]]} />
            </div>
        )}
      </>
  );
}

function Loans({ run }) {
  const [book, setBook] = useState(null);
  const [mem, setMem] = useState(null);
  const loadMember = async (id) => { const r = await run(() => api('GET', '/loans/member/' + id)); if (r) setMem({ id, loans: r }); };
  const ids = [['memberId', 'Member ID', 'number'], ['bookId', 'Book ID', 'number']];
  const path = (v) => `/loans/member/${v.memberId}/book/${v.bookId}`;
  return (
      <>
        <h2>Loans</h2>
        <div className="panel"><h3>Check out a book</h3>
          <Form fields={ids} submit="Check out" onSubmit={(v) => run(() => api('POST', path(v)), (l) => `Checked out. Due ${l.dueDate}.`)} /></div>
        <div className="panel"><h3>Return a book</h3>
          <Form fields={ids} submit="Return book"
                onSubmit={(v) => run(() => api('PATCH', path(v)), (l) => (l.fineAmount > 0 ? `Returned late. Fine: ${money(l.fineAmount)}.` : 'Book returned.'))} /></div>
        <div className="panel"><h3>Member's open loans</h3>
          <Form fields={[['memberId', 'Member ID', 'number']]} submit="Show loans" onSubmit={(v) => loadMember(v.memberId)} />
          {mem && <Table empty="This member has no open loans." rows={mem.loans} cols={[
            ['Loan', (l) => l.loanId], ['Book', (l) => l.bookId], ['Checked out', (l) => l.checkOutDate], ['Due', (l) => l.dueDate],
            ['Status', (l) => <Badge s={l.loanStatus} />],
            ['', (l) => <button className="ghost small" onClick={async () => { if (await run(() => api('PATCH', `/loans/member/${l.memberId}/book/${l.bookId}`), 'Book returned.')) loadMember(mem.id); }}>Return</button>]]} />}
        </div>
        <div className="panel"><h3>Who has this book?</h3>
          <Form fields={[['bookId', 'Book ID', 'number']]} submit="Show loans"
                onSubmit={async (v) => { const r = await run(() => api('GET', '/loans/book/' + v.bookId)); if (r) setBook(r); }} />
          {book && <Table empty="No open loans for this book." rows={book.content} cols={[
            ['Loan', (l) => l.loanId], ['Member', (l) => l.memberId], ['Checked out', (l) => l.checkOutDate], ['Due', (l) => l.dueDate],
            ['Status', (l) => <Badge s={l.loanStatus} />]]} />}
        </div>
      </>
  );
}

function Settings({ admin, run }) {
  const [ms, setMs] = useState([]);
  const [edit, setEdit] = useState(null);
  const load = async () => { const r = await run(() => api('GET', '/memberships')); if (r) setMs(r); };
  useEffect(() => { load(); }, []); // eslint-disable-line
  return (
      <>
        <h2>Plans and calendar</h2>
        <div className="panel"><h3>Membership plans</h3>
          <Table rows={ms} cols={[
            ['Plan', (p) => p.membershipType.toUpperCase()], ['Loan limit', (p) => p.loanLimit], ['Loan days', (p) => p.loanPeriodDays],
            ['Daily fine', (p) => money(p.dailyFine)], ['Yearly fee', (p) => money(p.yearlyFee)],
            ...(admin ? [['', (p) => <button className="ghost small" onClick={() => setEdit(p)}>Edit</button>]] : [])]} />
          {edit && <Form key={edit.membershipType} init={edit} submit={`Save ${edit.membershipType.toLowerCase()} plan`}
                         fields={[['loanLimit', 'Loan limit', 'number'], ['loanPeriodDays', 'Loan days', 'number'], ['dailyFine', 'Daily fine', 'number'], ['yearlyFee', 'Yearly fee', 'number']]}
                         onSubmit={async (v) => {
                           const body = clean({ loanLimit: v.loanLimit, loanPeriodDays: v.loanPeriodDays, dailyFine: v.dailyFine, yearlyFee: v.yearlyFee }, ['loanLimit', 'loanPeriodDays', 'dailyFine', 'yearlyFee']);
                           if (await run(() => api('PATCH', '/memberships/' + edit.membershipType, body), 'Plan saved.')) { setEdit(null); load(); }
                         }} />}
        </div>
        {admin && (
            <div className="panel"><h3>Closed days</h3>
              <Form fields={[['day', 'Date', 'date'], ['name', 'Reason']]} submit="Add closed day"
                    onSubmit={(v) => run(() => api('POST', '/closed-days', clean(v)), 'Closed day added.')} />
              <p className="empty">Remove a closed day</p>
              <Form ghost fields={[['day', 'Date', 'date']]} submit="Remove closed day"
                    onSubmit={(v) => run(() => api('DELETE', '/closed-days/' + v.day), 'Closed day removed.')} />
            </div>
        )}
      </>
  );
}

const PAGES = { Books, Members, Loans, Settings };

export default function App() {
  const [role, setRole] = useState(saved());
  const [tab, setTab] = useState('Books');
  const [msg, setMsg] = useState(null);
  useEffect(() => { if (msg) { const t = setTimeout(() => setMsg(null), 4500); return () => clearTimeout(t); } }, [msg]);
  const out = () => { logout(); setRole(null); };
  const run = async (fn, ok) => {
    try {
      const r = await fn();
      setMsg(ok ? { ok: true, text: typeof ok === 'function' ? ok(r) : ok } : null);
      return r ?? true;
    } catch (e) {
      if (e.status === 401) return out();
      setMsg({ text: e.message });
    }
  };
  if (!role) return <Login onDone={setRole} />;
  const Page = PAGES[tab];
  return (
      <div className="shell">
        <nav className="rail">
          <div className="brand">Vivlio</div>
          {Object.keys(PAGES).map((t) => <button key={t} aria-current={t === tab ? 'page' : undefined} onClick={() => setTab(t)}>{t === 'Settings' ? 'Plans & calendar' : t}</button>)}
          <div className="who">{role.toLowerCase()} · <button onClick={out}>Sign out</button></div>
        </nav>
        <main><Page key={tab} admin={role === 'ADMIN'} run={run} /></main>
        {msg && <div className={'msg' + (msg.ok ? ' ok' : '')} role="status">{msg.text}</div>}
      </div>
  );
}