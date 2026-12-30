import { useEffect, useState } from 'react'
import { Link, NavLink, Route, Routes, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { ArrowDown, ArrowRight, ArrowUpRight, Check, ChevronDown, Heart, Menu, Search, ShieldCheck, ShoppingBag, Sparkles, Truck, X, Star, Minus, Plus, Trash2, LockKeyhole, Instagram, Facebook } from 'lucide-react'
import { StoreProvider, useStore } from './context/StoreContext'
import { addressApi, authApi, categoryApi, orderApi, paymentApi, productApi } from './services/api'

const money = (n) => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 2 }).format(Number(n || 0))

function Brand() { return <Link to="/" className="brand" aria-label="NEXORA home"><span className="brand-mark"><span /></span><span>NEXORA<small>SHOP BEYOND ORDINARY</small></span></Link> }

function Header() {
  const { cart, wishlist } = useStore()
  const [open, setOpen] = useState(false)
  const [isAdmin, setIsAdmin] = useState(() => { try { return JSON.parse(localStorage.getItem('nexora_user') || 'null')?.role === 'ROLE_ADMIN' } catch { return false } })
  useEffect(() => {
    const sync = () => { try { setIsAdmin(JSON.parse(localStorage.getItem('nexora_user') || 'null')?.role === 'ROLE_ADMIN') } catch { setIsAdmin(false) } }
    window.addEventListener('nexora-auth-changed', sync)
    return () => window.removeEventListener('nexora-auth-changed', sync)
  }, [])
  return <>
    <div className="announcement"><Sparkles size={13} /> A little something extra: complimentary shipping over $100 <ArrowRight size={13} /></div>
    <header className="header"><div className="header-main">
      <button className="icon-btn menu-toggle" onClick={() => setOpen(!open)} aria-label="Toggle navigation">{open ? <X /> : <Menu />}</button>
      <Brand />
      <nav className={`nav-links ${open ? 'nav-open' : ''}`}>
        <NavLink to="/shop" onClick={() => setOpen(false)}>Shop</NavLink><a href="/#categories" onClick={() => setOpen(false)}>Categories</a><a href="/#edit" onClick={() => setOpen(false)}>The edit</a><a href="/#story" onClick={() => setOpen(false)}>Our story</a>{isAdmin && <NavLink className="admin-nav-route" to="/admin/products" onClick={() => setOpen(false)}>Admin catalog</NavLink>}
      </nav>
      <div className="header-actions"><Link className="icon-btn search-trigger" to="/shop" aria-label="Search"><Search /></Link><Link className="icon-btn heart-trigger" to="/wishlist" aria-label="Wishlist"><Heart />{wishlist.length > 0 && <i>{wishlist.length}</i>}</Link><Link className="bag-action" to="/cart"><span className="bag-icon"><ShoppingBag />{cart.length > 0 && <i>{cart.reduce((n, item) => n + item.quantity, 0)}</i>}</span><span className="bag-label">Bag</span></Link>{isAdmin && <Link className="account-link admin-nav-link" to="/admin/products">Admin <ArrowUpRight size={14} /></Link>}<Link className="account-link" to="/account">Account <ArrowUpRight size={14} /></Link></div>
    </div></header>
  </>
}

function Footer() { return <footer className="footer"><div className="footer-main"><div className="footer-brand"><Brand /><p>Good things, thoughtfully found.<br />For the life you’re making.</p><div className="socials"><a href="#instagram" aria-label="Instagram"><Instagram /></a><a href="#facebook" aria-label="Facebook"><Facebook /></a></div></div><div><h4>Discover</h4><Link to="/shop">Shop all</Link><a href="/#categories">Categories</a><a href="/#edit">The edit</a><a href="/#story">Our story</a></div><div><h4>Here to help</h4><Link to="/account">Your account</Link><Link to="/orders">Orders & returns</Link><a href="/shipping">Shipping</a><a href="/contact">Contact us</a></div><div className="footer-note"><span>THE NEXORA NOTE</span><h3>Good finds,<br />straight to your inbox.</h3><p>Occasional notes on new things and better living.</p><p className="coming-soon-note">Newsletter sign-up is being connected.</p></div></div><div className="footer-bottom"><span>© 2025 NEXORA STUDIO</span><span>Made for the curious, everywhere.</span><div><a href="/privacy">Privacy</a><a href="/terms">Terms</a></div></div></footer> }

function ProductCard({ product, index = 0 }) {
  const { addToCart, wishlist, toggleWishlist } = useStore()
  const liked = wishlist.some((item) => item.id === product.id)
  const image = product.imageUrl || product.image || ''
  return <article className="product-card" style={{ '--delay': `${index * 65}ms` }}>
    <div className="product-image"><Link to={`/product/${product.id}`}><img src={image} alt={product.name} loading="lazy" /></Link>{product.badge && <span className="product-badge">{product.badge}</span>}<button className={`wish-btn ${liked ? 'is-liked' : ''}`} onClick={() => toggleWishlist(product)} aria-label={liked ? 'Remove from wishlist' : 'Add to wishlist'}><Heart size={17} fill={liked ? 'currentColor' : 'none'} /></button><button className="quick-add" onClick={() => addToCart(product)}><Plus size={15} /> Add to bag</button></div>
    <div className="product-meta"><div><Link to={`/product/${product.id}`} className="product-name">{product.name}</Link><span className="product-sub">{product.category?.name || product.brand || 'NEXORA selection'}</span></div><strong>{money(product.price)}</strong></div><div className="product-rating"><span><Star size={12} fill="currentColor" /> {Number(product.rating || 4.8).toFixed(1)}</span><span>{product.reviewCount || 0} reviews</span></div>
  </article>
}

