// data/listbox/responsive.zul - responsive stacking on a listbox.
// Resizes each dashed container and checks the rendered mode, not the markup.
const { launch, withPage, check, report, summary, sleep } = require('./cdp');
const BASE = (process.env.ZK_BASE || 'http://localhost:8090/component') + '/data/listbox';

// Width of the nth .resizable box in px; the listbox inside it reflows to that width.
const setWidth = (i, px) => `document.querySelectorAll('.resizable')[${i}].style.width = '${px}px'`;
// The stacked listbox carries z-listbox--stacking; a table-mode one does not.
const stackedAt = i => `document.querySelectorAll('.resizable')[${i}]`
	+ `.querySelector('.z-listbox').classList.contains('z-listbox--stacking')`;

(async () => {
	const chrome = await launch();

	await withPage(`${BASE}/responsive.zul`, async page => {
		const count = await page.eval(`document.querySelectorAll('.resizable .z-listbox').length`);
		check('page renders the five responsive listboxes', count === 5, `found ${count}`);

		// 1. responsive="stacking", default cascade sm-1 md-none
		await page.eval(setWidth(0, 400));
		await page.waitFor(stackedAt(0));
		check('stacking: below 768px the listbox switches to cards (z-listbox--stacking)',
			await page.eval(stackedAt(0)), 'class not present at 400px');
		await page.eval(setWidth(0, 900));
		await page.waitFor(`!(${stackedAt(0)})`);
		check('stacking: at 900px the listbox returns to the table layout',
			!(await page.eval(stackedAt(0))), 'still stacked at 900px');

		// 2. responsiveColumns="sm-1 md-2 lg-none": stacking at 800px, table at 1100px
		await page.eval(setWidth(1, 800));
		await page.waitFor(stackedAt(1));
		check('responsiveColumns: 800px (md band) still stacks',
			await page.eval(stackedAt(1)), 'not stacked at 800px');
		await page.eval(setWidth(1, 1100));
		await page.waitFor(`!(${stackedAt(1)})`);
		check('responsiveColumns: 1100px (lg-none) is a table',
			!(await page.eval(stackedAt(1))), 'still stacked at 1100px');

		// 3. responsiveVisible="false" on the Internal ID header hides its cell in the cards
		await page.eval(setWidth(2, 400));
		await page.waitFor(stackedAt(2));
		const hidden = await page.eval(`document.querySelectorAll('.resizable')[2]`
			+ `.querySelectorAll('.z-cell-hide-stacking').length`);
		check('responsiveVisible=false: the Internal ID cell is hidden in stacking mode',
			hidden > 0, `hidden cells=${hidden}`);

		// 4. responsive="none" never stacks, even when narrow
		await page.eval(setWidth(3, 400));
		await sleep(400);
		check('responsive="none": stays a table at 400px',
			!(await page.eval(stackedAt(3))), 'stacked despite responsive="none"');

		// 5. onResponsiveModeChange fires on a switch, not on the first render
		const before = await page.eval(`textOf('listModeLabel')`);
		check('onResponsiveModeChange: no event before the first switch',
			before === 'mode = (no change yet)', `got "${before}"`);
		await page.eval(setWidth(4, 400));
		await page.waitFor(`textOf('listModeLabel').indexOf('stacking') >= 0`);
		check('onResponsiveModeChange: switching to stacking reports mode = stacking',
			(await page.eval(`textOf('listModeLabel')`)) === 'mode = stacking',
			await page.eval(`textOf('listModeLabel')`));
	});

	report('listbox responsive.zul');

	chrome.kill();
	process.exit(summary());
})().catch(e => { console.error('RUN FAILED:', e.message); process.exit(1); });
