
export class ApiError extends Error {
	constructor(message, code) {
		super(message);
		this.name = 'ApiError';
		this.code = code;
	}
}

function toError(json) {
	if (json.code === 401) return new ApiError('未登录或登录已过期', 401);
	return new ApiError(json.message || '操作失败', json.code);
}

export async function request(path, { method = 'GET', body, form } = {}) {
	const opts = { method, credentials: 'include' };
	if (form) {
		opts.body = form;
	} else if (body !== undefined) {
		opts.headers = { 'Content-Type': 'application/json' };
		opts.body = JSON.stringify(body);
	}

	let res;
	try {
		res = await fetch('/api' + path, opts);
	} catch {
		throw new ApiError('连不上服务器，稍后再试试~', 0);
	}

	if (res.status === 413) throw new ApiError('文件太大了，服务器拒收。', 413);

	const json = await res.json().catch(() => null);
	if (!json) throw new ApiError('HTTP ' + res.status, res.status);
	if (json.code !== 200) throw toError(json);
	return json.data;
}

export const api = {
	get: (path) => request(path),
	post: (path, body) => request(path, { method: 'POST', body }),
	postForm: (path, form) => request(path, { method: 'POST', form }),
	del: (path) => request(path, { method: 'DELETE' })
};
