import React, { useState, useEffect } from 'react';
import { studentAPI, skillAPI } from '@/services/api';
import { useAuthStore, useStudentStore } from '@/store/useStore';

export default function DashboardPage() {
  const user = useAuthStore((state) => state.user);
  const profile = useStudentStore((state) => state.profile);
  const setProfile = useStudentStore((state) => state.setProfile);
  const [activeTab, setActiveTab] = useState('profile');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      setLoading(true);
      const response = await studentAPI.getProfile(user.id);
      setProfile(response.data);
    } catch (error) {
      console.error('Error loading profile:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4">
        <div className="bg-white rounded-lg shadow-lg p-8 mb-8">
          <h1 className="text-3xl font-bold mb-2">Welcome, {user?.firstName}! 👋</h1>
          <p className="text-gray-600">
            {profile?.careerGoal
              ? `Your career goal: ${profile.careerGoal}`
              : 'Complete your profile to get started'}
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
          <div className="card text-center">
            <div className="text-3xl font-bold text-blue-600">{profile?.skills?.length || 0}</div>
            <p className="text-gray-600">Skills Added</p>
          </div>

          <div className="card text-center">
            <div className="text-3xl font-bold text-green-600">{profile?.educationLevel || '-'}</div>
            <p className="text-gray-600">Education Level</p>
          </div>

          <div className="card text-center">
            <div className="text-3xl font-bold text-purple-600">{profile?.yearsOfExperience || 0}</div>
            <p className="text-gray-600">Years Experience</p>
          </div>

          <div className="card text-center">
            <div className="text-3xl font-bold text-orange-600">{profile?.availabilityHoursPerWeek || 0}</div>
            <p className="text-gray-600">Hours/Week Available</p>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow-lg">
          <div className="flex border-b">
            <button
              onClick={() => setActiveTab('profile')}
              className={`px-6 py-4 font-semibold ${activeTab === 'profile' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-600'}`}
            >
              Profile
            </button>
            <button
              onClick={() => setActiveTab('skills')}
              className={`px-6 py-4 font-semibold ${activeTab === 'skills' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-600'}`}
            >
              Skills
            </button>
            <button
              onClick={() => setActiveTab('recommendations')}
              className={`px-6 py-4 font-semibold ${activeTab === 'recommendations' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-600'}`}
            >
              Recommendations
            </button>
          </div>

          <div className="p-8">
            {activeTab === 'profile' && <ProfileTab profile={profile} setProfile={setProfile} />}
            {activeTab === 'skills' && <SkillsTab profile={profile} loadProfile={loadProfile} />}
            {activeTab === 'recommendations' && <RecommendationsTab profile={profile} loadProfile={loadProfile} />}
          </div>
        </div>
      </div>
    </div>
  );
}

function ProfileTab({ profile, setProfile }) {
  const [formData, setFormData] = useState(profile || {});
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    setFormData(profile || {});
  }, [profile]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const response = await studentAPI.updateProfile(profile.id, formData);
      setProfile(response.data);
      alert('Profile updated successfully!');
    } catch (error) {
      alert('Error updating profile');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-semibold mb-2">Career Goal</label>
          <input
            type="text"
            name="careerGoal"
            value={formData.careerGoal || ''}
            onChange={handleChange}
            className="input-field"
          />
        </div>

        <div>
          <label className="block text-sm font-semibold mb-2">Education Level</label>
          <select
            name="educationLevel"
            value={formData.educationLevel || ''}
            onChange={handleChange}
            className="input-field"
          >
            <option>High School</option>
            <option>Bachelor</option>
            <option>Master</option>
            <option>PhD</option>
          </select>
        </div>

        <div>
          <label className="block text-sm font-semibold mb-2">Years of Experience</label>
          <input
            type="number"
            name="yearsOfExperience"
            value={formData.yearsOfExperience || 0}
            onChange={handleChange}
            className="input-field"
          />
        </div>

        <div>
          <label className="block text-sm font-semibold mb-2">Hours/Week Available</label>
          <input
            type="number"
            name="availabilityHoursPerWeek"
            value={formData.availabilityHoursPerWeek || 0}
            onChange={handleChange}
            className="input-field"
          />
        </div>

        <div>
          <label className="block text-sm font-semibold mb-2">Learning Style</label>
          <select
            name="preferredLearningStyle"
            value={formData.preferredLearningStyle || ''}
            onChange={handleChange}
            className="input-field"
          >
            <option>Video</option>
            <option>Reading</option>
            <option>Hands-on</option>
            <option>Mixed</option>
          </select>
        </div>

        <div>
          <label className="block text-sm font-semibold mb-2">Budget Range</label>
          <select
            name="budgetRange"
            value={formData.budgetRange || ''}
            onChange={handleChange}
            className="input-field"
          >
            <option>Free</option>
            <option>Low ($0-50)</option>
            <option>Medium ($50-200)</option>
            <option>High ($200+)</option>
          </select>
        </div>
      </div>

      <div>
        <label className="block text-sm font-semibold mb-2">Interests</label>
        <textarea
          name="interests"
          value={formData.interests || ''}
          onChange={handleChange}
          rows="4"
          className="input-field"
        />
      </div>

      <button
        type="submit"
        disabled={loading}
        className="btn-primary disabled:opacity-50"
      >
        {loading ? 'Updating...' : 'Update Profile'}
      </button>
    </form>
  );
}

