import React, { useState } from 'react';
import Users from './components/Users';
import Products from './components/Products';
import Profiles from './components/Profiles';
import './index.css';

function App() {
  const [activeTab, setActiveTab] = useState('profiles');

  return (
    <div className="app">
      <div className="header">
        <h1>User Profiling Application</h1>
        <p>Manage users, products, and view user profiles</p>
      </div>

      <div className="nav">
        <button
          className={`nav-button ${activeTab === 'profiles' ? 'active' : ''}`}
          onClick={() => setActiveTab('profiles')}
        >
          User Profiles
        </button>
        <button
          className={`nav-button ${activeTab === 'users' ? 'active' : ''}`}
          onClick={() => setActiveTab('users')}
        >
          Users
        </button>
        <button
          className={`nav-button ${activeTab === 'products' ? 'active' : ''}`}
          onClick={() => setActiveTab('products')}
        >
          Products
        </button>
      </div>

      <div className="content">
        {activeTab === 'profiles' && <Profiles />}
        {activeTab === 'users' && <Users />}
        {activeTab === 'products' && <Products />}
      </div>
    </div>
  );
}

export default App;

