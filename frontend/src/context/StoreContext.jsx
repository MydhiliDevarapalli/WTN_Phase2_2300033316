import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { cartApi, wishlistApi } from '../services/api'

const StoreContext = createContext(null)
const read = (key) => { try { return JSON.parse(localStorage.getItem(key) || '[]') } catch { return [] } }
const guestCartKey = 'nexora_guest_cart'
const guestWishlistKey = 'nexora_guest_wishlist'
const productId = (item) => item.productId ?? item.product?.id
const normalizeCart = (data) => (data?.items || []).map((item) => ({ productId: item.product?.id, product: item.product, quantity: item.quantity }))

export function StoreProvider({ children }) {
  const [cart, setCart] = useState(() => read(guestCartKey))
  const [wishlist, setWishlist] = useState(() => read(guestWishlistKey))
  const [notice, setNotice] = useState('')

  const showError = (error, fallback) => {
    setNotice(error.response?.data?.detail || error.response?.data?.message || fallback)
    window.clearTimeout(showError.timer)
    showError.timer = window.setTimeout(() => setNotice(''), 4200)
  }
  const saveGuestCart = (next) => { localStorage.setItem(guestCartKey, JSON.stringify(next)); setCart(next) }
  const saveGuestWishlist = (next) => { localStorage.setItem(guestWishlistKey, JSON.stringify(next)); setWishlist(next) }

  useEffect(() => {
    let active = true
    const sync = async () => {
      if (!localStorage.getItem('nexora_token')) {
        if (active) { setCart(read(guestCartKey)); setWishlist(read(guestWishlistKey)) }
        return
      }
      try {
        const [cartResult, wishlistResult] = await Promise.all([cartApi.get(), wishlistApi.get()])
        if (active) { setCart(normalizeCart(cartResult.data)); setWishlist(Array.isArray(wishlistResult.data) ? wishlistResult.data : []) }
      } catch (error) {
        if (active) showError(error, 'We could not sync your bag and saved things. Please try again.')
      }
    }
    sync()
    window.addEventListener('nexora-auth-changed', sync)
    return () => { active = false; window.removeEventListener('nexora-auth-changed', sync) }
  }, [])

  const addToCart = async (product, quantity = 1) => {
    if (localStorage.getItem('nexora_token')) {
      try { const { data } = await cartApi.add(product.id, quantity); setCart(normalizeCart(data)); return true }
      catch (error) { showError(error, 'We could not add that to your bag. Please try again.'); return false }
    }
    const found = cart.find((item) => productId(item) === product.id)
    const next = found ? cart.map((item) => productId(item) === product.id ? { ...item, quantity: item.quantity + quantity } : item) : [...cart, { productId: product.id, product, quantity }]
    saveGuestCart(next)
    return true
  }

  const removeFromCart = async (id) => {
    if (localStorage.getItem('nexora_token')) {
      try { const { data } = await cartApi.remove(id); setCart(normalizeCart(data)) }
      catch (error) { showError(error, 'We could not update your bag. Please try again.') }
      return
    }
    saveGuestCart(cart.filter((item) => productId(item) !== id))
  }

  const clearCart = async () => {
    if (localStorage.getItem('nexora_token')) {
      try { await cartApi.clear(); setCart([]) }
      catch (error) { showError(error, 'Your order was created, but the bag could not be cleared. Refresh your account to sync it.'); }
      return
    }
    localStorage.removeItem(guestCartKey)
    setCart([])
  }

  const setQuantity = async (id, quantity) => {
    if (localStorage.getItem('nexora_token')) {
      try { const { data } = await cartApi.setQuantity(id, Math.max(1, quantity)); setCart(normalizeCart(data)) }
      catch (error) { showError(error, 'We could not update that quantity. Please check stock and try again.') }
      return
    }
    saveGuestCart(cart.map((item) => productId(item) === id ? { ...item, quantity: Math.max(1, quantity) } : item))
  }

  const toggleWishlist = async (product) => {
    const liked = wishlist.some((item) => item.id === product.id)
    if (localStorage.getItem('nexora_token')) {
      try {
        const { data } = liked ? await wishlistApi.remove(product.id) : await wishlistApi.add(product.id)
        setWishlist(Array.isArray(data) ? data : [])
      } catch (error) { showError(error, 'We could not update your saved things. Please try again.') }
      return
    }
    saveGuestWishlist(liked ? wishlist.filter((item) => item.id !== product.id) : [...wishlist, product])
  }

  const value = useMemo(() => ({ cart, wishlist, notice, addToCart, removeFromCart, clearCart, setQuantity, toggleWishlist }), [cart, wishlist, notice])
  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>
}

export const useStore = () => useContext(StoreContext)
