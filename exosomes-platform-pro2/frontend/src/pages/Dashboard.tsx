import React, { useEffect, useState } from 'react'
import axios from 'axios'
import { getAuth, parseTokenFromHash, logout } from '../services/auth'
import { Link } from 'react-router-dom'

type Product = { id:number, sku:string, name:string, description:string, price:number }

export default function Dashboard(){
  const [products, setProducts] = useState<Product[]>([])
  const token = parseTokenFromHash() || getAuth()?.token

  useEffect(() => {
    const t = getAuth()?.token
    if(!t){ window.location.href='/'; return }
    axios.get(import.meta.env.VITE_API_BASE + '/api/products', {
      headers: { Authorization: 'Bearer ' + t }
    }).then(r => setProducts(r.data))
  }, [])

  return (
    <div style={{maxWidth:900, margin:'40px auto', fontFamily:'system-ui'}}>
      <div style={{display:'flex', justifyContent:'space-between', alignItems:'center'}}>
        <h2>Your Catalog</h2>
        <button onClick={logout}>Logout</button>
      </div>
      {products.length===0 ? <p>No products assigned to your company.</p> : (
        <ul>
          {products.map(p => (
            <li key={p.id} style={{marginBottom:16}}>
              <div><b>{p.name}</b> (${p.price})</div>
              <div>{p.description}</div>
              <Link to={`/checkout?productId=${p.id}`}>Buy</Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
