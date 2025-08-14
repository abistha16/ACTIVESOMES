import React, { useEffect, useState } from 'react'
import { getAuth } from '../services/auth'
import axios from 'axios'
import { Elements, CardElement, useElements, useStripe } from '@stripe/react-stripe-js'
import { loadStripe } from '@stripe/stripe-js'

const stripePromise = loadStripe(import.meta.env.VITE_STRIPE_PUBLISHABLE_KEY!)

function CheckoutForm({productId}:{productId:number}){
  const [qty, setQty] = useState(1)
  const [clientSecret, setClientSecret] = useState<string | null>(null)
  const [msg, setMsg] = useState('')
  const stripe = useStripe()
  const elements = useElements()
  const token = getAuth()?.token

  async function createOrder(){
    if(!token) return
    const payload = {
      currency: 'usd',
      dryIce: true,
      items: [{ productId, quantity: qty }],
      shippingName: 'Dr. Jane Buyer',
      shippingLine1: '1 Research Way',
      shippingCity: 'Austin',
      shippingState: 'TX',
      shippingPostal: '78712',
      shippingCountry: 'US'
    }
    const r = await axios.post(import.meta.env.VITE_API_BASE + '/api/orders', payload, {
      headers: { Authorization: 'Bearer ' + token }
    })
    setClientSecret(r.data.clientSecret)
    setMsg(`Order ${r.data.orderId} created. Tracking: ${r.data.fedexTracking}`)
  }

  async function pay(){
    if(!stripe || !elements || !clientSecret) return
    const { error, paymentIntent } = await stripe.confirmCardPayment(clientSecret, {
      payment_method: { card: elements.getElement(CardElement)! }
    })
    if(error) setMsg(error.message || 'Payment failed')
    else setMsg('Payment status: ' + paymentIntent?.status)
  }

  return (
    <div>
      <label>Quantity: <input type="number" min={1} value={qty} onChange={e=>setQty(Number(e.target.value))}/></label>
      <div style={{margin:'12px 0'}}><button onClick={createOrder}>Create Order</button></div>
      <div style={{border:'1px solid #ccc', padding:12, borderRadius:8}}>
        <CardElement />
      </div>
      <div style={{marginTop:12}}><button onClick={pay}>Pay</button></div>
      {msg && <p>{msg}</p>}
    </div>
  )
}

export default function Checkout(){
  const params = new URLSearchParams(window.location.search)
  const productId = Number(params.get('productId') || '0')
  return (
    <div style={{maxWidth:600, margin:'40px auto', fontFamily:'system-ui'}}>
      <h2>Checkout</h2>
      <Elements stripe={stripePromise}>
        <CheckoutForm productId={productId}/>
      </Elements>
    </div>
  )
}
