package com.javahire.ui;

/**
 * Pure Java Swiss-Editorial design system inspired by Ashby, Linear & Wellfound.
 * 60% Warm Paper (#FAF9F6) · 30% Crisp Surfaces & Hairlines (#FFFFFF / #E4E2DC) · 10% Obsidian Ink (#111111) + Deep Teal (#0F766E)
 * Zero external CSS files, zero JavaScript — mobile menu uses &lt;details&gt;, role toggle uses CSS :has().
 */
public final class JavaHireTheme {

    private JavaHireTheme() {}

    public static final String CSS = """
            :root {
              --bg: #FAF9F6;
              --bg-subtle: #F2F0EB;
              --surface: #FFFFFF;
              --surface-hover: #F7F6F2;
              --border: #E4E2DC;
              --border-strong: #CECBC2;

              --ink: #111111;
              --ink-hover: #262626;
              --ink-2: #3F3F46;
              --ink-3: #64625B;
              --ink-4: #8A867C;

              --teal: #0F766E;
              --teal-bright: #14B8A6;
              --teal-soft: #ECFDF5;
              --teal-border: #99F6E4;

              --amber: #9A3412;
              --amber-soft: #FFF7ED;
              --amber-border: #FED7AA;

              --danger: #991B1B;
              --danger-soft: #FEF2F2;
              --danger-border: #FECACA;

              --indigo: #3730A3;
              --indigo-soft: #EEF2FF;
              --indigo-border: #C7D2FE;

              --font-sans: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
              --font-serif: 'Instrument Serif', Georgia, Cambria, serif;
              --font-mono: 'JetBrains Mono', ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;

              --radius-xs: 5px;
              --radius-sm: 7px;
              --radius-md: 10px;
              --radius-lg: 14px;
              --radius-full: 999px;

              --container: 1180px;
              --header-h: 62px;
              --ease: 160ms cubic-bezier(0.2, 0, 0, 1);
            }

            *, *::before, *::after { box-sizing: border-box; }
            html { scroll-behavior: smooth; -webkit-font-smoothing: antialiased; text-rendering: optimizeLegibility; }
            body {
              margin: 0; font-family: var(--font-sans); font-size: 14.5px; line-height: 1.55;
              color: var(--ink); background: var(--bg); min-height: 100vh; display: flex; flex-direction: column;
            }
            main { flex: 1; }
            h1, h2, h3, h4 { margin: 0 0 10px; line-height: 1.15; letter-spacing: -0.025em; font-weight: 700; color: var(--ink); }
            h1 { font-size: clamp(2.1rem, 4.1vw, 3.35rem); letter-spacing: -0.035em; }
            h2 { font-size: clamp(1.35rem, 2.2vw, 1.75rem); letter-spacing: -0.025em; }
            h3 { font-size: 1.02rem; letter-spacing: -0.015em; }
            p { margin: 0 0 12px; color: var(--ink-2); }
            a { color: var(--ink); text-decoration: none; transition: color var(--ease), background var(--ease), border-color var(--ease); }
            a:hover { color: var(--teal); }
            :focus-visible { outline: 2px solid var(--teal); outline-offset: 2px; }
            @media (prefers-reduced-motion: reduce) {
              *, *::before, *::after { transition-duration: 0.01ms !important; animation-duration: 0.01ms !important; }
            }

            .serif-accent { font-family: var(--font-serif); font-style: italic; font-weight: 400; letter-spacing: -0.01em; font-size: 1.1em; color: var(--teal); }
            .tabular { font-variant-numeric: tabular-nums; }
            .container { width: 100%; max-width: var(--container); margin: 0 auto; padding: 0 24px; }
            .section { padding: 56px 0; }
            .section-tight { padding: 32px 0; }
            .section-rule { border-top: 1px solid var(--border); }
            .muted { color: var(--ink-3); }
            .faint { color: var(--ink-4); }
            .small { font-size: 0.84rem; }
            .xs { font-size: 0.76rem; }
            .mono { font-family: var(--font-mono); }
            .icon { width: 17px; height: 17px; display: inline-block; flex-shrink: 0; stroke: currentColor; fill: none; stroke-width: 1.75; stroke-linecap: round; stroke-linejoin: round; }
            .icon-sm { width: 14px; height: 14px; }

            /* ---- Top Hairline Navigation ---- */
            .site-header {
              position: sticky; top: 0; z-index: 50;
              background: rgba(250, 249, 246, 0.92); backdrop-filter: blur(10px);
              border-bottom: 1px solid var(--border); min-height: var(--header-h);
            }
            .nav-inner { display: flex; align-items: center; justify-content: space-between; gap: 16px; min-height: var(--header-h); }
            .brand-cluster { display: flex; align-items: center; gap: 14px; }
            .brand { display: inline-flex; align-items: center; gap: 9px; color: var(--ink); font-weight: 700; font-size: 0.98rem; letter-spacing: -0.025em; min-height: 40px; }
            .brand:hover { color: var(--ink); }
            .brand-mark {
              position: relative; width: 30px; height: 30px; border-radius: 7px;
              background: var(--ink); color: var(--bg);
              display: inline-flex; align-items: center; justify-content: center;
              font-family: var(--font-mono); font-size: 0.74rem; font-weight: 700; letter-spacing: -0.04em;
            }
            .brand-dot { position: absolute; top: -2px; right: -2px; width: 8px; height: 8px; border-radius: 50%; background: var(--teal-bright); border: 2px solid var(--bg); }
            .nav-live-pill {
              display: inline-flex; align-items: center; gap: 6px; padding: 3px 9px;
              border: 1px solid var(--border); border-radius: var(--radius-full);
              background: var(--surface); font-family: var(--font-mono); font-size: 0.71rem; font-weight: 500; color: var(--ink-3);
            }
            .live-dot { width: 6px; height: 6px; border-radius: 50%; background: var(--teal-bright); display: inline-block; box-shadow: 0 0 0 2px rgba(20,184,166,0.22); }
            .nav-links { display: flex; align-items: center; gap: 2px; }
            .nav-link { display: inline-flex; align-items: center; padding: 6px 12px; min-height: 36px; border-radius: var(--radius-xs); color: var(--ink-2); font-weight: 500; font-size: 0.88rem; }
            .nav-link:hover { background: var(--bg-subtle); color: var(--ink); }
            .nav-actions { display: flex; align-items: center; gap: 8px; }
            .mobile-nav { display: none; }
            .mobile-nav summary { list-style: none; display: inline-flex; align-items: center; justify-content: center; width: 40px; height: 40px; border: 1px solid var(--border); border-radius: var(--radius-xs); cursor: pointer; background: var(--surface); color: var(--ink); }
            .mobile-nav summary::-webkit-details-marker { display: none; }
            .mobile-nav-panel { position: absolute; left: 0; right: 0; top: var(--header-h); background: var(--surface); border-bottom: 1px solid var(--border); padding: 12px 24px 16px; display: flex; flex-direction: column; gap: 6px; box-shadow: 0 8px 24px rgba(0,0,0,0.06); }

            /* ---- Buttons ---- */
            .btn {
              display: inline-flex; align-items: center; justify-content: center; gap: 7px;
              min-height: 40px; padding: 8px 16px; border-radius: var(--radius-sm);
              border: 1px solid transparent; font-family: var(--font-sans); font-size: 0.88rem; font-weight: 600;
              cursor: pointer; white-space: nowrap; transition: background var(--ease), border-color var(--ease), color var(--ease), transform var(--ease);
            }
            .btn:active { transform: translateY(1px); }
            .btn-sm { min-height: 34px; padding: 5px 12px; font-size: 0.82rem; }
            .btn-lg { min-height: 46px; padding: 11px 22px; font-size: 0.94rem; }
            .btn-block { width: 100%; }
            .btn-primary, .btn-ink { background: var(--ink); color: #FAF9F6; }
            .btn-primary:hover, .btn-ink:hover { background: var(--ink-hover); color: #fff; }
            .btn-cta, .btn-teal { background: var(--teal); color: #fff; }
            .btn-cta:hover, .btn-teal:hover { background: #115E59; color: #fff; }
            .btn-outline { background: var(--surface); color: var(--ink); border-color: var(--border-strong); }
            .btn-outline:hover { background: var(--bg-subtle); color: var(--ink); border-color: var(--ink-3); }
            .btn-ghost { background: transparent; color: var(--ink-2); }
            .btn-ghost:hover { background: var(--bg-subtle); color: var(--ink); }
            .btn-danger { background: var(--danger-soft); color: var(--danger); border-color: var(--danger-border); }
            .btn-danger:hover { background: var(--danger); color: #fff; border-color: var(--danger); }
            .btn-warn { background: var(--amber-soft); color: var(--amber); border-color: var(--amber-border); }
            .btn-inverse { background: #FAF9F6; color: var(--ink); }
            .btn-inverse:hover { background: #E4E2DC; color: var(--ink); }
            .btn-inverse-outline { background: transparent; color: #FAF9F6; border-color: rgba(250,249,246,0.28); }
            .btn-inverse-outline:hover { border-color: #FAF9F6; color: #fff; background: rgba(250,249,246,0.08); }

            /* ---- Alerts ---- */
            .flash-stack { margin: 14px auto 0; max-width: var(--container); padding: 0 24px; }
            .alert { display: flex; align-items: center; gap: 10px; padding: 11px 14px; border-radius: var(--radius-sm); border: 1px solid var(--border); margin-bottom: 10px; font-size: 0.88rem; font-weight: 500; }
            .alert-success { background: var(--teal-soft); border-color: var(--teal-border); color: #115E59; }
            .alert-error { background: var(--danger-soft); border-color: var(--danger-border); color: var(--danger); }
            .alert-info { background: var(--indigo-soft); border-color: var(--indigo-border); color: var(--indigo); }

            /* ---- Asymmetric Editorial Hero ---- */
            .hero { padding: 52px 0 44px; border-bottom: 1px solid var(--border); }
            .hero-grid { display: grid; grid-template-columns: 1.18fr 0.82fr; gap: 48px; align-items: center; }
            .hero-kicker {
              display: inline-flex; align-items: center; gap: 8px; margin-bottom: 18px;
              font-family: var(--font-mono); font-size: 0.74rem; font-weight: 500;
              text-transform: uppercase; letter-spacing: 0.08em; color: var(--ink-3);
            }
            .hero-sub { font-size: 1.03rem; line-height: 1.6; color: var(--ink-3); max-width: 510px; margin: 14px 0 26px; }
            .hero-search {
              display: grid; grid-template-columns: 1.35fr 0.9fr auto; gap: 0;
              background: var(--surface); border: 1px solid var(--border-strong); border-radius: var(--radius-md);
              padding: 5px; box-shadow: 0 1px 2px rgba(17,17,17,0.04);
            }
            .search-field { display: flex; align-items: center; gap: 9px; padding: 0 12px; min-height: 44px; }
            .search-field + .search-field { border-left: 1px solid var(--border); }
            .search-field .icon { color: var(--ink-4); }
            .search-field input { width: 100%; border: none; outline: none; font-family: var(--font-sans); font-size: 0.9rem; color: var(--ink); background: transparent; min-height: 42px; }
            .search-field input::placeholder { color: var(--ink-4); }
            .hero-links { display: flex; flex-wrap: wrap; align-items: center; gap: 8px 14px; margin-top: 14px; font-size: 0.82rem; color: var(--ink-4); }
            .hero-links a { color: var(--ink-2); font-weight: 500; border-bottom: 1px solid var(--border-strong); padding-bottom: 1px; }
            .hero-links a:hover { color: var(--teal); border-bottom-color: var(--teal); }
            .metric-ledger { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-top: 34px; padding-top: 22px; border-top: 1px solid var(--border); }
            .metric-num { font-family: var(--font-mono); font-size: 1.35rem; font-weight: 600; color: var(--ink); font-variant-numeric: tabular-nums; }
            .metric-label { font-size: 0.76rem; color: var(--ink-3); margin-top: 2px; }

            /* Live Feed Sheet inside Hero */
            .hero-sheet {
              background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-lg);
              overflow: hidden; box-shadow: 0 12px 32px rgba(17,17,17,0.045), 0 1px 2px rgba(17,17,17,0.03);
            }
            .sheet-head {
              display: flex; align-items: center; justify-content: space-between;
              padding: 13px 18px; border-bottom: 1px solid var(--border); background: var(--bg-subtle);
              font-family: var(--font-mono); font-size: 0.72rem; color: var(--ink-3); text-transform: uppercase; letter-spacing: 0.06em;
            }
            .sheet-row {
              display: grid; grid-template-columns: 34px 1fr auto; gap: 12px; align-items: center;
              padding: 14px 18px; border-bottom: 1px solid var(--border); transition: background var(--ease);
            }
            .sheet-row:hover { background: var(--surface-hover); }
            .sheet-row:last-child { border-bottom: none; }
            .sheet-foot {
              display: flex; align-items: center; justify-content: space-between;
              padding: 11px 18px; background: var(--bg-subtle); border-top: 1px solid var(--border);
              font-size: 0.82rem; font-weight: 600;
            }

            /* ---- Deterministic Company Monograms ---- */
            .monogram {
              width: 38px; height: 38px; border-radius: 8px; flex-shrink: 0;
              display: inline-flex; align-items: center; justify-content: center;
              font-family: var(--font-mono); font-weight: 700; font-size: 0.76rem; letter-spacing: -0.02em; color: #FAF9F6;
            }
            .monogram-sm { width: 34px; height: 34px; font-size: 0.7rem; border-radius: 7px; }
            .monogram-lg { width: 52px; height: 52px; font-size: 0.96rem; border-radius: 10px; }
            .mg-0 { background: #18181B; }
            .mg-1 { background: #134E4A; }
            .mg-2 { background: #312E81; }
            .mg-3 { background: #7C2D12; }
            .mg-4 { background: #14532D; }
            .mg-5 { background: #4C1D95; }
            .mg-6 { background: #3F3F46; }
            .mg-7 { background: #7F1D1D; }

            /* ---- Category Index Pills ---- */
            .cat-index { display: flex; flex-wrap: wrap; gap: 8px; }
            .cat-pill {
              display: inline-flex; align-items: center; gap: 8px;
              padding: 8px 14px; border-radius: var(--radius-full);
              background: var(--surface); border: 1px solid var(--border);
              color: var(--ink); font-size: 0.85rem; font-weight: 500;
              transition: border-color var(--ease), background var(--ease), color var(--ease);
            }
            .cat-pill:hover { border-color: var(--ink); background: var(--ink); color: #FAF9F6; }
            .cat-pill:hover .cat-count { color: #D4D4D8; }
            .cat-count { font-family: var(--font-mono); font-size: 0.74rem; color: var(--ink-4); font-variant-numeric: tabular-nums; }

            /* ---- Cards, Rows & Grids ---- */
            .card { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 20px; }
            .section-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; margin-bottom: 22px; flex-wrap: wrap; }
            .section-head p { margin: 4px 0 0; font-size: 0.92rem; color: var(--ink-3); }
            .grid-2 { display: grid; grid-template-columns: repeat(2, 1fr); gap: 14px; }
            .grid-3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
            .grid-4 { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; }

            /* Crisp Ashby/Linear Job Ledger Row */
            .job-ledger { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); overflow: hidden; }
            .job-row {
              display: grid; grid-template-columns: 40px minmax(0, 1.8fr) minmax(0, 1fr) auto; gap: 16px; align-items: center;
              padding: 16px 20px; border-bottom: 1px solid var(--border); transition: background var(--ease);
            }
            .job-row:last-child { border-bottom: none; }
            .job-row:hover { background: var(--surface-hover); }
            .job-row-title { font-weight: 600; font-size: 0.96rem; color: var(--ink); letter-spacing: -0.015em; display: inline-block; }
            .job-row-title:hover { color: var(--teal); }
            .job-row-sub { display: flex; flex-wrap: wrap; align-items: center; gap: 6px 10px; font-size: 0.82rem; color: var(--ink-3); margin-top: 2px; }
            .job-row-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 6px; }
            .job-row-meta { display: flex; flex-direction: column; gap: 3px; font-size: 0.82rem; color: var(--ink-2); }
            .job-row-meta span { display: inline-flex; align-items: center; gap: 5px; }
            .job-row-right { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; white-space: nowrap; }

            /* Compact Card for Featured 3-col Grid */
            .job-card { display: flex; flex-direction: column; gap: 12px; height: 100%; background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 18px 20px; transition: border-color var(--ease), transform var(--ease); }
            .job-card:hover { border-color: var(--ink); }
            .job-card-head { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
            .company-row { display: flex; align-items: center; gap: 12px; min-width: 0; }
            .job-title-link { font-weight: 650; font-size: 0.98rem; color: var(--ink); letter-spacing: -0.015em; line-height: 1.3; display: block; }
            .job-title-link:hover { color: var(--teal); }
            .job-meta { display: flex; flex-wrap: wrap; gap: 6px 12px; font-size: 0.81rem; color: var(--ink-3); }
            .job-meta span { display: inline-flex; align-items: center; gap: 4px; }
            .job-card-footer { margin-top: auto; padding-top: 12px; border-top: 1px solid var(--border); display: flex; align-items: center; justify-content: space-between; gap: 10px; }
            .salary { font-family: var(--font-mono); font-weight: 600; font-size: 0.83rem; color: var(--ink); font-variant-numeric: tabular-nums; }

            /* ---- Horizontal Compact Filter Bar (/jobs) ---- */
            .filter-bar {
              background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md);
              padding: 14px; margin-bottom: 18px;
            }
            .filter-bar-top { display: grid; grid-template-columns: 1.5fr 1fr auto; gap: 8px; margin-bottom: 10px; }
            .filter-bar-selects { display: grid; grid-template-columns: repeat(6, minmax(0, 1fr)); gap: 8px; }
            .filter-select {
              width: 100%; min-height: 36px; padding: 6px 10px; border: 1px solid var(--border);
              border-radius: var(--radius-xs); background: var(--bg); color: var(--ink);
              font-family: var(--font-sans); font-size: 0.82rem; font-weight: 500; cursor: pointer;
            }
            .filter-select:hover { border-color: var(--border-strong); }
            .filter-select:focus { border-color: var(--ink); outline: none; background: var(--surface); }
            .active-filters { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-bottom: 14px; font-size: 0.8rem; color: var(--ink-3); }

            /* ---- Badges & Tags ---- */
            .tag-row { display: flex; flex-wrap: wrap; gap: 5px; }
            .tag { display: inline-flex; align-items: center; padding: 2px 8px; border-radius: var(--radius-xs); background: var(--bg-subtle); border: 1px solid var(--border); color: var(--ink-2); font-size: 0.74rem; font-weight: 500; }
            .badge { display: inline-flex; align-items: center; gap: 4px; padding: 2px 8px; border-radius: var(--radius-full); font-family: var(--font-mono); font-size: 0.69rem; font-weight: 600; letter-spacing: 0.01em; border: 1px solid transparent; white-space: nowrap; }
            .badge-open, .badge-offered, .badge-enabled, .badge-verified { background: var(--teal-soft); color: var(--teal); border-color: var(--teal-border); }
            .badge-pending_approval, .badge-reviewing, .badge-featured { background: var(--amber-soft); color: var(--amber); border-color: var(--amber-border); }
            .badge-shortlisted, .badge-interview, .badge-submitted { background: var(--indigo-soft); color: var(--indigo); border-color: var(--indigo-border); }
            .badge-external { background: var(--bg-subtle); color: var(--ink-2); border-color: var(--border-strong); }
            .badge-closed, .badge-withdrawn { background: var(--bg-subtle); color: var(--ink-3); border-color: var(--border); }
            .badge-rejected, .badge-disabled { background: var(--danger-soft); color: var(--danger); border-color: var(--danger-border); }

            /* ---- Page Headers & Detail ---- */
            .page-header { background: var(--surface); border-bottom: 1px solid var(--border); padding: 26px 0; }
            .page-header-inner { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
            .page-header h1 { font-size: clamp(1.4rem, 2.3vw, 1.85rem); margin-bottom: 4px; letter-spacing: -0.025em; }
            .page-header p { margin: 0; font-size: 0.9rem; color: var(--ink-3); }
            .detail-layout { display: grid; grid-template-columns: minmax(0, 1fr) 350px; gap: 28px; align-items: start; }
            .detail-sheet { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 32px; }
            .detail-specs { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; padding: 16px 0 22px; margin-bottom: 24px; border-bottom: 1px solid var(--border); }
            .spec-label { font-family: var(--font-mono); font-size: 0.7rem; text-transform: uppercase; letter-spacing: 0.06em; color: var(--ink-4); margin-bottom: 4px; }
            .spec-val { font-weight: 600; font-size: 0.95rem; color: var(--ink); }
            .prose-block { white-space: pre-line; color: var(--ink-2); line-height: 1.72; max-width: 68ch; font-size: 0.94rem; }

            /* ---- Forms & Pure-CSS :has() Role Toggle ---- */
            .form-group { margin-bottom: 15px; }
            .form-label { display: block; font-weight: 600; font-size: 0.82rem; color: var(--ink); margin-bottom: 5px; }
            .form-error { font-size: 0.8rem; color: var(--danger); font-weight: 500; margin-top: 4px; }
            .form-control, select.form-control, textarea.form-control {
              width: 100%; min-height: 40px; padding: 9px 12px; border: 1px solid var(--border-strong);
              border-radius: var(--radius-xs); background: var(--surface); color: var(--ink);
              font-family: var(--font-sans); font-size: 0.9rem; transition: border-color var(--ease);
            }
            textarea.form-control { min-height: 108px; resize: vertical; }
            .form-control:focus { border-color: var(--ink); outline: 2px solid rgba(17,17,17,0.08); outline-offset: 0; }
            .form-row { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
            .form-row-3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
            .file-drop { border: 1px dashed var(--border-strong); border-radius: var(--radius-sm); padding: 14px; text-align: center; background: var(--bg); }
            .file-drop input[type="file"] { margin-top: 6px; max-width: 100%; font-size: 0.82rem; }
            .recruiter-only { display: none; }
            form:has(input[name="role"][value="RECRUITER"]:checked) .recruiter-only { display: block; }
            .role-choice { padding: 12px; display: flex; align-items: flex-start; gap: 9px; cursor: pointer; border: 1px solid var(--border); border-radius: var(--radius-sm); background: var(--bg); transition: border-color var(--ease), background var(--ease); }
            .role-choice:has(input:checked) { border-color: var(--ink); background: var(--surface); }

            /* ---- Split Editorial Auth ---- */
            .auth-split {
              max-width: 960px; margin: 44px auto; padding: 0 24px;
              display: grid; grid-template-columns: 0.9fr 1.1fr; gap: 0;
            }
            .auth-panel-dark {
              background: var(--ink); color: #FAF9F6; padding: 36px; border-radius: var(--radius-lg) 0 0 var(--radius-lg);
              display: flex; flex-direction: column; justify-content: space-between;
            }
            .auth-panel-dark h2 { color: #FAF9F6; font-size: 1.55rem; margin-bottom: 10px; }
            .auth-panel-dark p { color: #A1A1AA; font-size: 0.88rem; }
            .auth-points { list-style: none; padding: 0; margin: 24px 0 0; display: grid; gap: 10px; font-size: 0.84rem; color: #D4D4D8; }
            .auth-points li { display: flex; align-items: center; gap: 8px; }
            .auth-points .icon { color: var(--teal-bright); }
            .auth-panel-form { background: var(--surface); border: 1px solid var(--border); border-left: none; border-radius: 0 var(--radius-lg) var(--radius-lg) 0; padding: 36px; }
            .demo-list { margin-top: 22px; padding-top: 18px; border-top: 1px solid var(--border); display: grid; gap: 8px; }
            .demo-row { display: flex; align-items: center; justify-content: space-between; gap: 10px; padding: 8px 10px; background: var(--bg); border: 1px solid var(--border); border-radius: var(--radius-xs); font-size: 0.8rem; }

            /* ---- Dashboards, KPIs & Tables ---- */
            .kpi-strip { display: grid; grid-template-columns: repeat(4, 1fr); background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); overflow: hidden; margin-bottom: 22px; }
            .kpi-card { padding: 18px 20px; border-right: 1px solid var(--border); }
            .kpi-card:last-child { border-right: none; }
            .kpi-label { font-family: var(--font-mono); font-size: 0.7rem; font-weight: 600; color: var(--ink-4); text-transform: uppercase; letter-spacing: 0.06em; }
            .kpi-value { font-family: var(--font-mono); font-size: 1.75rem; font-weight: 600; color: var(--ink); margin-top: 4px; font-variant-numeric: tabular-nums; }
            .kpi-sub { font-size: 0.78rem; color: var(--ink-3); margin-top: 2px; }
            .subnav { display: flex; gap: 4px; flex-wrap: wrap; border-bottom: 1px solid var(--border); margin-bottom: 22px; }
            .subnav a { padding: 9px 13px; min-height: 40px; display: inline-flex; align-items: center; gap: 6px; color: var(--ink-3); font-weight: 500; font-size: 0.86rem; border-bottom: 2px solid transparent; margin-bottom: -1px; }
            .subnav a:hover { color: var(--ink); }
            .subnav a.active { color: var(--ink); font-weight: 600; border-bottom-color: var(--ink); }
            .table-wrap { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); overflow-x: auto; }
            table { width: 100%; border-collapse: collapse; min-width: 680px; }
            th, td { padding: 11px 16px; text-align: left; border-bottom: 1px solid var(--border); vertical-align: middle; font-size: 0.86rem; }
            th { background: var(--bg-subtle); color: var(--ink-3); font-family: var(--font-mono); font-weight: 600; font-size: 0.7rem; text-transform: uppercase; letter-spacing: 0.05em; }
            tr:last-child td { border-bottom: none; }
            tbody tr:hover { background: var(--surface-hover); }

            /* ---- Analytics & Dark Runtime Console ---- */
            .bar-row { margin-bottom: 12px; }
            .bar-row-head { display: flex; justify-content: space-between; font-size: 0.84rem; margin-bottom: 5px; }
            .bar-track { height: 6px; background: var(--bg-subtle); border-radius: var(--radius-full); overflow: hidden; }
            .bar-fill { height: 100%; background: var(--ink); border-radius: var(--radius-full); }
            .bar-fill-green { background: var(--teal); }
            .runtime-panel { background: #0C0C0E; color: #E4E4E7; border-radius: var(--radius-md); padding: 22px; border: 1px solid #27272A; }
            .runtime-panel h3 { color: #FAF9F6; }
            .runtime-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 1px; background: #27272A; border: 1px solid #27272A; border-radius: var(--radius-sm); overflow: hidden; margin-top: 14px; }
            .runtime-cell { background: #141417; padding: 14px; }
            .runtime-k { font-family: var(--font-mono); font-size: 0.68rem; color: #A1A1AA; text-transform: uppercase; letter-spacing: 0.06em; }
            .runtime-v { font-family: var(--font-mono); font-size: 0.9rem; color: #5EEAD4; font-weight: 600; margin-top: 4px; word-break: break-word; }

            /* ---- Architecture Trio ---- */
            .arch-card { padding: 22px; background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); }
            .arch-icon { width: 34px; height: 34px; border-radius: 7px; background: var(--bg-subtle); border: 1px solid var(--border); color: var(--ink); display: inline-flex; align-items: center; justify-content: center; margin-bottom: 14px; }

            /* ---- Obsidian CTA Band ---- */
            .cta-banner { background: var(--ink); color: #FAF9F6; border-radius: var(--radius-lg); padding: 40px; display: flex; align-items: center; justify-content: space-between; gap: 24px; flex-wrap: wrap; }
            .cta-banner h2 { color: #FAF9F6; margin-bottom: 6px; }
            .cta-banner p { color: #A1A1AA; margin: 0; max-width: 520px; font-size: 0.94rem; }

            /* ---- Pure-CSS 3D Scroll Cylinder Showcase (zero JS) ---- */
            .cyl-track {
              --cyl-w: clamp(220px, 24vw, 310px);
              --cyl-h: calc(var(--cyl-w) * 1.18);
              --cyl-gap: clamp(28px, 5vw, 76px);
              /* 10 cards => 36deg step, 2 * tan(18deg) = 0.6498394 */
              --cyl-r: calc(var(--cyl-w) / 0.6498394 + var(--cyl-gap));
              position: relative;
              height: 290vh;
              background: #0B0B0D;
              color: #FAF9F6;
              border-top: 1px solid #222226;
              border-bottom: 1px solid #222226;
              view-timeline-name: --cyl-scroll;
              view-timeline-axis: block;
            }
            .cyl-sticky {
              position: sticky;
              top: var(--header-h);
              height: calc(100vh - var(--header-h));
              display: flex;
              flex-direction: column;
              justify-content: space-between;
              padding: 28px 0 26px;
              overflow: hidden;
            }
            .cyl-header {
              display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; flex-wrap: wrap;
              position: relative; z-index: 4;
            }
            .cyl-kicker {
              display: inline-flex; align-items: center; gap: 8px;
              font-family: var(--font-mono); font-size: 0.72rem; letter-spacing: 0.08em;
              text-transform: uppercase; color: #5EEAD4; margin-bottom: 6px;
            }
            .cyl-title { color: #FAF9F6; margin: 0; font-size: clamp(1.35rem, 2.4vw, 1.9rem); letter-spacing: -0.025em; }
            .cyl-title .serif-accent { color: #5EEAD4; }
            .cyl-hint {
              font-family: var(--font-mono); font-size: 0.72rem; color: #A1A1AA;
              letter-spacing: 0.06em; text-transform: uppercase;
            }
            .cyl-stage {
              position: relative;
              flex: 1;
              display: flex;
              align-items: center;
              justify-content: center;
              perspective: calc(var(--cyl-r) * 1.08);
              perspective-origin: 50% 50%;
              min-height: 360px;
            }
            .cyl-vignette {
              position: absolute; inset: 0; pointer-events: none; z-index: 2;
              background: radial-gradient(ellipse 68% 62% at 50% 50%, rgba(11,11,13,0) 42%, rgba(11,11,13,0.72) 86%, #0B0B0D 100%);
            }
            .cyl-ring {
              position: relative;
              width: var(--cyl-w);
              height: var(--cyl-h);
              transform-style: preserve-3d;
              transform: translate3d(0, 0, calc(var(--cyl-r) * -1)) rotateX(0deg) rotateY(0deg);
              will-change: transform;
            }
            @supports (animation-timeline: view()) {
              .cyl-ring {
                animation: cyl-spin linear both;
                animation-timeline: --cyl-scroll;
                animation-range: contain 0% contain 100%;
              }
              .cyl-progress-fill {
                animation: cyl-progress linear both;
                animation-timeline: --cyl-scroll;
                animation-range: contain 0% contain 100%;
              }
            }
            @keyframes cyl-spin {
              from { transform: translate3d(0, 0, calc(var(--cyl-r) * -1)) rotateX(0deg) rotateY(0deg); }
              to   { transform: translate3d(0, 0, calc(var(--cyl-r) * -1)) rotateX(0deg) rotateY(-324deg); }
            }
            @keyframes cyl-progress {
              from { transform: scaleX(0); }
              to   { transform: scaleX(1); }
            }
            .cyl-card {
              position: absolute;
              inset: 0;
              display: flex;
              flex-direction: column;
              justify-content: space-between;
              padding: 22px;
              border-radius: 14px;
              border: 1px solid rgba(250,249,246,0.14);
              color: #FAF9F6;
              backface-visibility: hidden;
              -webkit-backface-visibility: hidden;
              text-decoration: none;
              overflow: hidden;
              box-shadow: 0 24px 60px rgba(0,0,0,0.52);
              transition: border-color var(--ease);
            }
            .cyl-card::before {
              content: "";
              position: absolute; inset: 0; pointer-events: none;
              background-image: linear-gradient(rgba(255,255,255,0.035) 1px, transparent 1px),
                                linear-gradient(90deg, rgba(255,255,255,0.035) 1px, transparent 1px);
              background-size: 28px 28px;
              mask-image: radial-gradient(circle at 80% 18%, rgba(0,0,0,0.8), transparent 65%);
            }
            .cyl-card:hover { border-color: #5EEAD4; color: #FAF9F6; }
            .cyl-c0 { background: radial-gradient(circle at 85% 10%, rgba(20,184,166,0.28), transparent 55%), linear-gradient(160deg, #16161B 0%, #0E0E11 100%); }
            .cyl-c1 { background: radial-gradient(circle at 18% 12%, rgba(94,234,212,0.22), transparent 56%), linear-gradient(160deg, #0F3431 0%, #0A1D1B 100%); }
            .cyl-c2 { background: radial-gradient(circle at 82% 85%, rgba(129,140,248,0.26), transparent 56%), linear-gradient(160deg, #1E1B4B 0%, #0F0E26 100%); }
            .cyl-c3 { background: radial-gradient(circle at 15% 82%, rgba(251,146,60,0.22), transparent 55%), linear-gradient(160deg, #431407 0%, #1F0B05 100%); }
            .cyl-c4 { background: radial-gradient(circle at 82% 15%, rgba(52,211,153,0.22), transparent 55%), linear-gradient(160deg, #052E16 0%, #04190D 100%); }
            .cyl-c5 { background: radial-gradient(circle at 18% 18%, rgba(196,181,253,0.22), transparent 55%), linear-gradient(160deg, #2E1065 0%, #160830 100%); }
            .cyl-c6 { background: radial-gradient(circle at 80% 80%, rgba(148,163,184,0.22), transparent 55%), linear-gradient(160deg, #1E293B 0%, #0B1120 100%); }
            .cyl-c7 { background: radial-gradient(circle at 85% 15%, rgba(248,113,113,0.22), transparent 55%), linear-gradient(160deg, #450A0A 0%, #1F0505 100%); }

            .cyl-card-top { position: relative; z-index: 1; display: flex; align-items: center; justify-content: space-between; gap: 8px; }
            .cyl-idx { font-family: var(--font-mono); font-size: 0.7rem; color: rgba(250,249,246,0.58); letter-spacing: 0.06em; }
            .cyl-badge {
              font-family: var(--font-mono); font-size: 0.66rem; font-weight: 600; text-transform: uppercase; letter-spacing: 0.05em;
              padding: 3px 8px; border-radius: 999px; border: 1px solid rgba(94,234,212,0.38); color: #5EEAD4; background: rgba(15,118,110,0.2);
            }
            .cyl-card-mid { position: relative; z-index: 1; margin: auto 0; padding: 14px 0; }
            .cyl-cat {
              font-family: var(--font-mono); font-size: 0.68rem; text-transform: uppercase; letter-spacing: 0.1em;
              color: rgba(250,249,246,0.62); margin-bottom: 10px;
            }
            .cyl-role {
              font-size: clamp(1.12rem, 1.5vw, 1.38rem); font-weight: 700; line-height: 1.18;
              letter-spacing: -0.025em; color: #FAF9F6; margin-bottom: 8px;
              display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
            }
            .cyl-co { font-size: 0.84rem; color: rgba(250,249,246,0.72); }
            .cyl-card-bot { position: relative; z-index: 1; display: flex; flex-direction: column; gap: 10px; padding-top: 12px; border-top: 1px solid rgba(250,249,246,0.12); }
            .cyl-meta-line { font-size: 0.78rem; color: rgba(250,249,246,0.68); display: flex; justify-content: space-between; gap: 8px; }
            .cyl-sal { font-family: var(--font-mono); font-size: 0.82rem; font-weight: 600; color: #FAF9F6; font-variant-numeric: tabular-nums; }
            .cyl-cta-pill {
              display: inline-flex; align-items: center; justify-content: space-between; width: 100%;
              padding: 8px 14px; border-radius: 999px; background: #FAF9F6; color: #111111;
              font-size: 0.76rem; font-weight: 700; letter-spacing: 0.04em; text-transform: uppercase;
            }
            .cyl-card:hover .cyl-cta-pill { background: #5EEAD4; color: #0B0B0D; }

            .cyl-foot { position: relative; z-index: 4; display: flex; align-items: center; justify-content: space-between; gap: 18px; }
            .cyl-progress { flex: 1; height: 2px; background: rgba(250,249,246,0.14); border-radius: 999px; overflow: hidden; }
            .cyl-progress-fill { height: 100%; background: #5EEAD4; transform-origin: left center; transform: scaleX(0.1); }
            .cyl-foot-link {
              display: inline-flex; align-items: center; gap: 6px; padding: 7px 14px;
              border-radius: 999px; border: 1px solid rgba(250,249,246,0.26); color: #FAF9F6;
              font-family: var(--font-mono); font-size: 0.72rem; font-weight: 600; letter-spacing: 0.04em; text-transform: uppercase; white-space: nowrap;
            }
            .cyl-foot-link:hover { border-color: #5EEAD4; color: #5EEAD4; }

            /* Graceful fallback for browsers without scroll-driven animations or reduced-motion */
            @media (prefers-reduced-motion: reduce) {
              .cyl-track { height: auto; }
              .cyl-sticky { position: static; height: auto; padding: 48px 0; }
              .cyl-stage { perspective: none; overflow-x: auto; justify-content: flex-start; padding: 12px 24px 20px; }
              .cyl-vignette, .cyl-progress { display: none; }
              .cyl-ring { width: auto; height: auto; transform: none !important; animation: none !important; display: flex; gap: 14px; }
              .cyl-card { position: relative; transform: none !important; width: 280px; min-height: 340px; flex-shrink: 0; }
            }
            @supports not (animation-timeline: view()) {
              .cyl-track { height: auto; }
              .cyl-sticky { position: static; height: auto; padding: 48px 0; }
              .cyl-stage { perspective: none; overflow-x: auto; justify-content: flex-start; padding: 12px 24px 20px; }
              .cyl-vignette, .cyl-progress { display: none; }
              .cyl-ring { width: auto; height: auto; transform: none; display: flex; gap: 14px; }
              .cyl-card { position: relative; transform: none !important; width: 280px; min-height: 340px; flex-shrink: 0; }
            }
            @media (max-width: 768px) {
              .cyl-track { --cyl-w: 72vw; --cyl-gap: 18vw; height: 240vh; }
              .cyl-card { padding: 18px; }
            }

            .pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 24px; }
            .empty-state { text-align: center; padding: 56px 24px; background: var(--surface); border: 1px dashed var(--border-strong); border-radius: var(--radius-md); }
            .site-footer { background: var(--surface); border-top: 1px solid var(--border); padding: 38px 0 28px; margin-top: 52px; }
            .footer-grid { display: grid; grid-template-columns: 1.7fr 1fr 1fr 1fr; gap: 28px; margin-bottom: 24px; }
            .footer-title { font-family: var(--font-mono); font-weight: 600; font-size: 0.72rem; text-transform: uppercase; letter-spacing: 0.06em; color: var(--ink-4); margin-bottom: 10px; }
            .footer-list { list-style: none; padding: 0; margin: 0; display: grid; gap: 7px; }
            .footer-list a { color: var(--ink-2); font-size: 0.86rem; }
            .footer-list a:hover { color: var(--teal); }
            .footer-bottom { padding-top: 18px; border-top: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; font-size: 0.8rem; color: var(--ink-4); }
            .inline-form { display: inline; }
            .actions-row { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }

            @media (max-width: 1024px) {
              .hero-grid { grid-template-columns: 1fr; gap: 28px; }
              .grid-3, .grid-4 { grid-template-columns: repeat(2, 1fr); }
              .filter-bar-selects { grid-template-columns: repeat(3, 1fr); }
              .job-row { grid-template-columns: 38px minmax(0, 1fr) auto; }
              .job-row-meta { display: none; }
              .detail-layout { grid-template-columns: 1fr; }
              .kpi-strip { grid-template-columns: repeat(2, 1fr); }
              .kpi-card:nth-child(2) { border-right: none; }
              .kpi-card:nth-child(-n+2) { border-bottom: 1px solid var(--border); }
              .runtime-grid { grid-template-columns: repeat(2, 1fr); }
            }
            @media (max-width: 768px) {
              .hero { padding: 36px 0 32px; }
              .hero-search, .filter-bar-top, .grid-2, .grid-3, .form-row, .form-row-3 { grid-template-columns: 1fr; }
              .search-field + .search-field { border-left: none; border-top: 1px solid var(--border); }
              .filter-bar-selects { grid-template-columns: repeat(2, 1fr); }
              .job-row { grid-template-columns: 36px minmax(0, 1fr); gap: 10px 12px; }
              .job-row-right { grid-column: 2; flex-direction: row; justify-content: space-between; align-items: center; width: 100%; }
              .auth-split { grid-template-columns: 1fr; }
              .auth-panel-dark { border-radius: var(--radius-lg) var(--radius-lg) 0 0; }
              .auth-panel-form { border-left: 1px solid var(--border); border-top: none; border-radius: 0 0 var(--radius-lg) var(--radius-lg); }
              .metric-ledger, .footer-grid { grid-template-columns: repeat(2, 1fr); }
              .detail-specs { grid-template-columns: 1fr; }
              .nav-links, .nav-actions, .nav-live-pill { display: none; }
              .mobile-nav { display: block; }
            }
            @media (max-width: 480px) {
              .container { padding: 0 16px; }
              .grid-4, .footer-grid, .runtime-grid, .kpi-strip, .filter-bar-selects { grid-template-columns: 1fr; }
              .kpi-card { border-right: none; border-bottom: 1px solid var(--border); }
              .kpi-card:last-child { border-bottom: none; }
              .cta-banner { padding: 28px 22px; }
              .detail-sheet { padding: 22px; }
            }
            """;
}
