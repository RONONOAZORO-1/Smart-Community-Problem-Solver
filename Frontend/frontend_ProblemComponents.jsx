// src/components/Problem/ProblemList.jsx
import React, { useState } from 'react';
import { useFetch, usePagination } from '../../hooks';
import { problemAPI } from '../../services/api';
import ProblemCard from './ProblemCard';
import ProblemFilter from './ProblemFilter';
import './ProblemList.css';

const ProblemList = () => {
  const { page, nextPage, prevPage, reset } = usePagination(0, 10);
  const [filters, setFilters] = useState({
    status: '',
    severity: '',
    category: '',
  });

  const { data, loading, error, refetch } = useFetch(
    () => problemAPI.getAllProblems(page, 10, filters),
    [page, filters]
  );

  const handleFilterChange = (newFilters) => {
    setFilters(newFilters);
    reset();
  };

  return (
    <div className="problem-list-container">
      <h1>Community Problems</h1>
      
      <ProblemFilter onFilterChange={handleFilterChange} />
      
      {error && <div className="alert alert-error">{error}</div>}
      
      {loading ? (
        <div className="loading-spinner">Loading problems...</div>
      ) : data?.content?.length > 0 ? (
        <>
          <div className="problems-grid">
            {data.content.map((problem) => (
              <ProblemCard key={problem.id} problem={problem} />
            ))}
          </div>
          
          <div className="pagination">
            <button onClick={prevPage} disabled={page === 0}>
              Previous
            </button>
            <span>Page {page + 1} of {Math.ceil(data.totalElements / 10)}</span>
            <button onClick={nextPage} disabled={!data.last}>
              Next
            </button>
          </div>
        </>
      ) : (
        <p className="no-data">No problems found</p>
      )}
    </div>
  );
};

export default ProblemList;

// ============= ProblemCard Component =============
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
// src/components/Problem/ProblemDetail.jsx
import React, { useState } from 'react';
import { useParams } from 'react-router-dom';
import { useFetch } from '../../hooks';
import { problemAPI, volunteerAPI } from '../../services/api';
import { useAuth } from '../../hooks/useAuth';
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
// src/components/Problem/CreateProblem.jsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm, useLocation } from '../../hooks';
import { problemAPI } from '../../services/api';
import './CreateProblem.css';

