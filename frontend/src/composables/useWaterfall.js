import { nextTick, onBeforeUnmount, onMounted } from 'vue';

const GAP_DESKTOP = 18;
const GAP_TABLET = 14;
const GAP_PHONE = 10;

function gapFor(width) {
	if (width < 520) return GAP_PHONE;
	if (width < 900) return GAP_TABLET;
	return GAP_DESKTOP;
}

export function useWaterfall(containerRef, ordered = false) {
	let pending = false;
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
		if (!containerWidth) return;
		lastWidth = containerWidth;

		const GAP = gapFor(containerWidth);
		const columnCount = containerWidth < 520 ? 2 : containerWidth < 900 ? 3 : 4;
		const colWidth = (containerWidth - GAP * (columnCount - 1)) / columnCount;
		const orderedMode = isOrdered();

		const hrr = new Array(columnCount).fill(0);

		for (let i = 0; i < items.length; i++) {
			items[i].style.width = colWidth + 'px';
			items[i].style.setProperty('--wf-i', i);

			let col;
			if (orderedMode) {
				col = i % columnCount;
			} else if (i < columnCount) {
				col = i;
			} else {
				col = hrr.indexOf(Math.min(...hrr));
			}

			items[i].style.top = hrr[col] + 'px';
			items[i].style.left = col * (colWidth + GAP) + 'px';
			hrr[col] += items[i].offsetHeight + GAP;
		}

		container.style.height = Math.max(...hrr) - GAP + 'px';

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

	async function relayout() {
		await nextTick();
		layoutSoon();
	}

	onMounted(() => {
		layoutSoon();
		window.addEventListener('resize', layoutSoon);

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