function CatalogGrid({ limit, title, eyebrow, link = true }) {
  const [products, setProducts] = useState([])
  const [state, setState] = useState('loading')
  useEffect(() => { productApi.list({ size: limit || 12 }).then(({ data }) => { const rows = Array.isArray(data) ? data : data.content || data.products || []; setProducts(rows.slice(0, limit)); setState('ready') }).catch(() => setState('error')) }, [limit])
  return <section className="section product-section"><div className="section-heading"><div><span className="eyebrow">{eyebrow}</span><h2>{title}</h2></div>{link && <Link className="text-link" to="/shop">Explore the collection <ArrowRight size={16} /></Link>}</div>{state === 'loading' ? <div className="product-grid">{[1, 2, 3, 4].map((n) => <div className="skeleton-card" key={n}><div /><i /><i /></div>)}</div> : state === 'error' ? <div className="api-empty"><span><LockKeyhole /></span><h3>Our shelves are getting ready.</h3><p>We couldn’t reach the product service. Check that the API is running, then refresh to see the live collection.</p><button className="button button-outline" onClick={() => { setState('loading'); productApi.list({ size: limit || 12 }).then(({ data }) => { setProducts(Array.isArray(data) ? data : data.content || data.products || []); setState('ready') }).catch(() => setState('error')) }}>Try again</button></div> : products.length ? <div className="product-grid">{products.map((product, i) => <ProductCard key={product.id} product={product} index={i} />)}</div> : <div className="api-empty"><h3>New finds are on their way.</h3><p>There are no products in this collection yet.</p></div>}</section>
}

function CategoryStrip() {
  const [categories, setCategories] = useState([])
  const [failed, setFailed] = useState(false)
  useEffect(() => { categoryApi.list().then(({ data }) => setCategories(Array.isArray(data) ? data : [])).catch(() => setFailed(true)) }, [])
  return <section className="section category-section" id="categories"><div className="section-heading"><div><span className="eyebrow">A place for everything</span><h2>Find your kind<br className="desktop-break" /> of thing.</h2></div><p className="section-intro">A considered collection for the spaces you live in, the places you go, and the moments in between.</p></div>{categories.length ? <div className="category-grid">{categories.map((cat, i) => <Link to={`/shop?categoryId=${cat.id}`} className={`category-card cat-${(i % 4) + 1}`} key={cat.id}><img src={cat.imageUrl} alt="" loading="lazy" /><div className="category-shade" /><span className="category-code">N° {String(i + 1).padStart(2, '0')}</span><div className="category-label"><span>CURATED FOR EVERYDAY</span><h3>{cat.name}</h3></div><span className="category-arrow"><ArrowUpRight /></span></Link>)}</div> : <div className="category-api-note">{failed ? 'Categories are temporarily unavailable.' : 'Loading the collection…'} <Link to="/shop">Explore all products <ArrowRight size={14} /></Link></div>}</section>
}

function Home() { return <><main><section className="hero"><img className="hero-photo" src="https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=2000&q=90" alt="Warmly lit, thoughtfully curated design store" /><div className="hero-overlay" /><div className="hero-content"><span className="hero-kicker"><span /> A NEW PERSPECTIVE ON EVERYDAY</span><h1>Make room<br />for <em>remarkable.</em></h1><p>Discover well-made things with a little more thought behind them. Your next favourite is closer than you think.</p><div className="hero-buttons"><Link to="/shop" className="button button-light">Explore the collection <ArrowRight size={17} /></Link><a href="#categories" className="hero-secondary">Find your kind of thing <ArrowDown size={15} /></a></div></div><div className="hero-aside"><span>CURATED WITH INTENTION</span><i /><span>EST. FOR THE EVERYDAY</span></div><div className="hero-index">01 <span>/</span> 04</div><div className="hero-caption">New season · Vol. 04</div></section>
      <div className="trust-bar"><div><ShieldCheck /><span><b>Considered quality</b><small>Good things, made to last</small></span></div><div><Truck /><span><b>Easy, thoughtful delivery</b><small>Complimentary over $100</small></span></div><div><Heart /><span><b>Small details matter</b><small>Every order, beautifully packed</small></span></div><div><Check /><span><b>Here when you need us</b><small>Real people, real help</small></span></div></div>
      <CategoryStrip />
      <CatalogGrid title="Things worth keeping." eyebrow="THE NEXORA EDIT · 01" limit={8} />
      <section className="campaign" id="edit"><div className="campaign-image"><img src="https://images.unsplash.com/photo-1490312278390-ab64016e0aa9?auto=format&fit=crop&w=1400&q=85" alt="Sculptural objects arranged in a sunlit home" /><span>OBJECTS FOR SLOWER MORNINGS</span></div><div className="campaign-copy"><span className="eyebrow">THE ART OF LESS, DONE BETTER</span><h2>Keep what<br />makes you <em>feel.</em></h2><p>Small, useful, beautiful things have a way of changing how a day feels. Meet the objects that earn their place.</p><Link to="/shop" className="button button-dark">Shop the home edit <ArrowRight size={16} /></Link><span className="campaign-number">02 — 04</span><div className="campaign-doodle">✳</div></div></section>
      <CatalogGrid title="The ones everyone loves." eyebrow="GOOD TASTE TRAVELS" limit={4} />
      <section className="story-strip" id="story"><span className="eyebrow">A NOTE FROM US</span><h2>Less noise.<br /><em>More meaning.</em></h2><p>We believe the things around us should do more than fill a shelf. They should make everyday feel a little more considered.</p><Link to="/about" className="text-link">A little more about NEXORA <ArrowRight size={16} /></Link><span className="story-star">✳</span></section>
      <section className="newsletter"><div><span className="eyebrow">A GOOD THING, NOW AND THEN</span><h2>Stay a little<br />in the <em>know.</em></h2></div><div className="newsletter-form"><p>First looks, thoughtful finds, and notes worth opening. Never just noise.</p><p className="coming-soon-note">Newsletter sign-up is being connected.</p></div><span className="newsletter-mark">N.</span></section>
    </main></> }

