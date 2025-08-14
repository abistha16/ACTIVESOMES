import React from 'react'
import ReactDOM from 'react-dom/client'
import { createBrowserRouter, RouterProvider } from 'react-router-dom'
import Home from './pages/Home'
import Dashboard from './pages/Dashboard'
import Checkout from './pages/Checkout'
import Admin from './pages/Admin'
import Orders from './pages/Orders'

const router = createBrowserRouter([
  { path: '/', element: <Home/> },
  { path: '/app', element: <Dashboard/> },
  { path: '/checkout', element: <Checkout/> }
,  { path: '/admin', element: <Admin/> }, { path: '/orders', element: <Orders/> } ])

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <RouterProvider router={router} />
  </React.StrictMode>
)
