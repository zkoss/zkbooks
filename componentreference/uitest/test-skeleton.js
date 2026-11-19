// data/{grid,listbox,tree}/skeleton.zul - skeleton placeholder on the three data components.
// Checks the rendered placeholder classes and that a cell is hidden, not just the attribute.
const { launch, withPage, check, report, summary } = require('./cdp');
const BASE = (process.env.ZK_BASE || 'http://localhost:8090/component') + '/data';

// The component root carries z-skeleton-active while the placeholder is on (zkex, PE).
const active = sel => `!!document.querySelector('${sel}.z-skeleton-active.z-skeleton-rect')`;
// Descendants of an active skeleton are visibility:hidden.
const cellHidden = (sel, cell) =>
	`getComputedStyle(document.querySelector('${sel} ${cell}')).visibility === 'hidden'`;

const PAGES = [
	{ name: 'grid', root: '.z-grid', cell: '.z-row .z-label' },
	{ name: 'listbox', root: '.z-listbox', cell: '.z-listcell' },
	{ name: 'tree', root: '.z-tree', cell: '.z-treecell' },
];

(async () => {
	const chrome = await launch();

	for (const p of PAGES) {
		await withPage(`${BASE}/${p.name}/skeleton.zul`, async page => {
			check(`${p.name}: placeholder is on when the page opens`,
				await page.eval(active(p.root)), 'z-skeleton-active not present');
			check(`${p.name}: aria-busy="true" while loading`,
				(await page.eval(`document.querySelector('${p.root}').getAttribute('aria-busy')`)) === 'true',
				'aria-busy missing');
			check(`${p.name}: content is hidden under the placeholder`,
				await page.eval(cellHidden(p.root, p.cell)), 'cell still visible');

			await page.waitFor(`!(${active(p.root)})`);
			check(`${p.name}: the timer clears the placeholder and shows the content`,
				!(await page.eval(cellHidden(p.root, p.cell))), 'cell still hidden');
			check(`${p.name}: aria-busy is removed after loading`,
				!(await page.eval(`document.querySelector('${p.root}').hasAttribute('aria-busy')`)),
				'aria-busy still set');

			await page.click(`document.querySelector('.z-button')`);
			await page.waitFor(active(p.root));
			check(`${p.name}: Reload shows the placeholder again`, await page.eval(active(p.root)), '');
			await page.waitFor(`!(${active(p.root)})`);
			check(`${p.name}: the placeholder clears again after reload`, !(await page.eval(active(p.root))), '');
		});
	}

	report('skeleton.zul (grid, listbox, tree)');

	chrome.kill();
	process.exit(summary());
})().catch(e => { console.error('RUN FAILED:', e.message); process.exit(1); });
