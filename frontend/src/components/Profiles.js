import React, { useState, useEffect } from 'react';
import { profilesAPI } from '../services/api';
import { trace, context } from '@opentelemetry/api';

function Profiles() {
  const [profiles, setProfiles] = useState([]);
  const [selectedProfile, setSelectedProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [generating, setGenerating] = useState(false);

  useEffect(() => {
    loadProfiles();
  }, []);

  const loadProfiles = async () => {
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('loadProfiles', {
      attributes: {
        'component': 'Profiles',
        'action': 'load_all_profiles',
      },
    });

    try {
      setLoading(true);
      setError(null);
      const response = await profilesAPI.getAll();
      setProfiles(response.data.profiles || []);
      span.setAttribute('profiles.count', response.data.profiles?.length || 0);
      span.setStatus({ code: 1 }); // OK
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      if (err.code === 'ECONNREFUSED' || err.message.includes('Network Error') || !err.response) {
        setError('Cannot connect to backend. Please make sure the backend is running on http://localhost:8080');
      } else {
        setError('Failed to load profiles: ' + (err.response?.data?.message || err.message));
      }
    } finally {
      setLoading(false);
      span.end();
    }
  };

  const handleGenerate = async () => {
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('generateProfiles', {
      attributes: {
        'component': 'Profiles',
        'action': 'generate_profiles',
        'user.interaction': 'button_click',
      },
    });

    try {
      setGenerating(true);
      setError(null);
      await profilesAPI.generate();
      span.setStatus({ code: 1 }); // OK
      setTimeout(() => {
        loadProfiles();
        setGenerating(false);
      }, 2000);
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      setError('Failed to generate profiles: ' + (err.response?.data?.message || err.message));
      setGenerating(false);
    } finally {
      span.end();
    }
  };

  const handleViewProfile = async (userId) => {
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('viewProfile', {
      attributes: {
        'component': 'Profiles',
        'action': 'view_profile',
        'user.id': userId,
        'user.interaction': 'button_click',
      },
    });

    try {
      setError(null);
      const response = await profilesAPI.getById(userId);
      setSelectedProfile(response.data);
      
      // Add profile details as span attributes
      if (response.data) {
        span.setAttribute('profile.type', response.data.profileType || 'UNKNOWN');
        span.setAttribute('profile.total_operations', response.data.statistics?.totalOperations || 0);
        span.setAttribute('profile.user_name', response.data.userInfo?.name || 'N/A');
      }
      
      span.setStatus({ code: 1 }); // OK
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      setError('Failed to load profile: ' + (err.response?.data?.message || err.message));
    } finally {
      span.end();
    }
  };

  const getProfileTypeBadge = (type) => {
    const badges = {
      READ_HEAVY: 'badge-read',
      WRITE_HEAVY: 'badge-write',
      PRICE_SEARCHER: 'badge-price',
      BALANCED: 'badge-balanced',
    };
    return badges[type] || 'badge-balanced';
  };

  if (loading) {
    return <div className="loading">Loading profiles...</div>;
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h2>User Profiles</h2>
        <button className="button" onClick={handleGenerate} disabled={generating}>
          {generating ? 'Generating...' : 'Generate Profiles'}
        </button>
      </div>

      {error && <div className="error">{error}</div>}

      {selectedProfile ? (
        <div>
          <button className="button" onClick={() => setSelectedProfile(null)} style={{ marginBottom: '20px' }}>
            ← Back to List
          </button>
          <div className="profile-detail">
            <h3>Profile Details - User {selectedProfile.userId}</h3>
            <div className="stats-grid">
              <div className="stat-card">
                <h3>{selectedProfile.statistics?.totalOperations || 0}</h3>
                <p>Total Operations</p>
              </div>
              <div className="stat-card">
                <h3>{selectedProfile.statistics?.readOperations || 0}</h3>
                <p>Read Operations</p>
              </div>
              <div className="stat-card">
                <h3>{selectedProfile.statistics?.writeOperations || 0}</h3>
                <p>Write Operations</p>
              </div>
              <div className="stat-card">
                <h3>{selectedProfile.statistics?.searchOperations || 0}</h3>
                <p>Search Operations</p>
              </div>
            </div>
            <div style={{ marginTop: '30px' }}>
              <h4>User Information</h4>
              <p><strong>Name:</strong> {selectedProfile.userInfo?.name || 'N/A'}</p>
              <p><strong>Email:</strong> {selectedProfile.userInfo?.email || 'N/A'}</p>
              <p><strong>Age:</strong> {selectedProfile.userInfo?.age || 'N/A'}</p>
            </div>
            <div style={{ marginTop: '30px' }}>
              <h4>Profile Type</h4>
              <span className={`badge ${getProfileTypeBadge(selectedProfile.profileType)}`}>
                {selectedProfile.profileType || 'UNKNOWN'}
              </span>
            </div>
            <div style={{ marginTop: '30px' }}>
              <h4>Operation Breakdown</h4>
              <table className="table">
                <thead>
                  <tr>
                    <th>Operation</th>
                    <th>Count</th>
                  </tr>
                </thead>
                <tbody>
                  {selectedProfile.operationBreakdown &&
                    Object.entries(selectedProfile.operationBreakdown).map(([op, count]) => (
                      <tr key={op}>
                        <td>{op}</td>
                        <td>{count}</td>
                      </tr>
                    ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      ) : (
        <div>
          <p style={{ marginBottom: '20px' }}>Total Profiles: {profiles.length}</p>
          <table className="table">
            <thead>
              <tr>
                <th>User ID</th>
                <th>User Name</th>
                <th>Profile Type</th>
                <th>Total Operations</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {profiles.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ textAlign: 'center', padding: '40px' }}>
                    No profiles found. Click "Generate Profiles" to create them.
                  </td>
                </tr>
              ) : (
                profiles.map((profile) => (
                  <tr key={profile.userId}>
                    <td>{profile.userId}</td>
                    <td>{profile.userName || 'Unknown'}</td>
                    <td>
                      <span className={`badge ${getProfileTypeBadge(profile.profileType)}`}>
                        {profile.profileType || 'UNKNOWN'}
                      </span>
                    </td>
                    <td>{profile.totalOperations || 0}</td>
                    <td>
                      <button
                        className="button"
                        onClick={() => handleViewProfile(profile.userId)}
                        style={{ padding: '8px 16px', fontSize: '14px' }}
                      >
                        View Details
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default Profiles;

