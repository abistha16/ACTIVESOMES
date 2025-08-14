import jwtDecode from 'jwt-decode'

const issuer = import.meta.env.VITE_OIDC_ISSUER
const clientId = import.meta.env.VITE_OIDC_CLIENT_ID
const redirectUri = window.location.origin + '/app'

export function login(){
  const url = `${issuer}/protocol/openid-connect/auth?client_id=${encodeURIComponent(clientId)}&response_type=token&scope=openid%20email&redirect_uri=${encodeURIComponent(redirectUri)}`
  window.location.href = url
}

export function parseTokenFromHash(){
  if(window.location.hash.includes('access_token')){
    const hash = new URLSearchParams(window.location.hash.substring(1))
    const token = hash.get('access_token')!
    localStorage.setItem('access_token', token)
    // strip hash
    window.history.replaceState({}, '', window.location.pathname)
    return token
  }
  return localStorage.getItem('access_token')
}

export function getAuth(){
  const token = localStorage.getItem('access_token')
  if(!token) return null
  try{
    const decoded:any = jwtDecode(token)
    return { token, email: decoded.email, company_id: decoded.company_id }
  }catch{
    return null
  }
}

export function logout(){
  localStorage.removeItem('access_token')
  window.location.href = '/'
}