function Shop() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [query, setQuery] = useState(searchParams.get('search') || '')
  const categoryId = searchParams.get('categoryId') || ''
  const page = Number(searchParams.get('page') || 0)
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [sort, setSort] = useState('createdAt,desc')
  const [categories, setCategories] = useState([])
  const [items, setItems] = useState([])
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  useEffect(() => { categoryApi.list().then(({ data }) => setCategories(Array.isArray(data) ? data : [])).catch(() => setCategories([])) }, [])
  useEffect(() => {
    setLoading(true)
    productApi.list({ search: query || undefined, categoryId: categoryId || undefined, minPrice: minPrice || undefined, maxPrice: maxPrice || undefined, page, size: 12, sort })
      .then(({ data }) => { const rows = Array.isArray(data) ? data : data.content || data.products || []; setItems(rows); setTotalPages(data.totalPages || 0) })
      .catch(() => setItems(null))
      .finally(() => setLoading(false))
  }, [query, categoryId, minPrice, maxPrice, page, sort])
  const updatePage = (nextPage) => setSearchParams((current) => { current.set('page', String(nextPage)); return current })
  const chooseCategory = (id) => setSearchParams((current) => { if (id) current.set('categoryId', id); else current.delete('categoryId'); current.delete('page'); return current })
  return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><span>Shop all</span></div><div className="shop-heading"><div><span className="eyebrow">THE WHOLE GOOD THING</span><h1>Find your <em>favourite.</em></h1></div><p>Useful, beautiful, and a little unexpected.<br />Everything we can’t stop thinking about.</p></div><div className="shop-toolbar"><label className="shop-search"><Search size={17} /><input placeholder="Search the collection" value={query} onChange={(e) => { setQuery(e.target.value); updatePage(0) }} /></label><span>{loading ? 'Loading collection…' : items ? `${items.length} considered finds` : 'Collection unavailable'}</span><select aria-label="Filter by category" value={categoryId} onChange={(e) => chooseCategory(e.target.value)}><option value="">All categories</option>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select><select aria-label="Sort products" value={sort} onChange={(e) => setSort(e.target.value)}><option value="createdAt,desc">Sort: Featured</option><option value="price,asc">Price: Low to high</option><option value="price,desc">Price: High to low</option><option value="rating,desc">Top rated</option></select></div><div className="price-filters"><label>From $<input type="number" min="0" value={minPrice} onChange={(e) => { setMinPrice(e.target.value); updatePage(0) }} aria-label="Minimum price" /></label><label>To $<input type="number" min="0" value={maxPrice} onChange={(e) => { setMaxPrice(e.target.value); updatePage(0) }} aria-label="Maximum price" /></label></div>{loading ? <div className="product-grid">{[1,2,3,4].map((n) => <div className="skeleton-card" key={n}><div /><i /><i /></div>)}</div> : items === null ? <div className="api-empty"><h3>We couldn’t load the collection.</h3><p>Please check your connection to NEXORA’s product service and try again.</p><button className="button button-outline" onClick={() => setQuery(`${query} `)}>Try again</button></div> : items.length ? <><div className="product-grid shop-grid">{items.map((product, i) => <ProductCard key={product.id} product={product} index={i} />)}</div>{totalPages > 1 && <div className="pagination"><button disabled={page <= 0} onClick={() => updatePage(page - 1)}>Previous</button><span>Page {page + 1} of {totalPages}</span><button disabled={page + 1 >= totalPages} onClick={() => updatePage(page + 1)}>Next</button></div>}</> : <div className="api-empty"><h3>No products found.</h3><p>Try another search, or clear filters to explore the collection.</p><button className="button button-outline" onClick={() => { setQuery(''); setMinPrice(''); setMaxPrice(''); setSearchParams({}) }}>Clear filters</button></div>}</main>
}

function Detail() { const { id } = useParams(); const { addToCart, wishlist, toggleWishlist } = useStore(); const [product, setProduct] = useState(null); const [error, setError] = useState(false); const [qty, setQty] = useState(1); useEffect(() => { productApi.get(id).then(({ data }) => setProduct(data)).catch(() => setError(true)) }, [id]); if (error) return <main className="page-shell"><div className="api-empty"><h2>This find is out of reach right now.</h2><p>We couldn’t load this product. Please try again shortly.</p><Link className="button button-dark" to="/shop">Back to the collection</Link></div></main>; if (!product) return <main className="page-shell"><div className="detail-skeleton" /></main>; const liked = wishlist.some((p) => p.id === product.id); return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><Link to="/shop">Shop</Link><span>/</span><span>{product.name}</span></div><div className="detail-layout"><div className="detail-image"><img src={product.imageUrl || product.image} alt={product.name} /></div><div className="detail-copy"><span className="eyebrow">{product.category?.name || 'NEXORA SELECTION'}</span><h1>{product.name}</h1><div className="detail-rating"><Star size={15} fill="currentColor" /> {Number(product.rating || 4.8).toFixed(1)} <span>· {product.reviewCount || 0} reviews</span></div><strong className="detail-price">{money(product.price)}</strong><p>{product.description || 'Thoughtfully selected for good design, everyday usefulness, and the details that make a difference.'}</p><div className="stock-note"><span /> {product.stock > 0 ? 'In stock and ready to find a home' : 'Currently unavailable'}</div><div className="buy-row"><div className="quantity"><button onClick={() => setQty(Math.max(1, qty - 1))} aria-label="Decrease quantity"><Minus /></button><span>{qty}</span><button onClick={() => setQty(qty + 1)} aria-label="Increase quantity"><Plus /></button></div><button disabled={product.stock === 0} className="button button-dark add-detail" onClick={() => addToCart(product, qty)}>Add to bag <ArrowRight size={17} /></button><button className={`detail-wish ${liked ? 'is-liked' : ''}`} onClick={() => toggleWishlist(product)} aria-label="Toggle wishlist"><Heart fill={liked ? 'currentColor' : 'none'} /></button></div><div className="delivery-note"><Truck /><span><b>On its way to you</b><small>Complimentary delivery over $100. Easy returns within 30 days.</small></span></div><div className="detail-footnote">A GOOD THING, MADE TO MATTER <span>✳</span></div></div></div></main> }

