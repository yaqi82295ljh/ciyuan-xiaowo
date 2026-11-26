import { nextTick, onBeforeUnmount, onMounted } from 'vue';

const GAP_DESKTOP = 18;
const GAP_TABLET = 14;
const GAP_PHONE = 10;

/** 按容器宽度取间距：手机屏上 18px 太散，图片之间要贴得紧一点 */
function gapFor(width) {
	if (width < 520) return GAP_PHONE;
	if (width < 900) return GAP_TABLET;
	return GAP_DESKTOP;
}

/**
 * 瀑布流布局：把容器里的 .item-show 卡片绝对定位。
 * 列数：<520px 两列，<900px 三列，否则四列。
 *
 * @param {Ref<HTMLElement|null>} containerRef 容器引用
 * @param {boolean|Function} ordered 顺序模式：true 时按 1→2→3→4 逐列铺，
 *   名次顺序严格从左到右（榜单用）；false 走最短列填充（首页用，列高更齐）。
 *   传函数可以每次排版都读最新值。
 * @returns {{ relayout: () => Promise<void> }} 数据变化后调用 relayout 重排
 */
export function useWaterfall(containerRef, ordered = false) {
	let pending = false;
	// 上一次成功排版时的容器宽度，用来过滤 ResizeObserver 里"只有高度变了"的回调
	let lastWidth = 0;
	let ro = null;

	const isOrdered = () => (typeof ordered === 'function' ? !!ordered() : !!ordered);

	function layout() {
		const container = containerRef.value;
		if (!container) return;

		const items = container.getElementsByClassName('item-show');
		if (!items.length) {
			container.style.height = '';
			return;
		}

		const containerWidth = container.clientWidth;
		// 宽度 0 说明容器还没排好版（路由切换中 / tab 还藏着 / 父级动画没结束）。
		// 这里不能硬算，交给下面的 ResizeObserver 等宽度出现后再来一次。
		if (!containerWidth) return;
		lastWidth = containerWidth;

		const GAP = gapFor(containerWidth);
		const columnCount = containerWidth < 520 ? 2 : containerWidth < 900 ? 3 : 4;
		const colWidth = (containerWidth - GAP * (columnCount - 1)) / columnCount;
		const orderedMode = isOrdered();

		// hrr[i] = 第 i 列当前的累计高度
		const hrr = new Array(columnCount).fill(0);

		for (let i = 0; i < items.length; i++) {
			items[i].style.width = colWidth + 'px';
			items[i].style.setProperty('--wf-i', i);

			let col;
			if (orderedMode) {
				// 顺序模式：1、2、3、4 依次落列，保证名次从左到右读得通
				col = i % columnCount;
			} else if (i < columnCount) {
				// 第一行按顺序各占一列
				col = i;
			} else {
				col = hrr.indexOf(Math.min(...hrr));
			}

			items[i].style.top = hrr[col] + 'px';
			items[i].style.left = col * (colWidth + GAP) + 'px';
			hrr[col] += items[i].offsetHeight + GAP;
		}

		container.style.height = Math.max(...hrr) - GAP + 'px';

		// 图片加载完成后高度会变，需要重排
		for (let k = 0; k < items.length; k++) {
			const img = items[k].querySelector('img');
			if (img && !img.__wfBound) {
				img.__wfBound = true;
				img.addEventListener('load', layoutSoon);
				img.addEventListener('error', layoutSoon);
			}
		}
	}

	function layoutSoon() {
		if (pending) return;
		pending = true;
		requestAnimationFrame(() => {
			pending = false;
			layout();
		});
	}

	/** 等 DOM 更新后重排 */
	async function relayout() {
		await nextTick();
		layoutSoon();
	}

	onMounted(() => {
		layoutSoon();
		window.addEventListener('resize', layoutSoon);

		// 容器尺寸一变就重排。window.resize 兜不住两种情况：
		//   ① 首次挂载时容器还没宽度，等它排好版不会触发 resize；
		//   ② 切 tab（v-show）时容器从 display:none 恢复，也不会触发 resize。
		// 注意只认宽度变化：高度是 layout() 自己写进去的，跟着它重排会无限循环。
		if (typeof ResizeObserver !== 'undefined' && containerRef.value) {
			ro = new ResizeObserver((entries) => {
				const w = entries[0] ? entries[0].contentRect.width : 0;
				if (w < 1 || Math.abs(w - lastWidth) < 1) return;
				layoutSoon();
			});
			ro.observe(containerRef.value);
		}
	});

	onBeforeUnmount(() => {
		window.removeEventListener('resize', layoutSoon);
		if (ro) {
			ro.disconnect();
			ro = null;
		}
	});

	return { relayout };
}
