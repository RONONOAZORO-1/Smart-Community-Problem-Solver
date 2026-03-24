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