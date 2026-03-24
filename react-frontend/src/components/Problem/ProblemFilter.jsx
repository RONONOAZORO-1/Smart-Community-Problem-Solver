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
