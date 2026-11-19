// data/{grid,listbox,tree}/skeleton-on-load.zul and skeleton-on-event.zul - skeleton while a slow
// query loads 10,000 employees.
// Checks that the placeholder is actually drawn before the data arrives and stays for the query time.
const { launch, withPage, check, report, summary } = require('./cdp');
const BASE = (process.env.ZK_BASE || 'http://localhost:8090/component') + '/data';

const COMPONENTS = [
	{ name: 'grid', root: '.z-grid', row: '.z-row' },
	{ name: 'listbox', root: '.z-listbox', row: '.z-listitem' },
	{ name: 'tree', root: '.z-tree', row: '.z-treerow' },
];
const now = `Date.now()`;

(async () => {
	const chrome = await launch();

	for (const c of COMPONENTS) {
		const ACTIVE = `!!document.querySelector('${c.root}.z-skeleton-active')`;
		const ROWS = `document.querySelectorAll('${c.root} ${c.row}').length`;
		const BUSY = `document.querySelector('${c.root}').getAttribute('aria-busy') === 'true'`;

		await withPage(`${BASE}/${c.name}/skeleton-on-load.zul`, async page => {
			check(`${c.name} on load: the page arrives with the placeholder on`, await page.eval(ACTIVE), 'not active');
			check(`${c.name} on load: aria-busy="true" while loading`, await page.eval(BUSY), 'aria-busy missing');
			check(`${c.name} on load: no rows yet while the placeholder is on`, (await page.eval(ROWS)) === 0,
				`rows=${await page.eval(ROWS)}`);
			await page.waitFor(`!(${ACTIVE})`, 15000);
			// Measured from when the browser had the page (DOMContentLoaded), since the echoed query
			// starts right after that, before this script gets control.
			const shown = await page.eval(`Math.round(performance.now()
				- performance.getEntriesByType('navigation')[0].domContentLoadedEventEnd)`);
			check(`${c.name} on load: the placeholder stays for the query time (>= 1s)`, shown >= 1000,
				`shown ${shown}ms`);
			const rows = await page.eval(ROWS);
			check(`${c.name} on load: rows are rendered once the placeholder clears`, rows > 0, `rows=${rows}`);
		});

		await withPage(`${BASE}/${c.name}/skeleton-on-event.zul`, async page => {
			check(`${c.name} on event: no placeholder before the click`, !(await page.eval(ACTIVE)), 'already active');
			await page.click(`document.querySelector('.z-button')`);
			await page.waitFor(ACTIVE, 5000);
			const t0 = await page.eval(now);
			check(`${c.name} on event: the click draws the placeholder before the data`,
				(await page.eval(ROWS)) === 0, `rows=${await page.eval(ROWS)}`);
			check(`${c.name} on event: Load is disabled while loading`,
				await page.eval(`document.querySelector('.z-button').disabled`), 'not disabled');
			await page.waitFor(`!(${ACTIVE})`, 15000);
			const shown = (await page.eval(now)) - t0;
			check(`${c.name} on event: the placeholder stays for the query time (>= 1s)`, shown >= 1000,
				`shown ${shown}ms`);
			const rows = await page.eval(ROWS);
			check(`${c.name} on event: rows are rendered once the placeholder clears`, rows > 0, `rows=${rows}`);
			check(`${c.name} on event: Load is enabled again`,
				!(await page.eval(`document.querySelector('.z-button').disabled`)), 'still disabled');
		});
	}

	report('skeleton loading (grid, listbox, tree; on load, on event)');

	chrome.kill();
	process.exit(summary());
})().catch(e => { console.error('RUN FAILED:', e.message); process.exit(1); });
