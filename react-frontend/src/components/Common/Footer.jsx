import React from 'react';

const Footer = () => {
  return (
    <footer style={{
      padding: '40px 20px',
      background: '#1a1a1a',
      color: '#e0e0e0',
      marginTop: 'auto',
      borderTop: '1px solid #333',
      textAlign: 'center'
    }}>
      <div style={{ maxWidth: '1200px', margin: '0 auto' }}>
        <h3 style={{ color: '#ffffff', marginBottom: '15px' }}>compaine STARLAB</h3>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <p style={{ margin: 0 }}>
            <strong>Contact Number:</strong> +91 8262921007
          </p>
          <p style={{ margin: 0 }}>
            <strong>Email Address:</strong> <a href="mailto:starlabs0407@gmail.com" style={{ color: '#9e9e9e', textDecoration: 'none' }}>starlabs0407@gmail.com</a>
          </p>
        </div>
        <p style={{ marginTop: '30px', fontSize: '0.9rem', color: '#666' }}>
          &copy; {new Date().getFullYear()} STARLAB. All rights reserved.
        </p>
      </div>
    </footer>
  );
};

export default Footer;
