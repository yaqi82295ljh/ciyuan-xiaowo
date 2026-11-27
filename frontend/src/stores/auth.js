import { defineStore } from 'pinia';
import { api } from '@/utils/api';

export const useAuthStore = defineStore('auth', {
	state: () => ({
		user: null,
		loaded: false
	}),
	getters: {
		isLoggedIn: (state) => !!state.user,
		displayName: (state) => {
			if (!state.user) return '';
			return state.user.nickname || state.user.username || '';
		}
	},
	actions: {
		async fetchMe(force = false) {
			if (this.loaded && !force) return this.user;
			try {
				this.user = await api.get('/me');
			} catch {
				this.user = null;
			} finally {
				this.loaded = true;
			}
			return this.user;
		},
		async logout() {
			try {
				await api.del('/me');
			} catch {
			}
			this.user = null;
		}
	}
});
