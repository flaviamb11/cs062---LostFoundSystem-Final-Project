
import { useState, useEffect } from 'react'
import './App.css'
import laptop from './assets/items/laptop.jpeg'
import phone from './assets/items/phone.png'
import calculator from './assets/items/calculator.jpeg'
import books from './assets/items/books.jpeg'
import backpack from './assets/items/backpack.jpeg'
import keys from './assets/items/keys.jpeg'
import waterBottle from './assets/items/water-bottle.jpeg'
import hoodie from './assets/items/hoodie.jpeg'
import headphones from './assets/items/headphones.png'
import wallet from './assets/items/wallet.jpeg'
import idCard from './assets/items/id-card.jpeg'
import miscellaneous from './assets/items/miscellenous.jpeg'

const itemImages = {
  laptop,
  phone,
  calculator,
  book: books,
  books,
  notebook: books,
  backpack,
  bag: backpack,
  keys,
  "water bottle": waterBottle,
  waterbottle: waterBottle,
  hoodie,
  clothing: hoodie,
  headphones,
  wallet,
  "id card": idCard,
  id: idCard,
  glasses: miscellaneous,
  "pencil case": miscellaneous
}

function App() {
  const [lostItems, setLostItems] = useState([])
  const [search, setSearch] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [searchResults, setSearchResults] = useState(null)
  const [searching, setSearching] = useState(false)
  const [searchError, setSearchError] = useState('')

  const [formData, setFormData] = useState({
    type: 'lost',
    itemName: '',
    category: '',
    description: '',
    location: '',
    date: '',
    contact: ''
  })

  const [submitting, setSubmitting] = useState(false)
  const [submitMessage, setSubmitMessage] = useState('')
  const [potentialMatches, setPotentialMatches] = useState([])

  useEffect(() => {
    fetch('http://localhost:8080/api/recent-lost')
      .then((response) => {
        if (!response.ok) throw new Error('Could not load reports.')
        return response.json()
      })
      .then((data) => {
        setLostItems(data)
        setLoading(false)
      })
      .catch(() => {
        setError('Unable to load reports. Please try again.')
        setLoading(false)
      })
  }, [])

  const displayedItems = searchResults !== null
    ? searchResults
    : lostItems

  const handleSearch = async (event) => {
    event.preventDefault()

    if (!search.trim()) {
      setSearchResults(null)
      setSearchError('')
      return
    }

    setSearching(true)
    setSearchError('')

    try {
      const response = await fetch(
        `http://localhost:8080/api/search?query=${encodeURIComponent(search)}`
      )

      if (!response.ok) {
        throw new Error('Search failed.')
      }

      const data = await response.json()
      setSearchResults(data)
    } catch {
      setSearchError('Unable to search reports. Please try again.')
    } finally {
      setSearching(false)
    }

    document.getElementById('lost-items')?.scrollIntoView({
      behavior: 'smooth'
    })
  }

  const handleSubmitReport = async (event) => {
    event.preventDefault()

    setSubmitting(true)
    setSubmitMessage('')
    setPotentialMatches([])

    try {
      const response = await fetch('http://localhost:8080/api/reports', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
      })

      if (!response.ok) {
        throw new Error(
          'Unable to submit report. Please check your details and try again.'
        )
      }

      const data = await response.json()

      setSubmitMessage(`Report submitted successfully! Your ID is ${data.id}.`)
      setPotentialMatches(data.matches || [])

      setFormData({
        type: 'lost',
        itemName: '',
        category: '',
        description: '',
        location: '',
        date: '',
        contact: ''
      })

      setSearchResults(null)

      const recentResponse = await fetch(
        'http://localhost:8080/api/recent-lost'
      )

      if (recentResponse.ok) {
        const recentData = await recentResponse.json()
        setLostItems(recentData)
      }

    } catch (error) {
      setSubmitMessage(error.message)
    } finally {
      setSubmitting(false)
    }
}

  return (
    <div className="app">

      <header className="navbar">
        <a href="#" className="brand">
          <span className="brand-mark">5C</span>
          <span className="brand-name">Lost & Found</span>
        </a>

        <nav className="nav-links">
          <a href="#lost-items">Lost Items</a>
          <a href="#how-it-works">How It Works</a>
          <a href="#features">Features</a>
        </nav>

        <a href="#report" className="nav-cta">
          Report an Item
        </a>
      </header>

      <main>

        <section className="hero">
          <div className="hero-content">
            <div className="hero-copy">
              <h1>
                Lost something?
                <br />
                Found something?
                <br />
                Get it reunited.
              </h1>

              <p>
                Help lost belongings find their way back home.
                Search reports and reconnect with the 5C community.
              </p>

              <a href="#how-it-works" className="hero-link">
                Learn how it works
              </a>
            </div>

            <form className="search-card" onSubmit={handleSearch}>
              <h2>Search lost items</h2>
              <p>Looking for something you've misplaced?</p>

              <label htmlFor="item-search">Item name, category, or ID</label>
              <input
                id="item-search"
                type="text"
                placeholder="e.g. Black wallet"
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value)
                  if (!event.target.value.trim()) {
                    setSearchResults(null)
                    setSearchError('')
                  }
                }}
              />

              <button type="submit" className="search-button">
                Search Items
              </button>

              <a href="#report" className="report-link">
                Have you found something? Report it
              </a>
            </form>
          </div>
        </section>

        <section className="recent-section" id="lost-items">
          <div className="section-heading">
            <div>
              <p className="eyebrow">THE 5 CLAREMONT COLLEGES COMMUNITY</p>
              <h2>Recently Reported Items</h2>
              <p>Browse recently reported lost belongings.</p>
            </div>

            <span className="item-count">{displayedItems.length} ITEMS</span>
          </div>

          {loading ? (
            <p className="empty-state">Loading reports...</p>
          ) : error ? (
            <p className="empty-state">{error}</p>
          ) :displayedItems.length > 0 ? (
            <div className="item-grid">
              {displayedItems.map((item) => (
                <article className="item-card" key={item.id}>
                <div className="item-image">
                  <img
                    src={
                      itemImages[item.itemName.toLowerCase()] ||  miscellaneous
                    }
                    alt={item.itemName}
                  />
                </div>

                  <div className="item-card-content">
                    <span className="item-category">{item.category}</span>
                    <h3>{item.itemName}</h3>
                    <p className="item-description">{item.description}</p>

                    <p className="item-location">
                      <span>Location:</span> {item.location}
                    </p>

                    <p className="item-date">
                      Reported: {item.date}
                    </p>

                    <span className="item-id">{item.id}</span>
                  </div>
                </article>
              ))}
            </div>
          ) : (
            <div className="empty-state">
              <p>No matching items found.</p>
              <button onClick={() => setSearch('')}>
                Clear Search
              </button>
            </div>
          )}
        </section>

        <section className="how-section" id="how-it-works">
          <div className="section-heading centered">
            <p className="eyebrow">A SIMPLE PROCESS</p>
            <h2>How It Works</h2>
            <p>Four steps to help belongings find their owners.</p>
          </div>

          <div className="how-grid">
            <article className="how-card">
              <span className="step-number">01</span>
              <h3>Report</h3>
              <p>Submit details about an item you've lost or found.</p>
            </article>

            <article className="how-card">
              <span className="step-number">02</span>
              <h3>Search</h3>
              <p>Browse reports to identify potentially matching items.</p>
            </article>

            <article className="how-card">
              <span className="step-number">03</span>
              <h3>Connect</h3>
              <p>Coordinate with the community to verify ownership.</p>
            </article>

            <article className="how-card">
              <span className="step-number">04</span>
              <h3>Recover</h3>
              <p>Help belongings make their way back to their owners.</p>
            </article>
          </div>
        </section>

        <section className="features-section" id="features">
          <div className="features-content">
            <p className="eyebrow">BUILT FOR THE 5 CLAREMONT COLLEGES</p>
            <h2>Making item recovery easier.</h2>
            <p>
              One shared place for the Claremont Colleges community
              to report and search for lost belongings.
            </p>
          </div>

          <div className="features-grid">
            <article className="feature-card">
              <h3>Centralized Reports</h3>
              <p>Search reports from one shared community platform.</p>
            </article>

            <article className="feature-card">
              <h3>Faster Searching</h3>
              <p>Find reports using item names, categories, and locations.</p>
            </article>

            <article className="feature-card">
              <h3>Privacy Matters</h3>
              <p>Keep identifying details private to help prevent false claims.</p>
            </article>

            <article className="feature-card">
              <h3>Community Powered</h3>
              <p>Help students across the five colleges recover their belongings.</p>
            </article>
          </div>
        </section>

        <section className="report-section" id="report">
          <div className="report-heading">
            <p className="eyebrow">HELP SOMEONE FIND THEIR BELONGINGS</p>
            <h2>Every report brings someone closer to what they've lost.</h2>
            <p>
              Whether you've misplaced something or picked up an item,
              let the 5C community know.
            </p>

            <div className="report-info">
              <div>
                <span>01</span>
                <h3>Share the details</h3>
                <p>Describe the item and where it was lost or found.</p>
              </div>

              <div>
                <span>02</span>
                <h3>Get a report ID</h3>
                <p>Keep your unique ID so you can search for your report later.</p>
              </div>

              <div>
                <span>03</span>
                <h3>Reconnect</h3>
                <p>Use the report details to help verify and recover belongings.</p>
              </div>
            </div>
          </div>

          <form className="report-form" onSubmit={handleSubmitReport}>
            <label htmlFor="report-type">Report Type</label>
            <select
              id="report-type"
              name="type"
              value={formData.type}
              onChange={(event) =>
                setFormData({ ...formData, type: event.target.value })
              }
            >
              <option value="lost">I lost an item</option>
              <option value="found">I found an item</option>
            </select>

            <label htmlFor="item-name">Item Name</label>
            <input
              id="item-name"
              name="itemName"
              value={formData.itemName}
              onChange={(event) =>
                setFormData({ ...formData, itemName: event.target.value })
              }
              required
            />
            
            <label htmlFor="category">Category</label>
            <select
              id="category"
              name="category"
              value={formData.category === 'Other' || ![
                'Electronics',
                'Clothing',
                'Bags',
                'Books & Stationery',
                'Accessories',
                'Keys',
                'Water Bottles'
              ].includes(formData.category)
                ? 'Other'
                : formData.category}
              onChange={(event) =>
                setFormData({ ...formData, category: event.target.value })
              }
              required
            >
              <option value="">Select a category</option>
              <option value="Electronics">Electronics</option>
              <option value="Clothing">Clothing</option>
              <option value="Bags">Bags</option>
              <option value="Books & Stationery">Books & Stationery</option>
              <option value="Accessories">Accessories</option>
              <option value="Keys">Keys</option>
              <option value="Water Bottles">Water Bottles</option>
              <option value="Other">Other</option>
            </select>

            {(formData.category === 'Other' ||
              ![
                '',
                'Electronics',
                'Clothing',
                'Bags',
                'Books & Stationery',
                'Accessories',
                'Keys',
                'Water Bottles'
              ].includes(formData.category)) && (
              <input
                type="text"
                placeholder="Enter your category"
                value={formData.category === 'Other' ? '' : formData.category}
                onChange={(event) =>
                  setFormData({ ...formData, category: event.target.value })
                }
                required
              />
            )}

            <label htmlFor="description">Description</label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={(event) =>
                setFormData({ ...formData, description: event.target.value })
              }
              required
            />

            <label htmlFor="location">Location</label>
            <input
              id="location"
              name="location"
              value={formData.location}
              onChange={(event) =>
                setFormData({ ...formData, location: event.target.value })
              }
              required
            />

            <label htmlFor="date">Date Lost or Found</label>
            <input
              id="date"
              type="date"
              name="date"
              value={formData.date}
              onChange={(event) =>
                setFormData({ ...formData, date: event.target.value })
              }
              required
            />

            <label htmlFor="contact">Contact Information</label>
            <input
              id="contact"
              name="contact"
              value={formData.contact}
              onChange={(event) =>
                setFormData({ ...formData, contact: event.target.value })
              }
              placeholder="Email address"
              required
            />

            <button type="submit" disabled={submitting}>
              {submitting ? 'Submitting...' : 'Submit Report'}
            </button>

            {submitMessage && (
              <p className="submit-message">{submitMessage}</p>
            )}
          </form>

          {potentialMatches.length > 0 && (
            <div className="potential-matches">
              <h3>Potential Matches</h3>
              <p>These reports may correspond to your submitted item.</p>

              <div className="matches-grid">
                {potentialMatches.map((match) => (
                  <article
                    className="match-card"
                    key={`${match.lostReport.id}-${match.foundReport.id}`}
                  >
                    <h4>Match Score: {match.score.toFixed(2)}</h4>

                    <div className="match-report">
                      <span>Lost Item</span>
                      <h5>{match.lostReport.itemName}</h5>
                      <p>{match.lostReport.description}</p>
                      <p>Category: {match.lostReport.category}</p>
                      <p>Location: {match.lostReport.location}</p>
                      <p>Report ID: {match.lostReport.id}</p>
                    </div>

                    <div className="match-report">
                      <span>Found Item</span>
                      <h5>{match.foundReport.itemName}</h5>
                      <p>{match.foundReport.description}</p>
                      <p>Category: {match.foundReport.category}</p>
                      <p>Location: {match.foundReport.location}</p>
                      <p>Report ID: {match.foundReport.id}</p>
                    </div>
                  </article>
                ))}
              </div>
            </div>
          )}
        </section>

      </main>

      <footer className="footer">
        <a href="#" className="footer-brand">5C Lost & Found</a>
        <span>Connecting the Claremont Colleges.</span>
      </footer>

    </div>
  )
}

export default App
