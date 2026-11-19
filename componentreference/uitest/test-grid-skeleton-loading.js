// data/grid/skeleton-on-load.zul and skeleton-on-event.zul - skeleton while a slow query loads 10,000 rows.
// Checks that the placeholder is actually drawn before the data arrives and stays for the query time.
const { launch, withPage, check, report, summary } = require('./cdp');
const BASE = (process.env.ZK_BASE || 'http://localhost:8090/component') + '/data/grid';

const ACTIVE = `!!document.querySelector('.z-grid.z-skeleton-active')`;
const ROWS = `document.querySelectorAll('.z-grid .z-row').length`;
const now = `Date.now()`;

(async () => {
	const chrome = await launch();

	await withPage(`${BASE}/skeleton-on-load.zul`, async page => {
		check('on load: the page arrives with the placeholder on', await page.eval(ACTIVE), 'not active');
		check('on load: no rows yet while the placeholder is on', (await page.eval(ROWS)) === 0,
			`rows=${await page.eval(ROWS)}`);
		await page.waitFor(`!(${ACTIVE})`, 15000);
		// Measured from when the browser had the page (DOMContentLoaded), since the echoed query
		// starts right after that, before this script gets control.
		const shown = await page.eval(`Math.round(performance.now()
			- performance.getEntriesByType('navigation')[0].domContentLoadedEventEnd)`);
		check('on load: the placeholder stays for the query time (>= 1s)', shown >= 1000, `shown ${shown}ms`);
		const rows = await page.eval(ROWS);
		check('on load: rows are rendered once the placeholder clears', rows > 0, `rows=${rows}`);
	});

	await withPage(`${BASE}/skeleton-on-event.zul`, async page => {
		check('on event: no placeholder before the click', !(await page.eval(ACTIVE)), 'already active');
		await page.click(`document.querySelector('.z-button')`);
		await page.waitFor(ACTIVE, 5000);
		const t0 = await page.eval(now);
		check('on event: the click draws the placeholder before the data', (await page.eval(ROWS)) === 0,
			`rows=${await page.eval(ROWS)}`);
		check('on event: Load is disabled while loading',
			await page.eval(`document.querySelector('.z-button').disabled`), 'not disabled');
		await page.waitFor(`!(${ACTIVE})`, 15000);
		const shown = (await page.eval(now)) - t0;
		check('on event: the placeholder stays for the query time (>= 1s)', shown >= 1000, `shown ${shown}ms`);
		const rows = await page.eval(ROWS);
		check('on event: rows are rendered once the placeholder clears', rows > 0, `rows=${rows}`);
		check('on event: Load is enabled again',
			!(await page.eval(`document.querySelector('.z-button').disabled`)), 'still disabled');
	});

	report('grid skeleton loading (on load, on event)');

	chrome.kill();
	process.exit(summary());
})().catch(e => { console.error('RUN FAILED:', e.message); process.exit(1); });