function Cart() { const { cart, removeFromCart, setQuantity } = useStore(); const subtotal = cart.reduce((sum, i) => sum + Number(i.product.price) * i.quantity, 0); return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><span>Your bag</span></div><div className="simple-page-title"><span className="eyebrow">THE GOOD THINGS YOU FOUND</span><h1>Your bag<span className="title-count">({cart.reduce((n, i) => n + i.quantity, 0)})</span></h1></div>{cart.length ? <div className="cart-layout"><div className="cart-lines">{cart.map(({ product, quantity }) => <div className="cart-line" key={product.id}><Link to={`/product/${product.id}`} className="cart-thumb"><img src={product.imageUrl || product.image} alt="" /></Link><div className="cart-line-info"><Link to={`/product/${product.id}`}>{product.name}</Link><span>{product.category?.name || 'NEXORA selection'}</span><button className="remove-link" onClick={() => removeFromCart(product.id)}><Trash2 size={13} /> Remove</button></div><div className="quantity"><button onClick={() => setQuantity(product.id, quantity - 1)} aria-label="Decrease quantity"><Minus /></button><span>{quantity}</span><button onClick={() => setQuantity(product.id, quantity + 1)} aria-label="Increase quantity"><Plus /></button></div><strong>{money(product.price * quantity)}</strong></div>)}</div><aside className="order-summary"><span className="eyebrow">A QUICK RECAP</span><h2>Order summary</h2><div><span>Subtotal</span><b>{money(subtotal)}</b></div><div><span>Delivery</span><b>{subtotal >= 100 ? 'Complimentary' : '$8'}</b></div><div className="summary-total"><span>Total</span><b>{money(subtotal + (subtotal >= 100 ? 0 : 8))}</b></div><p>Taxes calculated at checkout.</p><Link className="button button-dark checkout-button" to="/checkout">Continue to checkout <ArrowRight size={17} /></Link><Link className="continue-link" to="/shop">Keep looking around</Link></aside></div> : <div className="empty-state"><span className="empty-art"><ShoppingBag /></span><span className="eyebrow">NOTHING IN HERE (YET)</span><h2>Your next good thing<br />is out there.</h2><p>Take another look around. We have a feeling you’ll find something.</p><Link className="button button-dark" to="/shop">Explore the collection <ArrowRight size={17} /></Link></div>}</main> }

function Wishlist() {
  const { wishlist, toggleWishlist, addToCart } = useStore()
  return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><span>Saved things</span></div><div className="simple-page-title"><span className="eyebrow">A LITTLE LIST OF LOVES</span><h1>Saved for <em>later.</em></h1></div>{wishlist.length ? <div className="product-grid shop-grid">{wishlist.map((product, i) => <div className="wishlist-card" key={product.id}><ProductCard product={product} index={i} /><button className="wishlist-move" onClick={async () => { if (await addToCart(product)) await toggleWishlist(product) }}>Move to bag <ArrowRight size={15} /></button></div>)}</div> : <div className="empty-state"><span className="empty-art"><Heart /></span><span className="eyebrow">GOOD TASTE, COLLECTED</span><h2>Keep the things<br />you love close.</h2><p>Tap the little heart on anything that catches your eye.</p><Link className="button button-dark" to="/shop">Explore the collection <ArrowRight size={17} /></Link></div>}</main>
}

function Auth({ register = false }) {
  const [show, setShow] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const nav = useNavigate()
  async function submit(e) {
    e.preventDefault(); setError(''); setLoading(true)
    const form = new FormData(e.currentTarget)
    const payload = Object.fromEntries(form.entries())
    try {
      const { data } = await (register ? authApi.register(payload) : authApi.login(payload))
      if (data.token) localStorage.setItem('nexora_token', data.token)
      if (data.user) localStorage.setItem('nexora_user', JSON.stringify(data.user))
      window.dispatchEvent(new Event('nexora-auth-changed'))
      nav('/account')
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || 'We couldn’t connect to your account. Please try again.')
    } finally { setLoading(false) }
  }
  return <main className="auth-layout"><div className="auth-visual"><img src="https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=1200&q=85" alt="Warm NEXORA store interior" /><div><Brand /><p>Good things find<br />their way to you.</p><span>THE NEXORA WAY · SINCE ALWAYS</span></div></div><div className="auth-form-wrap"><Link to="/" className="back-home">← Back to the good stuff</Link><span className="eyebrow">{register ? 'MAKE YOURSELF AT HOME' : 'GOOD TO SEE YOU AGAIN'}</span><h1>{register ? <>Make it <em>yours.</em></> : <>Welcome<br /><em>back.</em></>}</h1><p className="auth-sub">{register ? 'A little account makes the good things easier.' : 'Your considered finds are just a moment away.'}</p><form className="auth-form" onSubmit={submit}>{register && <label>Your name<input name="name" autoComplete="name" required placeholder="The name we should know" /></label>}<label>Email address<input type="email" name="email" autoComplete="email" required placeholder="you@example.com" /></label><label>Password<span className="password-input"><input type={show ? 'text' : 'password'} name="password" autoComplete={register ? 'new-password' : 'current-password'} required minLength="8" placeholder="At least 8 characters" /><button type="button" onClick={() => setShow(!show)}>{show ? 'Hide' : 'Show'}</button></span></label>{register && <label className="terms-check"><input type="checkbox" required /> <span>I agree to the <Link to="/terms">terms</Link> and privacy policy.</span></label>}{error && <p className="form-error">{error}</p>}<button className="button button-dark auth-submit" disabled={loading}>{loading ? 'One moment…' : register ? 'Create my account' : 'Sign in'} <ArrowRight size={17} /></button></form><p className="auth-switch">{register ? 'Already found us?' : 'New around here?'} <Link to={register ? '/login' : '/register'}>{register ? 'Sign in' : 'Create an account'}</Link></p></div></main>
}