function SkillsTab({ profile, loadProfile }) {
  const [newSkill, setNewSkill] = useState({
    skillName: '',
    proficiencyLevel: 3,
    category: 'Programming Language',
    description: '',
  });
  const [loading, setLoading] = useState(false);

  const handleAddSkill = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await skillAPI.addSkill(profile.id, newSkill);
      setNewSkill({
        skillName: '',
        proficiencyLevel: 3,
        category: 'Programming Language',
        description: '',
      });
      loadProfile();
    } catch (error) {
      alert('Error adding skill');
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteSkill = async (skillId) => {
    if (window.confirm('Are you sure?')) {
      try {
        await skillAPI.deleteSkill(skillId);
        loadProfile();
      } catch (error) {
        alert('Error deleting skill');
      }
    }
  };

  return (
    <div>
      <form onSubmit={handleAddSkill} className="bg-gray-50 p-6 rounded-lg mb-6">
        <h3 className="text-xl font-semibold mb-4">Add New Skill</h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
          <div>
            <label className="block text-sm font-semibold mb-2">Skill Name</label>
            <input
              type="text"
              value={newSkill.skillName}
              onChange={(e) => setNewSkill({ ...newSkill, skillName: e.target.value })}
              className="input-field"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-semibold mb-2">Proficiency Level (1-5)</label>
            <input
              type="number"
              min="1"
              max="5"
              value={newSkill.proficiencyLevel}
              onChange={(e) => setNewSkill({ ...newSkill, proficiencyLevel: parseInt(e.target.value) })}
              className="input-field"
            />
          </div>

          <div>
            <label className="block text-sm font-semibold mb-2">Category</label>
            <select
              value={newSkill.category}
              onChange={(e) => setNewSkill({ ...newSkill, category: e.target.value })}
              className="input-field"
            >
              <option>Programming Language</option>
              <option>Framework</option>
              <option>Tool</option>
              <option>Soft Skill</option>
              <option>Database</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-semibold mb-2">Description</label>
            <input
              type="text"
              value={newSkill.description}
              onChange={(e) => setNewSkill({ ...newSkill, description: e.target.value })}
              className="input-field"
              placeholder="Optional"
            />
          </div>
        </div>

        <button
          type="submit"
          disabled={loading}
          className="btn-primary disabled:opacity-50"
        >
          {loading ? 'Adding...' : 'Add Skill'}
        </button>
      </form>

      <div className="space-y-2">
        <h3 className="text-xl font-semibold mb-4">Your Skills</h3>
        {profile?.skills && profile.skills.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {profile.skills.map((skill) => (
              <div key={skill.id} className="card">
                <div className="flex justify-between items-start mb-2">
                  <div>
                    <h4 className="font-semibold">{skill.skillName}</h4>
                    <p className="text-sm text-gray-600">{skill.category}</p>
                  </div>
                  <button
                    onClick={() => handleDeleteSkill(skill.id)}
                    className="text-red-600 hover:text-red-800"
                  >
                    ✕
                  </button>
                </div>
                <div className="flex items-center mb-2">
                  <div className="flex-1 bg-gray-200 rounded-full h-2">
                    <div
                      className="bg-green-600 h-2 rounded-full"
                      style={{ width: `${(skill.proficiencyLevel / 5) * 100}%` }}
                    ></div>
                  </div>
                  <span className="ml-2 text-sm font-semibold">{skill.proficiencyLevel}/5</span>
                </div>
                {skill.description && <p className="text-sm text-gray-600">{skill.description}</p>}
              </div>
            ))}
          </div>
        ) : (
          <p className="text-gray-600">No skills added yet. Add your first skill above!</p>
        )}
      </div>
    </div>
  );
}

