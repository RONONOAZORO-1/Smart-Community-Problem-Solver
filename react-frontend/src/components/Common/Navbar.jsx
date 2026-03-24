import React from 'react';
import { Link } from 'react-router-dom';

const Navbar = () => {
  return (
    <nav style={{
      padding: '20px',
      background: '#1a1a1a',
      borderBottom: '1px solid #333',
      display: 'flex',
      justifyContent: 'center',
      gap: '20px'
    }}>
      <Link to='/' style={{ color: '#e0e0e0', textDecoration: 'none', fontWeight: '500' }}>Home</Link>
      <Link to='/problems' style={{ color: '#e0e0e0', textDecoration: 'none', fontWeight: '500' }}>Problems</Link>
      <Link to='/login' style={{ color: '#e0e0e0', textDecoration: 'none', fontWeight: '500' }}>Login</Link>
      <Link to='/dashboard' style={{ color: '#e0e0e0', textDecoration: 'none', fontWeight: '500' }}>Dashboard</Link>
    </nav>
  );
};

export default Navbar;
