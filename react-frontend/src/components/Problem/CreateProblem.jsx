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