const CreateProblem = () => {
  const navigate = useNavigate();
  const { location } = useLocation();
  const [uploading, setUploading] = useState(false);
  const [preview, setPreview] = useState(null);

  const { values, errors, handleChange, handleBlur, handleSubmit } = useForm(
    {
      title: '',
      description: '',
      category: '',
      severity: 'MEDIUM',
      address: '',
      latitude: location?.latitude || '',
      longitude: location?.longitude || '',
      photo: null,
    },
    async (values) => {
      setUploading(true);
      try {
        const formData = new FormData();
        formData.append('title', values.title);
        formData.append('description', values.description);
        formData.append('category', values.category);
        formData.append('severity', values.severity);
        formData.append('address', values.address);
        formData.append('latitude', values.latitude);
        formData.append('longitude', values.longitude);
        
        if (values.photo) {
          formData.append('photo', values.photo);
        }

        await problemAPI.createProblem(formData);
        navigate('/problems');
      } catch (err) {
        alert('Failed to create problem: ' + err.message);
      } finally {
        setUploading(false);
      }
    }
  );

  const handlePhotoChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      handleChange(e);
      const reader = new FileReader();
      reader.onloadend = () => {
        setPreview(reader.result);
      };
      reader.readAsDataURL(file);
    }
  };

  return (
    <div className="create-problem-container">
      <h1>Report a Problem</h1>
      
      <form onSubmit={handleSubmit} className="problem-form">
        <div className="form-group">
          <label htmlFor="title">Problem Title *</label>
          <input
            type="text"
            id="title"
            name="title"
            value={values.title}
            onChange={handleChange}
            onBlur={handleBlur}
            placeholder="e.g., Large pothole on Main Street"
            required
          />
          {errors.title && <span className="error">{errors.title}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="description">Description</label>
          <textarea
            id="description"
            name="description"
            value={values.description}
            onChange={handleChange}
            onBlur={handleBlur}
            placeholder="Describe the problem in detail"
            rows="4"
          />
        </div>

        <div className="form-row">
          <div className="form-group">
            <label htmlFor="category">Category *</label>
            <select
              id="category"
              name="category"
              value={values.category}
              onChange={handleChange}
              onBlur={handleBlur}
              required
            >
              <option value="">Select category</option>
              <option value="POTHOLE">Pothole</option>
              <option value="WATER_LEAK">Water Leak</option>
              <option value="WASTE">Waste</option>
              <option value="STREET_LIGHT">Street Light</option>
              <option value="TREE_HAZARD">Tree Hazard</option>
              <option value="DRAINAGE">Drainage</option>
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="severity">Severity</label>
            <select
              id="severity"
              name="severity"
              value={values.severity}
              onChange={handleChange}
            >
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="CRITICAL">Critical</option>
            </select>
          </div>
        </div>

        <div className="form-group">
          <label htmlFor="address">Address *</label>
          <input
            type="text"
            id="address"
            name="address"
            value={values.address}
            onChange={handleChange}
            onBlur={handleBlur}
            placeholder="Problem location address"
            required
          />
        </div>

        <div className="form-row">
          <div className="form-group">
            <label htmlFor="latitude">Latitude</label>
            <input
              type="number"
              id="latitude"
              name="latitude"
              value={values.latitude}
              onChange={handleChange}
              step="0.0001"
              placeholder="19.1136"
            />
          </div>

          <div className="form-group">
            <label htmlFor="longitude">Longitude</label>
            <input
              type="number"
              id="longitude"
              name="longitude"
              value={values.longitude}
              onChange={handleChange}
              step="0.0001"
              placeholder="72.8697"
            />
          </div>
        </div>

        <div className="form-group">
          <label htmlFor="photo">Photo</label>
          <input
            type="file"
            id="photo"
            name="photo"
            onChange={handlePhotoChange}
            accept="image/*"
          />
          {preview && (
            <img src={preview} alt="Preview" className="photo-preview" />
          )}
        </div>

        <button type="submit" disabled={uploading} className="btn-primary">
          {uploading ? 'Submitting...' : 'Report Problem'}
        </button>
      </form>
    </div>
  );
};

export default CreateProblem;

// ============= ProblemFilter Component =============
// src/components/Problem/ProblemFilter.jsx
import React, { useState } from 'react';
import { useDebounce } from '../../hooks';

const ProblemFilter = ({ onFilterChange }) => {
  const [filters, setFilters] = useState({
    status: '',
    severity: '',
    category: '',
    search: '',
  });

  const debouncedSearch = useDebounce(filters.search, 300);

  React.useEffect(() => {
    onFilterChange(filters);
  }, [debouncedSearch, filters.status, filters.severity, filters.category]);

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilters((prev) => ({ ...prev, [name]: value }));
  };

  return (
    <div className="problem-filter">
      <input
        type="text"
        name="search"
        placeholder="Search problems..."
        value={filters.search}
        onChange={handleFilterChange}
        className="filter-input"
      />

      <select
        name="status"
        value={filters.status}
        onChange={handleFilterChange}
        className="filter-select"
      >
        <option value="">All Status</option>
        <option value="REPORTED">Reported</option>
        <option value="IN_PROGRESS">In Progress</option>
        <option value="RESOLVED">Resolved</option>
      </select>

      <select
        name="severity"
        value={filters.severity}
        onChange={handleFilterChange}
        className="filter-select"
      >
        <option value="">All Severity</option>
        <option value="LOW">Low</option>
        <option value="MEDIUM">Medium</option>
        <option value="HIGH">High</option>
        <option value="CRITICAL">Critical</option>
      </select>

      <select
        name="category"
        value={filters.category}
        onChange={handleFilterChange}
        className="filter-select"
      >
        <option value="">All Categories</option>
        <option value="POTHOLE">Pothole</option>
        <option value="WATER_LEAK">Water Leak</option>
        <option value="WASTE">Waste</option>
        <option value="STREET_LIGHT">Street Light</option>
      </select>
    </div>
  );
};

export default ProblemFilter;
