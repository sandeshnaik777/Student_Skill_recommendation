import { create } from 'zustand';

export const useAuthStore = create((set) => ({
  token: localStorage.getItem('token') || null,
  user: localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : null,
  isAuthenticated: !!localStorage.getItem('token'),

  login: (token, user) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));
    set({
      token,
      user,
      isAuthenticated: true,
    });
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    set({
      token: null,
      user: null,
      isAuthenticated: false,
    });
  },

  setUser: (user) => {
    localStorage.setItem('user', JSON.stringify(user));
    set({ user });
  },
}));

export const useStudentStore = create((set) => ({
  profile: null,
  skills: [],
  recommendations: [],

  setProfile: (profile) => set({ profile }),
  setSkills: (skills) => set({ skills }),
  setRecommendations: (recommendations) => set({ recommendations }),

  addSkill: (skill) => set((state) => ({
    skills: [...state.skills, skill],
  })),

  removeSkill: (skillId) => set((state) => ({
    skills: state.skills.filter(s => s.id !== skillId),
  })),

  addRecommendation: (recommendation) => set((state) => ({
    recommendations: [...state.recommendations, recommendation],
  })),

  updateRecommendationStatus: (recId, status) => set((state) => ({
    recommendations: state.recommendations.map(r =>
      r.id === recId ? { ...r, status } : r
    ),
  })),
}));
