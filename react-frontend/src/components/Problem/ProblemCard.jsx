// src/components/Problem/ProblemCard.jsx
import React from 'react';
import { Link } from 'react-router-dom';
import { MapPin, Eye, AlertCircle } from 'lucide-react';

const ProblemCard = ({ problem }) => {
  const getSeverityColor = (severity) => {
    const colors = {
      LOW: '#4CAF50',
      MEDIUM: '#FFC107',
      HIGH: '#FF9800',
      CRITICAL: '#F44336',
    };
    return colors[severity] || '#999';
  };

  const getStatusLabel = (status) => {
    const labels = {
      REPORTED: 'Reported',
      IN_PROGRESS: 'In Progress',
      RESOLVED: 'Resolved',
      CLOSED: 'Closed',
      REJECTED: 'Rejected',
    };
    return labels[status] || status;
  };

  return (
    <div className="problem-card">
      {problem.photoUrl && (
        <img src={problem.photoUrl} alt={problem.title} className="problem-photo" />
      )}
      
      <div className="problem-content">
        <div className="problem-header">
          <h3>{problem.title}</h3>
          <span
            className="severity-badge"
            style={{ backgroundColor: getSeverityColor(problem.severity) }}
          >
            {problem.severity}
          </span>
        </div>
        
        <p className="problem-description">{problem.description?.substring(0, 100)}...</p>
        
        <div className="problem-meta">
          <div className="meta-item">
            <MapPin size={16} />
            <span>{problem.address}</span>
          </div>
          <div className="meta-item">
            <Eye size={16} />
            <span>{problem.viewCount} views</span>
          </div>
        </div>
        
        <div className="problem-footer">
          <span className={`status status-${problem.status.toLowerCase()}`}>
            {getStatusLabel(problem.status)}
          </span>
          <Link to={`/problems/${problem.id}`} className="btn-view">
            View Details
          </Link>
        </div>
      </div>
    </div>
  );
};

export default ProblemCard;

// ============= ProblemDetail Component =============