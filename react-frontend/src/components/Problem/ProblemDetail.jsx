// src/components/Problem/ProblemDetail.jsx
import React, { useState } from 'react';
import { useParams } from 'react-router-dom';
import { useFetch } from '../../hooks';
import { problemAPI, volunteerAPI } from '../../services/api';
import { useAuth } from '../../hooks';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import './ProblemDetail.css';

const ProblemDetail = () => {
  const { id } = useParams();
  const { user } = useAuth();
  const [accepting, setAccepting] = useState(false);
  
  const { data: problem, loading, error } = useFetch(
    () => problemAPI.getProblemById(id),
    [id]
  );

  const handleAccept = async () => {
    try {
      setAccepting(true);
      await volunteerAPI.acceptProblem(id);
      alert('Problem accepted! Check your assignments.');
    } catch (err) {
      alert('Failed to accept problem: ' + err.message);
    } finally {
      setAccepting(false);
    }
  };

  if (loading) return <div>Loading...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;
  if (!problem) return <div>Problem not found</div>;

  return (
    <div className="problem-detail-container">
      <div className="detail-header">
        <h1>{problem.title}</h1>
        <span className="severity-badge" style={{ backgroundColor: getSeverityColor(problem.severity) }}>
          {problem.severity}
        </span>
      </div>

      <div className="detail-content">
        {problem.photoUrl && (
          <img src={problem.photoUrl} alt={problem.title} className="detail-photo" />
        )}

        <div className="detail-info">
          <h3>Description</h3>
          <p>{problem.description}</p>

          <h3>Location</h3>
          <p>{problem.address}</p>
          
          {problem.latitude && problem.longitude && (
            <MapContainer center={[problem.latitude, problem.longitude]} zoom={15} style={{ height: '400px' }}>
              <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
              <Marker position={[problem.latitude, problem.longitude]}>
                <Popup>{problem.title}</Popup>
              </Marker>
            </MapContainer>
          )}

          <h3>Reported by</h3>
          <p>{problem.reportedBy?.fullName}</p>

          <h3>Status</h3>
          <p className={`status status-${problem.status.toLowerCase()}`}>
            {problem.status}
          </p>

          {problem.status === 'REPORTED' && user?.role === 'VOLUNTEER' && (
            <button onClick={handleAccept} disabled={accepting} className="btn-primary">
              {accepting ? 'Accepting...' : 'Accept Problem'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

const getSeverityColor = (severity) => {
  const colors = {
    LOW: '#4CAF50',
    MEDIUM: '#FFC107',
    HIGH: '#FF9800',
    CRITICAL: '#F44336',
  };
  return colors[severity] || '#999';
};

export default ProblemDetail;

// ============= CreateProblem Component =============