function Account() {
  const user = JSON.parse(localStorage.getItem('nexora_user') || 'null')
  const nav = useNavigate()
  if (!localStorage.getItem('nexora_token')) return <main className="empty-state page-shell"><span className="eyebrow">YOUR CORNER OF NEXORA</span><h2>Sign in to see<br />your account.</h2><Link className="button button-dark" to="/login">Sign in <ArrowRight size={16} /></Link></main>
  return <main className="page-shell account-page"><span className="eyebrow">YOUR CORNER OF NEXORA</span><h1>Hello{user?.name ? `, ${user.name.split(' ')[0]}` : ''}.</h1><p>Good to have you here. Keep track of the good things coming your way.</p><div className="account-options"><Link to="/orders"><span>01</span><div><h3>Your orders</h3><p>Find your deliveries and order history.</p></div><ArrowRight /></Link><Link to="/wishlist"><span>02</span><div><h3>Your saved things</h3><p>All the things you want to come back to.</p></div><ArrowRight /></Link><button onClick={() => { localStorage.removeItem('nexora_token'); localStorage.removeItem('nexora_user'); window.dispatchEvent(new Event('nexora-auth-changed')); nav('/') }}><span>03</span><div><h3>Sign out</h3><p>We’ll be right here when you’re back.</p></div><ArrowRight /></button></div><AddressBook /></main>
}

function AddressBook() {
  const [addresses, setAddresses] = useState([])
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  async function refresh() {
    try { const { data } = await addressApi.list(); setAddresses(Array.isArray(data) ? data : []); setError('') }
    catch { setError('Your saved addresses could not be loaded. Please try again.') }
    finally { setLoading(false) }
  }
  useEffect(() => { refresh() }, [])
  async function save(event) {
    event.preventDefault(); setError(''); setNotice(''); setBusy(true)
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    const payload = Object.fromEntries(form.entries())
    payload.defaultAddress = form.has('defaultAddress')
    try {
      await addressApi.create(payload)
      formElement.reset()
      setNotice('Address saved to your account.')
      await refresh()
    } catch (err) { setError(err.response?.data?.detail || 'We could not save this address.') }
    finally { setBusy(false) }
  }
  async function makeDefault(address) {
    setBusy(true); setError(''); setNotice('')
    const { id, createdAt, ...payload } = address
    try { await addressApi.update(id, { ...payload, defaultAddress: true }); await refresh(); setNotice('Default address updated.') }
    catch { setError('We could not update your default address.') }
    finally { setBusy(false) }
  }
  async function remove(id) {
    setBusy(true); setError(''); setNotice('')
    try { await addressApi.remove(id); await refresh(); setNotice('Address removed.') }
    catch { setError('We could not remove this address.') }
    finally { setBusy(false) }
  }
  return <section className="address-book"><div className="address-book-heading"><div><span className="eyebrow">DELIVERY DETAILS</span><h2>Your addresses</h2></div><span>{addresses.length} saved</span></div>
    {error && <p className="form-feedback form-error" role="alert">{error}</p>}{notice && <p className="form-feedback form-success" role="status">{notice}</p>}
    {loading ? <p className="address-loading">Loading your saved addresses…</p> : addresses.length ? <div className="address-grid">{addresses.map((address) => <article className="address-card" key={address.id}><div className="address-card-top"><strong>{address.label}</strong>{address.defaultAddress && <span className="default-tag">DEFAULT</span>}</div><b>{address.recipientName}</b><p>{address.line1}{address.line2 ? `, ${address.line2}` : ''}<br />{address.city}, {address.region} {address.postalCode}<br />{address.country}</p><small>{address.phone}</small><div className="address-actions">{!address.defaultAddress && <button disabled={busy} onClick={() => makeDefault(address)}>Make default</button>}<button disabled={busy} onClick={() => remove(address.id)}>Remove</button></div></article>)}</div> : <p className="address-loading">No addresses saved yet. Add one below to make checkout quicker.</p>}
    <form className="address-form" onSubmit={save}><div className="address-form-heading"><h3>Add a delivery address</h3><span>Fields marked required must be completed.</span></div><div className="address-fields"><label>Address label<input name="label" placeholder="Home, work…" maxLength="40" required /></label><label>Recipient name<input name="recipientName" autoComplete="name" maxLength="100" required /></label><label>Phone<input name="phone" type="tel" autoComplete="tel" maxLength="30" required /></label><label className="address-wide">Address line 1<input name="line1" autoComplete="address-line1" maxLength="160" required /></label><label className="address-wide">Address line 2 <span>(optional)</span><input name="line2" autoComplete="address-line2" maxLength="160" /></label><label>City<input name="city" autoComplete="address-level2" maxLength="100" required /></label><label>State / region<input name="region" autoComplete="address-level1" maxLength="100" required /></label><label>Postal code<input name="postalCode" autoComplete="postal-code" maxLength="20" required /></label><label>Country<input name="country" autoComplete="country-name" maxLength="80" required /></label></div><label className="default-checkbox"><input name="defaultAddress" type="checkbox" /> Make this my default address</label><button className="button button-dark" disabled={busy}>{busy ? 'Saving…' : 'Save address'} <ArrowRight size={15} /></button></form>
  </section>
}