function RecommendationsTab({ profile, loadProfile }) {
  const [recommendations, setRecommendations] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadRecommendations();
  }, []);

  const loadRecommendations = async () => {
    try {
      setLoading(true);
      const response = await studentAPI.getRecommendations(profile.id);
      setRecommendations(response.data);
    } catch (error) {
      console.error('Error loading recommendations:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateRecommendations = async () => {
    try {
      setLoading(true);
      const response = await studentAPI.generateRecommendations(profile.id);
      setRecommendations(response.data);
      alert('Recommendations generated successfully!');
    } catch (error) {
      alert('Error generating recommendations');
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateStatus = async (recId, newStatus) => {
    try {
      await studentAPI.updateRecommendationStatus(profile.id, recId, newStatus);
      loadRecommendations();
    } catch (error) {
      alert('Error updating status');
    }
  };

  return (
    <div>
      <div className="mb-6">
        <button
          onClick={handleGenerateRecommendations}
          disabled={loading}
          className="btn-success disabled:opacity-50"
        >
          {loading ? 'Generating...' : '🎯 Generate New Recommendations'}
        </button>
      </div>

      {recommendations.length > 0 ? (
        <div className="space-y-4">
          {recommendations.map((rec) => (
            <div key={rec.id} className="card">
              <div className="flex justify-between items-start mb-2">
                <div>
                  <h3 className="text-lg font-semibold">{rec.title}</h3>
                  <span className="text-sm bg-blue-100 text-blue-700 px-2 py-1 rounded">
                    {rec.recommendationType}
                  </span>
                  {rec.difficultyLevel && (
                    <span className="ml-2 text-sm bg-gray-100 text-gray-700 px-2 py-1 rounded">
                      {rec.difficultyLevel}
                    </span>
                  )}
                </div>
                <select
                  value={rec.status}
                  onChange={(e) => handleUpdateStatus(rec.id, e.target.value)}
                  className="px-3 py-1 border border-gray-300 rounded text-sm"
                >
                  <option>PENDING</option>
                  <option>ACCEPTED</option>
                  <option>REJECTED</option>
                  <option>COMPLETED</option>
                </select>
              </div>

              <p className="text-gray-600 mb-3">{rec.description}</p>

              {rec.reasoning && (
                <p className="text-sm text-gray-500 italic mb-3">💡 {rec.reasoning}</p>
              )}

              <div className="grid grid-cols-3 gap-4 text-sm mb-3">
                {rec.estimatedHours && (
                  <div>
                    <p className="text-gray-600">Duration</p>
                    <p className="font-semibold">{rec.estimatedHours} hours</p>
                  </div>
                )}
                <div>
                  <p className="text-gray-600">Confidence</p>
                  <p className="font-semibold">{rec.confidenceScore.toFixed(0)}%</p>
                </div>
                <div>
                  <p className="text-gray-600">Priority</p>
                  <p className="font-semibold">{rec.priorityScore.toFixed(0)}%</p>
                </div>
              </div>

              {rec.resourceUrl && (
                <a
                  href={rec.resourceUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-blue-600 hover:underline text-sm"
                >
                  📌 View Resource →
                </a>
              )}
            </div>
          ))}
        </div>
      ) : (
        <p className="text-gray-600">No recommendations yet. Click the button above to generate your personalized recommendations!</p>
      )}
    </div>
  );
}
