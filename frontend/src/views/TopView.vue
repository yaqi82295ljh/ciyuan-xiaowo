<template>
	<header class="pg-head">
		<h1 class="pg-title">热门排行</h1>
	</header>

	<WaterfallGrid :items="list" empty-text="榜单还空着，等第一张作品上榜~" ranked ordered/>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { api } from '@/utils/api';
import { toWork } from '@/utils/format';
import WaterfallGrid from '@/components/WaterfallGrid.vue';

// 后端单页上限就是 200，一次取满；榜单按热度排，分页拉取会打乱全局顺序
const PAGE_SIZE = 200;

const list = ref([]);

// 热度公式：点赞 : 收藏 : 浏览 = 3 : 5 : 2，各自除以榜内最大值归一化
function buildList(works) {
	let maxLikes = 0;
	let maxFavs = 0;
	let maxViews = 0;
	works.forEach((w) => {
		maxLikes = Math.max(maxLikes, w.likes);
		maxFavs = Math.max(maxFavs, w.favorites);
		maxViews = Math.max(maxViews, w.views);
	});

	// 全 0 的数据（新站）直接按最新排，不除 0
	if (!maxLikes && !maxFavs && !maxViews) return works;

	return works
		.map((w) => ({
			...w,
			heat: 3 * (w.likes / (maxLikes || 1)) +
				5 * (w.favorites / (maxFavs || 1)) +
				2 * (w.views / (maxViews || 1))
		}))
		.sort((a, b) => b.heat - a.heat);
}

onMounted(async () => {
	try {
		const data = await api.get('/img?page=1&size=' + PAGE_SIZE);
		list.value = buildList((data.list || []).map(toWork));
	} catch (err) {
		console.warn('[top] 榜单没拉下来：', err.message);
	}
});
</script>