function Checkout() { const { cart } = useStore(); if (!cart.length) return <main className="page-shell empty-state"><span className="eyebrow">READY WHEN YOU ARE</span><h2>Your bag is waiting<br />for its first good thing.</h2><Link className="button button-dark" to="/shop">Explore the collection</Link></main>; return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><Link to="/cart">Your bag</Link><span>/</span><span>Checkout</span></div><div className="simple-page-title"><span className="eyebrow">ALMOST YOURS</span><h1>Make it <em>official.</em></h1><p>Checkout is being connected to the secure order service. Your items are saved in your bag.</p></div><div className="api-empty"><span><LockKeyhole /></span><h3>Secure checkout is coming online.</h3><p>We’ll only confirm an order after the backend verifies payment and inventory.</p><Link className="button button-outline" to="/cart">Back to your bag</Link></div></main> }

function CheckoutFlow() {
  const { cart, clearCart } = useStore()
  const nav = useNavigate()
  const [addresses, setAddresses] = useState([])
  const [selected, setSelected] = useState('')
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [idempotencyKey] = useState(() => crypto.randomUUID())
  const subtotal = cart.reduce((sum, item) => sum + Number(item.product.price) * item.quantity, 0)
  const delivery = subtotal >= 100 ? 0 : 8
  useEffect(() => {
    if (!localStorage.getItem('nexora_token')) { setLoading(false); return }
    addressApi.list().then(({ data }) => {
      const rows = Array.isArray(data) ? data : []
      setAddresses(rows)
      setSelected(rows.find((address) => address.defaultAddress)?.id || rows[0]?.id || '')
    }).catch(() => setError('We could not load your saved delivery addresses. Please try again.')).finally(() => setLoading(false))
  }, [])
  async function reserveOrder() {
    setError(''); setBusy(true)
    try {
      const { data: order } = await orderApi.createPending(selected, idempotencyKey)
      await clearCart()
      try {
        const { data: session } = await paymentApi.start(order.id)
        window.location.assign(session.checkoutUrl)
      } catch (paymentError) {
        nav('/orders', { state: { checkoutNotice: paymentError.response?.data?.detail || 'Your order is reserved and awaiting payment. No payment has been taken.' } })
      }
    } catch (err) { setError(err.response?.data?.detail || 'We could not reserve this order. Please check your bag and try again.') }
    finally { setBusy(false) }
  }
  if (!cart.length) return <main className="page-shell empty-state"><span className="eyebrow">READY WHEN YOU ARE</span><h2>Your bag is waiting<br />for its first good thing.</h2><Link className="button button-dark" to="/shop">Explore the collection</Link></main>
  if (!localStorage.getItem('nexora_token')) return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><Link to="/cart">Your bag</Link><span>/</span><span>Checkout</span></div><div className="api-empty"><span><LockKeyhole /></span><h2>Sign in to continue.</h2><p>Your saved delivery addresses and order details are protected by your account.</p><Link className="button button-dark" to="/login">Sign in to checkout</Link></div></main>
  return <main className="page-shell checkout-page"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><Link to="/cart">Your bag</Link><span>/</span><span>Checkout</span></div><div className="simple-page-title"><span className="eyebrow">ALMOST YOURS</span><h1>Review your <em>order.</em></h1><p>Choose where it should go, then reserve your items.</p></div><div className="checkout-layout"><section className="checkout-addresses"><div className="checkout-section-heading"><span>01</span><div><h2>Delivery address</h2><p>Choose a saved address for this order.</p></div></div>{loading ? <p className="address-loading">Loading your addresses…</p> : addresses.length ? <div className="checkout-address-list">{addresses.map((address) => <label className={`checkout-address ${selected === address.id ? 'selected' : ''}`} key={address.id}><input type="radio" name="deliveryAddress" checked={selected === address.id} onChange={() => setSelected(address.id)} /><span className="checkout-radio" /><span className="checkout-address-copy"><b>{address.label}{address.defaultAddress && <i>DEFAULT</i>}</b><strong>{address.recipientName}</strong><small>{address.line1}{address.line2 ? `, ${address.line2}` : ''}<br />{address.city}, {address.region} {address.postalCode}, {address.country}<br />{address.phone}</small></span></label>)}</div> : <div className="checkout-no-address"><p>You need a saved delivery address to continue.</p><Link to="/account">Add an address to your account <ArrowRight size={14} /></Link></div>}<div className="checkout-section-heading checkout-payment-heading"><span>02</span><div><h2>Payment</h2><p>Secure card payment is not available yet.</p></div></div><div className="payment-unavailable"><LockKeyhole /><div><b>Payment provider setup is still in progress</b><p>You can reserve your items for up to 15 minutes. This creates a pending order and does not charge you.</p></div></div></section><aside className="order-summary checkout-summary"><span className="eyebrow">A QUICK RECAP</span><h2>Order summary</h2><div className="checkout-items">{cart.map(({ product, quantity }) => <div className="checkout-item" key={product.id}><img src={product.imageUrl || product.image} alt="" /><span><b>{product.name}</b><small>Qty {quantity}</small></span><strong>{money(Number(product.price) * quantity)}</strong></div>)}</div><div><span>Subtotal</span><b>{money(subtotal)}</b></div><div><span>Delivery</span><b>{delivery ? money(delivery) : 'Complimentary'}</b></div><div className="summary-total"><span>Total</span><b>{money(subtotal + delivery)}</b></div>{error && <p className="form-feedback form-error" role="alert">{error}</p>}<button className="button button-dark checkout-button" disabled={loading || busy || !selected || !addresses.length} onClick={reserveOrder}>{busy ? 'Reserving your items…' : 'Reserve items and create order'} <ArrowRight size={16} /></button><p className="checkout-honesty">Your order stays pending until a real payment is completed. You can cancel it from order history.</p></aside></div></main>
}

