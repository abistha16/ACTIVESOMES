import React, { useEffect, useState } from 'react'
import axios from 'axios'
import { getAuth } from '../services/auth'

export default function Admin(){
  const [companies, setCompanies] = useState<any[]>([])
  const [products, setProducts] = useState<any[]>([])
  const [name, setName] = useState('')
  const token = getAuth()?.token

  useEffect(()=>{
    if(!token){ window.location.href='/'; return }
    axios.get(import.meta.env.VITE_API_BASE + '/api/admin/companies',{ headers:{Authorization:'Bearer '+token}}).then(r=>setCompanies(r.data))
    axios.get(import.meta.env.VITE_API_BASE + '/api/admin/products',{ headers:{Authorization:'Bearer '+token}}).then(r=>setProducts(r.data))
  }, [])

  async function addCompany(){
    const r = await axios.post(import.meta.env.VITE_API_BASE + '/api/admin/companies', { name }, { headers:{Authorization:'Bearer '+token}})
    setCompanies(c => [...c, r.data]); setName('')
  }

  return (
    <div style={{maxWidth:900, margin:'40px auto', fontFamily:'system-ui'}}>
      <h2>Admin</h2>
      <h3>Companies</h3>
      <ul>{companies.map(c => <li key={c.id}>{c.name}</li>)}</ul>
      <input value={name} onChange={e=>setName(e.target.value)} placeholder="New company name"/>
      <button onClick={addCompany}>Add</button>

      <h3 style={{marginTop:24}}>Products</h3>
      <ul>{products.map(p => <li key={p.id}>{p.name} (${p.price})</li>)}</ul>
    </div>
  )
}
