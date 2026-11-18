// nonce-smoke.js - HTTP smoke test for the ${cspNonce} example (nonce/index.zul).
// Start the app first:  cd csp-filter && mvn jetty:run -Djetty.port=8098
// Run:                  node smoke/nonce-smoke.js        (ZK_BASE overrides the base URL)
// Exit code is the number of failed checks.
const BASE = (process.env.ZK_BASE || 'http://localhost:8098/csp-filter');

let failed = 0;
const check = (name, ok, detail = '') => {
	console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${ok || !detail ? '' : ' -- ' + detail}`);
	if (!ok) failed++;
};

// The nonce the response's Content-Security-Policy header carries, e.g. 'nonce-abc'.
const headerNonce = header => {
	const m = /'nonce-([0-9a-f]+)'/.exec(header || '');
	return m ? m[1] : null;
};

async function get(path) {
	const res = await fetch(BASE + path, { redirect: 'manual' });
	return { status: res.status, csp: res.headers.get('content-security-policy'), body: await res.text() };
}

(async () => {
	// 1. The example page: header carries strict-dynamic and a nonce.
	const page = await get('/nonce/index.zul');
	check('nonce/index.zul responds 200', page.status === 200, `status ${page.status}`);
	const nonce = headerNonce(page.csp);
	check('CSP header has strict-dynamic and a per-response nonce',
		!!nonce && /'strict-dynamic'/.test(page.csp), page.csp || 'no CSP header');

	// 2. The author script: exactly one nonce attribute, equal to the header nonce.
	const authorTag = (page.body.match(/<script\b[^>]*>(?=[\s\S]*?applicationReady)/i) || [''])[0];
	const authorNonces = (authorTag.match(/\snonce="([^"]*)"/g) || []).map(s => s.slice(8, -1));
	check('author script has exactly one nonce attribute',
		authorNonces.length === 1, `found ${authorNonces.length}: ${authorTag.slice(0, 120)}`);
	check('author script nonce equals the header nonce (${cspNonce} resolved)',
		authorNonces.length === 1 && authorNonces[0] === nonce,
		`script=${authorNonces[0]} header=${nonce}`);
	check('no empty nonce attribute anywhere in the page', !/\snonce=""/.test(page.body));

	// 3. Every script tag on the page carries exactly the header nonce, once.
	const tags = page.body.match(/<script\b[^>]*>/gi) || [];
	const bad = tags.filter(t => (t.match(/\snonce="/g) || []).length !== 1 || !t.includes(`nonce="${nonce}"`));
	check(`all ${tags.length} script tags carry the header nonce exactly once`,
		tags.length > 0 && bad.length === 0, `${bad.length} bad, first: ${(bad[0] || '').slice(0, 120)}`);

	// 4. Regression: the original filtered demo page still gets a header and nonces.
	const demo = await get('/index.zul');
	const demoNonce = headerNonce(demo.csp);
	check('index.zul (existing demo) still gets a CSP header with a nonce', !!demoNonce, demo.csp || 'no header');
	const demoTags = demo.body.match(/<script\b[^>]*>/gi) || [];
	check('index.zul script tags carry the demo nonce',
		demoTags.length > 0 && demoTags.every(t => t.includes(`nonce="${demoNonce}"`)),
		`${demoTags.length} tags`);

	console.log(failed ? `\n${failed} check(s) failed` : '\nall checks passed');
	process.exit(failed);
})().catch(e => { console.error('RUN FAILED:', e.message); process.exit(1); });