function PaymentSuccess() {
  const [searchParams] = useSearchParams()
  const sessionId = searchParams.get('session_id')
  const [state, setState] = useState('checking')
  useEffect(() => {
    let active = true
    async function verify() {
      if (!sessionId || !localStorage.getItem('nexora_token')) { setState('unavailable'); return }
      try {
        for (let attempt = 0; attempt < 12 && active; attempt += 1) {
          const { data: payment } = await paymentApi.status(sessionId)
          const { data: order } = await orderApi.get(payment.orderId)
          if (payment.paymentStatus === 'SUCCEEDED' && order.status === 'CONFIRMED' && order.paymentStatus === 'PAID') {
            if (active) setState('success')
            return
          }
          if (payment.paymentStatus === 'FAILED' || payment.paymentStatus === 'REFUNDED') {
            if (active) setState('failed')
            return
          }
          await new Promise((resolve) => window.setTimeout(resolve, 1800))
        }
        if (active) setState('waiting')
      } catch { if (active) setState('unavailable') }
    }
    verify()
    return () => { active = false }
  }, [sessionId])
  return <main className="page-shell payment-result-page"><div className={`payment-result-mark ${state === 'success' ? 'paid' : state === 'failed' ? 'failed' : ''}`}>{state === 'success' ? <Check /> : state === 'failed' ? <X /> : <LockKeyhole />}</div><span className="eyebrow">NEXORA PAYMENT UPDATE</span><h1>{state === 'success' ? <>Payment <em>confirmed.</em></> : state === 'failed' ? <>Payment <em>not completed.</em></> : state === 'waiting' ? <>Still <em>confirming.</em></> : <>Checking your <em>payment.</em></>}</h1><p>{state === 'success' ? 'Stripe confirmed the payment and the order service confirmed your order.' : state === 'failed' ? 'The payment did not complete. Your order was not confirmed.' : state === 'waiting' ? 'The provider has not confirmed a final result yet. Check your order history for the latest status.' : state === 'unavailable' ? 'We could not verify the payment with the order services. Check your order history before retrying.' : 'We are waiting for Stripe’s signed payment confirmation. This page will not show success until both services confirm it.'}</p><div className="payment-result-actions"><Link className="button button-dark" to="/orders">View order history <ArrowRight size={16} /></Link><Link className="continue-link" to="/shop">Continue shopping</Link></div></main>
}

function Orders() {
  const [orders, setOrders] = useState([])
  const [state, setState] = useState('loading')
  const [busy, setBusy] = useState('')
  useEffect(() => {
    if (!localStorage.getItem('nexora_token')) { setState('signed-out'); return }
    orderApi.list().then(({ data }) => { setOrders(Array.isArray(data) ? data : []); setState('ready') }).catch(() => setState('error'))
  }, [])
  async function cancelOrder(id) {
    setBusy(id)
    try { const { data } = await orderApi.cancel(id); setOrders((current) => current.map((order) => order.id === id ? data : order)) }
    catch { setState('error') }
    finally { setBusy('') }
  }
  return <main className="page-shell"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><span>Your orders</span></div><div className="simple-page-title"><span className="eyebrow">THE GOOD THINGS, TRACKED</span><h1>Your <em>orders.</em></h1></div>{state === 'loading' ? <div className="api-empty"><h3>Loading your order history…</h3></div> : state === 'signed-out' ? <div className="api-empty"><span><LockKeyhole /></span><h3>Sign in to see your orders.</h3><Link className="button button-dark" to="/login">Sign in to your account</Link></div> : state === 'error' ? <div className="api-empty"><h3>We couldn’t load your orders.</h3><p>Please try again when the order service is available.</p><button className="button button-outline" onClick={() => { setState('loading'); orderApi.list().then(({ data }) => { setOrders(Array.isArray(data) ? data : []); setState('ready') }).catch(() => setState('error')) }}>Try again</button></div> : orders.length ? <div className="orders-list">{orders.map((order) => <article className="order-card" key={order.id}><div className="order-card-head"><span>ORDER · {order.id.slice(0, 8).toUpperCase()}</span><span className={`status-pill ${order.status.toLowerCase()}`}>{order.status.replaceAll('_', ' ')}</span></div><div className="order-card-body">{order.items.map((item) => <div className="order-item" key={`${order.id}-${item.productId}`}><img src={item.imageUrl} alt="" /><div><b>{item.name}</b><small>Qty {item.quantity} · {money(item.unitPrice)} each</small></div><strong>{money(item.lineTotal)}</strong></div>)}</div><div className="order-card-foot"><span>{new Date(order.createdAt).toLocaleDateString()} · Payment {order.paymentStatus.toLowerCase()}</span><strong>{money(order.total)}</strong>{order.status === 'PENDING_PAYMENT' && <button disabled={busy === order.id} onClick={() => cancelOrder(order.id)}>{busy === order.id ? 'Cancelling…' : 'Cancel order'}</button>}</div><p className="order-payment-note">{order.paymentStatus === 'PAID' ? 'Payment confirmed by Stripe.' : order.paymentStatus === 'REFUND_PENDING' ? 'Payment was received after inventory was unavailable. A refund is being processed.' : order.status === 'CANCELLED' ? 'This order was cancelled.' : order.paymentStatus === 'FAILED' ? 'Payment did not complete. This order was not confirmed.' : 'This order is awaiting payment. It has not been confirmed or charged.'}</p></article>)}</div> : <div className="api-empty"><span><Truck /></span><h3>Your order history will show up here.</h3><p>There are no orders on this account yet.</p><Link className="button button-dark" to="/shop">Explore the collection</Link></div>}</main>
}

