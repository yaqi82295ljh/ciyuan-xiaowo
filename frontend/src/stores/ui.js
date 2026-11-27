import { defineStore } from 'pinia';

export const useUiStore = defineStore('ui', {
	state: () => ({
		uploadOpen: false,
		filterSheet: false,
		lastUploaded: null
	}),
	actions: {
		openUpload() {
			this.uploadOpen = true;
		},
		closeUpload() {
			this.uploadOpen = false;
		},
		openFilterSheet() {
			this.filterSheet = true;
		},
		closeFilterSheet() {
			this.filterSheet = false;
		},
		notifyUploaded(work) {
			this.lastUploaded = { ...work, _at: Date.now() };
		}
	}
});
