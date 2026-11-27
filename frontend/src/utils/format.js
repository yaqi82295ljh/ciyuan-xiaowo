
export function fmtDate(s) {
	return s ? String(s).slice(0, 10) : '—';
}

export function fmtTime(s) {
	return s ? String(s).replace('T', ' ').slice(0, 16) : '—';
}

export function fmtNum(n) {
	if (n >= 10000) return (n / 10000).toFixed(1).replace(/\.0$/, '') + '万';
	if (n >= 1000) return (n / 1000).toFixed(1).replace(/\.0$/, '') + 'k';
	return String(n);
}

export function humanSize(bytes) {
	if (bytes >= 1024 * 1024) return (bytes / 1024 / 1024).toFixed(1) + ' MB';
	if (bytes < 1024) return bytes + ' B';
	return Math.round(bytes / 1024) + ' KB';
}

export function splitTags(raw) {
	const out = [];
	String(raw || '').split(/[,，、\s]+/).forEach((t) => {
		t = t.trim();
		if (t && !out.includes(t)) out.push(t);
	});
	return out;
}

export const CAT = {
	1: { key: 'wall', name: '风景壁纸' },
	2: { key: 'char', name: '人物立绘' }
};

export function catName(categoryId) {
	return (CAT[categoryId] || {}).name || '其他';
}

export function toWork(it) {
	return {
		id: it.id,
		title: it.title || '无标题',
		categoryId: it.categoryId,
		tags: Array.isArray(it.tags) ? it.tags : [],
		ai: !!it.isAi,
		likes: it.likeCount || 0,
		favorites: it.favCount || 0,
		views: it.views || 0,
		createdAt: fmtDate(it.createdAt),
		img: it.thumbUrl || it.url,
		width: it.width || 0,
		height: it.height || 0
	};
}