function AdminProducts() {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [editing, setEditing] = useState(null)
  const [search, setSearch] = useState('')
  const isAdmin = (() => { try { return JSON.parse(localStorage.getItem('nexora_user') || 'null')?.role === 'ROLE_ADMIN' } catch { return false } })()
  async function load() {
    try {
      const [productResult, categoryResult] = await Promise.all([productApi.adminList({ size: 100, sort: 'createdAt,desc' }), categoryApi.list()])
      const rows = productResult.data?.content || []
      setProducts(rows); setCategories(Array.isArray(categoryResult.data) ? categoryResult.data : []); setError('')
    } catch (err) { setError(err.response?.data?.detail || 'The catalog service could not load admin products.') }
    finally { setLoading(false) }
  }
  useEffect(() => { if (isAdmin) load(); else setLoading(false) }, [])
  async function save(event) {
    event.preventDefault(); setBusy(true); setError('')
    const data = new FormData(event.currentTarget)
    const payload = { name: data.get('name'), description: data.get('description'), brand: data.get('brand') || null,
      price: data.get('price'), stock: Number(data.get('stock')), imageUrl: data.get('imageUrl'),
      categoryId: Number(data.get('categoryId')), active: data.has('active') }
    try {
      if (editing?.id) await productApi.adminUpdate(editing.id, payload)
      else await productApi.adminCreate(payload)
      setEditing(null); await load()
    } catch (err) { setError(err.response?.data?.detail || 'The product could not be saved.') }
    finally { setBusy(false) }
  }
  async function deactivate(product) {
    if (!window.confirm(`Remove “${product.name}” from the storefront?`)) return
    setBusy(true); setError('')
    try { await productApi.adminDeactivate(product.id); await load() }
    catch (err) { setError(err.response?.data?.detail || 'The product could not be removed.') }
    finally { setBusy(false) }
  }
  if (!localStorage.getItem('nexora_token')) return <main className="page-shell api-empty"><LockKeyhole /><h2>Sign in to continue.</h2><Link className="button button-dark" to="/login">Admin sign in</Link></main>
  if (!isAdmin) return <main className="page-shell api-empty"><ShieldCheck /><h2>Administrator access required.</h2><p>This catalog workspace is only available to an administrator account.</p><Link to="/account" className="button button-outline">Back to account</Link></main>
  const visible = products.filter((product) => `${product.name} ${product.brand || ''}`.toLowerCase().includes(search.toLowerCase()))
  return <main className="page-shell admin-page"><div className="breadcrumb"><Link to="/">Home</Link><span>/</span><span>Admin catalog</span></div><div className="admin-page-heading"><div><span className="eyebrow">NEXORA OPERATIONS</span><h1>Product <em>catalog.</em></h1><p>Manage product details, availability, and storefront visibility.</p></div><button className="button button-dark" onClick={() => setEditing({ active: true, stock: 0 })}><Plus size={16} /> Add product</button></div>
    {error && <p className="form-feedback form-error" role="alert">{error}</p>}
    {editing && <form key={editing.id || 'new-product'} className="admin-product-form" onSubmit={save}><div className="admin-form-head"><h2>{editing.id ? 'Edit product' : 'New product'}</h2><button type="button" className="icon-btn" onClick={() => setEditing(null)} aria-label="Close product form"><X /></button></div><div className="admin-product-fields"><label>Product name<input name="name" required maxLength="180" defaultValue={editing.name || ''} /></label><label>Brand<input name="brand" maxLength="100" defaultValue={editing.brand || ''} /></label><label className="admin-wide">Description<textarea name="description" required defaultValue={editing.description || ''} /></label><label>Price (USD)<input name="price" type="number" min="0" step="0.01" required defaultValue={editing.price || ''} /></label><label>Available stock<input name="stock" type="number" min="0" step="1" required defaultValue={editing.stock ?? 0} /></label><label>Category<select name="categoryId" required defaultValue={editing.category?.id || categories[0]?.id || ''}>{categories.map((category) => <option value={category.id} key={category.id}>{category.name}</option>)}</select></label><label>Image URL<input name="imageUrl" type="url" required maxLength="700" defaultValue={editing.imageUrl || ''} /></label></div><label className="admin-active-check"><input name="active" type="checkbox" defaultChecked={editing.active ?? true} /> Visible in the storefront</label><div className="admin-form-actions"><button type="button" className="button button-outline" onClick={() => setEditing(null)}>Cancel</button><button className="button button-dark" disabled={busy}>{busy ? 'Saving…' : 'Save product'}</button></div></form>}
    <div className="admin-catalog-toolbar"><label><Search size={16} /><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search products" /></label><span>{visible.length} products</span></div>
    {loading ? <div className="api-empty">Loading product catalog…</div> : <div className="admin-table-wrap"><table className="admin-products-table"><thead><tr><th>Product</th><th>Category</th><th>Price</th><th>Stock</th><th>Status</th><th>Actions</th></tr></thead><tbody>{visible.map((product) => <tr key={product.id}><td><div className="admin-product-cell"><img src={product.imageUrl} alt="" /><span><b>{product.name}</b><small>{product.brand || 'Unbranded'}</small></span></div></td><td>{product.category?.name}</td><td>{money(product.price)}</td><td>{product.stock}</td><td><span className={`admin-status ${product.active ? 'is-live' : ''}`}>{product.active ? 'Live' : 'Hidden'}</span></td><td><div className="admin-row-actions"><button disabled={busy} onClick={() => setEditing(product)}>Edit</button>{product.active && <button disabled={busy} onClick={() => deactivate(product)}>Remove</button>}</div></td></tr>)}</tbody></table>{!visible.length && <p className="admin-empty">No matching products.</p>}</div>}
  </main>
}

function AppFrame() { const { notice } = useStore(); return <><Header />{notice && <div className="store-toast" role="status">{notice}</div>}<Routes><Route path="/" element={<Home />} /><Route path="/shop" element={<Shop />} /><Route path="/product/:id" element={<Detail />} /><Route path="/cart" element={<Cart />} /><Route path="/wishlist" element={<Wishlist />} /><Route path="/login" element={<Auth />} /><Route path="/register" element={<Auth register />} /><Route path="/account" element={<Account />} /><Route path="/checkout" element={<CheckoutFlow />} /><Route path="/payment/success" element={<PaymentSuccess />} /><Route path="/orders" element={<Orders />} /><Route path="/admin/products" element={<AdminProducts />} /><Route path="*" element={<Home />} /></Routes><Footer /></> }
export default function App() { return <StoreProvider><AppFrame /></StoreProvider> }
