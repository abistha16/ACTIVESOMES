import React, { useEffect, useState } from 'react'
import axios from 'axios'
import { getAuth } from '../services/auth'

export default function Orders(){
  const [orders, setOrders] = useState<any[]>([])
  const token = getAuth()?.token
  useEffect(()=>{
    axios.get(import.meta.env.VITE_API_BASE + '/api/orders/my', { headers:{ Authorization:'Bearer '+token } }).then(r=>setOrders(r.data))
  }, [])
  return (
    <div style={{maxWidth:900, margin:'40px auto', fontFamily:'system-ui'}}>
      <h2>My Orders</h2>
      <ul>
        {orders.map(o => <li key={o.id}>#{o.id} — ${o.total} — {o.currency} — {o.fedexTrackingNumber || 'pending'}</li>)}
      </ul>
    </div>
  )
}
