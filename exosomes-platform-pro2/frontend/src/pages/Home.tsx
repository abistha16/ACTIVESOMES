import React from 'react'
import { login } from '../services/auth'

export default function Home(){
  return (
    <div style={{maxWidth:900, margin:'40px auto', fontFamily:'system-ui'}}>
      <h1>Exosomes — Trusted B2B Ordering</h1>
      <p>High‑quality exosome products for clinical and research use.</p>
      <ul>
        <li>Company‑scoped catalogs (you only see what’s designed for you)</li>
        <li>Secure OAuth2 login</li>
        <li>Stripe payments</li>
        <li>FedEx labels with dry‑ice option</li>
      </ul>
      <button onClick={login}>Login</button>
    </div>
  )
}
