package com.javahire.ui;

/**
 * Pure Java stylesheet definition (UI/UX Pro Max Flat Design system) served at /css/app.css.
 * Includes zero-JS responsive mobile menu (&lt;details&gt;) and CSS :has() recruiter company toggle.
 */
public final class JavaHireTheme {

    private JavaHireTheme() {}

    public static final String CSS = """
            :root {
              --bg: #F8FAFC; --bg-hero: #F0F9FF; --surface: #FFFFFF; --surface-muted: #F1F5F9;
              --border: #E2E8F0; --border-strong: #CBD5E1; --border-sky: #BAE6FD;
              --text: #0F172A; --text-strong: #0C4A6E; --text-secondary: #475569; --text-muted: #64748B;
              --primary: #0369A1; --primary-hover: #075985; --primary-soft: #E0F2FE; --sky: #0EA5E9;
              --cta: #15803D; --cta-hover: #166534; --cta-soft: #DCFCE7;
              --warn: #B45309; --warn-soft: #FEF3C7; --danger: #B91C1C; --danger-soft: #FEE2E2;
              --indigo: #4338CA; --indigo-soft: #E0E7FF;
              --font-display: 'Plus Jakarta Sans', 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
              --font-body: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
              --font-mono: 'JetBrains Mono', ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
              --radius-sm: 6px; --radius-md: 10px; --radius-lg: 14px; --radius-full: 999px;
              --container: 1200px; --header-h: 68px; --transition: 180ms ease;
            }
            *, *::before, *::after { box-sizing: border-box; }
            html { scroll-behavior: smooth; -webkit-font-smoothing: antialiased; }
            body {
              margin: 0; font-family: var(--font-body); font-size: 15px; line-height: 1.55;
              color: var(--text); background: var(--bg); min-height: 100vh; display: flex; flex-direction: column;
            }
            main { flex: 1; }
            h1, h2, h3, h4 { font-family: var(--font-display); color: var(--text); margin: 0 0 12px; line-height: 1.2; letter-spacing: -0.02em; }
            h1 { font-size: clamp(1.9rem, 3.6vw, 2.85rem); font-weight: 800; }
            h2 { font-size: clamp(1.4rem, 2.4vw, 1.85rem); font-weight: 700; }
            h3 { font-size: 1.125rem; font-weight: 700; }
            p { margin: 0 0 12px; color: var(--text-secondary); }
            a { color: var(--primary); text-decoration: none; transition: color var(--transition); }
            a:hover { color: var(--primary-hover); }
            :focus-visible { outline: 2px solid var(--sky); outline-offset: 2px; }
            @media (prefers-reduced-motion: reduce) {
              *, *::before, *::after { transition-duration: 0.01ms !important; animation-duration: 0.01ms !important; scroll-behavior: auto !important; }
            }
            .container { width: 100%; max-width: var(--container); margin: 0 auto; padding: 0 20px; }
            .section { padding: 56px 0; }
            .section-tight { padding: 32px 0; }
            .muted { color: var(--text-muted); }
            .small { font-size: 0.85rem; }
            .mono { font-family: var(--font-mono); }
            .icon { width: 18px; height: 18px; display: inline-block; flex-shrink: 0; stroke: currentColor; fill: none; stroke-width: 1.9; stroke-linecap: round; stroke-linejoin: round; }
            .icon-sm { width: 15px; height: 15px; }

            /* Header & zero-JS mobile menu */
            .site-header { position: sticky; top: 0; z-index: 50; background: var(--surface); border-bottom: 1px solid var(--border); min-height: var(--header-h); }
            .nav-inner { display: flex; align-items: center; justify-content: space-between; gap: 16px; min-height: var(--header-h); }
            .brand { display: inline-flex; align-items: center; gap: 10px; color: var(--text); font-family: var(--font-display); font-weight: 800; font-size: 1.2rem; letter-spacing: -0.03em; min-height: 44px; }
            .brand:hover { color: var(--primary); }
            .brand-mark { width: 34px; height: 34px; border-radius: 8px; background: var(--primary); color: #fff; display: inline-flex; align-items: center; justify-content: center; }
            .nav-links { display: flex; align-items: center; gap: 4px; }
            .nav-link { display: inline-flex; align-items: center; gap: 6px; padding: 8px 14px; min-height: 44px; border-radius: var(--radius-sm); color: var(--text-secondary); font-weight: 500; font-size: 0.94rem; transition: background var(--transition), color var(--transition); }
            .nav-link:hover { background: var(--surface-muted); color: var(--text); }
            .nav-actions { display: flex; align-items: center; gap: 10px; }
            .mobile-nav { display: none; }
            .mobile-nav summary { list-style: none; display: inline-flex; align-items: center; justify-content: center; min-width: 44px; min-height: 44px; border: 1px solid var(--border); border-radius: var(--radius-sm); cursor: pointer; color: var(--text); }
            .mobile-nav summary::-webkit-details-marker { display: none; }
            .mobile-nav-panel { position: absolute; left: 0; right: 0; top: var(--header-h); background: var(--surface); border-bottom: 1px solid var(--border); padding: 12px 20px; display: flex; flex-direction: column; gap: 6px; }

            /* Buttons */
            .btn { display: inline-flex; align-items: center; justify-content: center; gap: 8px; min-height: 44px; padding: 10px 18px; border-radius: var(--radius-sm); border: 1px solid transparent; font-family: var(--font-body); font-size: 0.94rem; font-weight: 600; cursor: pointer; text-decoration: none; white-space: nowrap; transition: background var(--transition), border-color var(--transition), color var(--transition); }
            .btn-sm { min-height: 36px; padding: 6px 12px; font-size: 0.85rem; }
            .btn-block { width: 100%; }
            .btn-primary { background: var(--primary); color: #fff; }
            .btn-primary:hover { background: var(--primary-hover); color: #fff; }
            .btn-cta { background: var(--cta); color: #fff; }
            .btn-cta:hover { background: var(--cta-hover); color: #fff; }
            .btn-outline { background: var(--surface); color: var(--text); border-color: var(--border-strong); }
            .btn-outline:hover { background: var(--surface-muted); color: var(--text); border-color: var(--text-muted); }
            .btn-ghost { background: transparent; color: var(--text-secondary); }
            .btn-ghost:hover { background: var(--surface-muted); color: var(--text); }
            .btn-danger { background: var(--danger-soft); color: var(--danger); border-color: #FECACA; }
            .btn-danger:hover { background: var(--danger); color: #fff; border-color: var(--danger); }
            .btn-warn { background: var(--warn-soft); color: var(--warn); border-color: #FDE68A; }

            /* Alerts */
            .flash-stack { margin: 16px auto 0; max-width: var(--container); padding: 0 20px; }
            .alert { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; padding: 12px 16px; border-radius: var(--radius-md); border: 1px solid var(--border); margin-bottom: 12px; font-size: 0.93rem; font-weight: 500; }
            .alert-success { background: var(--cta-soft); border-color: #86EFAC; color: #14532D; }
            .alert-error { background: var(--danger-soft); border-color: #FCA5A5; color: #7F1D1D; }
            .alert-info { background: var(--primary-soft); border-color: var(--border-sky); color: var(--text-strong); }

            /* Hero */
            .hero { background: var(--bg-hero); border-bottom: 1px solid var(--border-sky); padding: 64px 0 56px; }
            .hero-inner { max-width: 860px; margin: 0 auto; text-align: center; }
            .hero-eyebrow { display: inline-flex; align-items: center; gap: 8px; padding: 6px 14px; border-radius: var(--radius-full); background: var(--surface); border: 1px solid var(--border-sky); color: var(--primary); font-size: 0.82rem; font-weight: 600; margin-bottom: 20px; }
            .hero-sub { font-size: 1.1rem; color: var(--text-secondary); max-width: 660px; margin: 0 auto 28px; }
            .hero-search { display: grid; grid-template-columns: 1.5fr 1fr auto; gap: 10px; background: var(--surface); border: 1px solid var(--border-sky); border-radius: var(--radius-md); padding: 10px; text-align: left; }
            .search-field { display: flex; align-items: center; gap: 10px; padding: 0 12px; border-radius: var(--radius-sm); border: 1px solid transparent; background: var(--surface); }
            .search-field:focus-within { border-color: var(--sky); }
            .search-field .icon { color: var(--text-muted); }
            .search-field input { width: 100%; border: none; outline: none; font-family: var(--font-body); font-size: 0.96rem; color: var(--text); background: transparent; min-height: 44px; }
            .search-suggestions { display: flex; flex-wrap: wrap; justify-content: center; gap: 8px; margin-top: 16px; font-size: 0.86rem; color: var(--text-muted); align-items: center; }
            .chip-link { display: inline-flex; align-items: center; padding: 4px 12px; border-radius: var(--radius-full); background: var(--surface); border: 1px solid var(--border); color: var(--text-strong); font-size: 0.82rem; font-weight: 500; transition: border-color var(--transition), background var(--transition); }
            .chip-link:hover { border-color: var(--primary); background: var(--primary-soft); color: var(--primary); }
            .trust-strip { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-top: 40px; padding-top: 28px; border-top: 1px solid var(--border-sky); }
            .trust-stat-value { font-family: var(--font-display); font-size: 1.55rem; font-weight: 800; color: var(--text-strong); }
            .trust-stat-label { font-size: 0.84rem; color: var(--text-secondary); }

            /* Cards & Grids */
            .card { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 20px; }
            .card-interactive { transition: border-color var(--transition); }
            .card-interactive:hover { border-color: var(--primary); }
            .section-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; margin-bottom: 24px; flex-wrap: wrap; }
            .section-head p { margin: 4px 0 0; }
            .grid-2 { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
            .grid-3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
            .grid-4 { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
            .cat-tile { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 16px 18px; background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); color: var(--text); font-weight: 600; transition: border-color var(--transition), background var(--transition); }
            .cat-tile:hover { border-color: var(--primary); background: var(--bg-hero); color: var(--primary); }

            /* Job Cards */
            .job-card { display: flex; flex-direction: column; gap: 14px; height: 100%; }
            .job-card-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; }
            .company-row { display: flex; align-items: center; gap: 12px; min-width: 0; }
            .company-avatar { width: 44px; height: 44px; border-radius: var(--radius-sm); background: var(--primary-soft); border: 1px solid var(--border-sky); color: var(--text-strong); display: inline-flex; align-items: center; justify-content: center; font-family: var(--font-display); font-weight: 800; font-size: 0.92rem; flex-shrink: 0; }
            .job-title-link { color: var(--text); font-family: var(--font-display); font-weight: 700; font-size: 1.05rem; line-height: 1.3; display: block; }
            .job-title-link:hover { color: var(--primary); }
            .job-meta { display: flex; flex-wrap: wrap; gap: 12px; font-size: 0.85rem; color: var(--text-secondary); }
            .job-meta span { display: inline-flex; align-items: center; gap: 5px; }
            .tag-row { display: flex; flex-wrap: wrap; gap: 6px; }
            .tag { display: inline-flex; align-items: center; padding: 3px 10px; border-radius: var(--radius-full); background: var(--surface-muted); border: 1px solid var(--border); color: var(--text-secondary); font-size: 0.78rem; font-weight: 500; }
            .tag-featured { background: var(--primary-soft); border-color: var(--border-sky); color: var(--primary); font-weight: 600; }
            .job-card-footer { margin-top: auto; padding-top: 12px; border-top: 1px solid var(--border); display: flex; align-items: center; justify-content: space-between; gap: 12px; }
            .salary { font-family: var(--font-display); font-weight: 700; color: var(--text-strong); font-size: 0.95rem; }

            /* Badges */
            .badge { display: inline-flex; align-items: center; gap: 4px; padding: 3px 10px; border-radius: var(--radius-full); font-size: 0.76rem; font-weight: 600; border: 1px solid transparent; white-space: nowrap; }
            .badge-open, .badge-offered, .badge-enabled { background: var(--cta-soft); color: #14532D; border-color: #86EFAC; }
            .badge-pending_approval, .badge-reviewing { background: var(--warn-soft); color: #92400E; border-color: #FCD34D; }
            .badge-shortlisted, .badge-interview { background: var(--primary-soft); color: var(--text-strong); border-color: var(--border-sky); }
            .badge-submitted { background: var(--indigo-soft); color: var(--indigo); border-color: #C7D2FE; }
            .badge-closed, .badge-withdrawn { background: var(--surface-muted); color: var(--text-secondary); border-color: var(--border-strong); }
            .badge-rejected, .badge-disabled { background: var(--danger-soft); color: var(--danger); border-color: #FCA5A5; }
            .badge-verified { background: var(--primary-soft); color: var(--primary); border-color: var(--border-sky); }

            /* Layouts */
            .page-header { background: var(--surface); border-bottom: 1px solid var(--border); padding: 28px 0; }
            .page-header-inner { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
            .page-header h1 { font-size: clamp(1.45rem, 2.5vw, 1.9rem); margin-bottom: 4px; }
            .page-header p { margin: 0; }
            .jobs-layout { display: grid; grid-template-columns: 270px 1fr; gap: 24px; align-items: start; }
            .filter-panel { position: sticky; top: calc(var(--header-h) + 20px); }
            .detail-layout { display: grid; grid-template-columns: 1fr 360px; gap: 24px; align-items: start; }
            .prose-block { white-space: pre-line; color: var(--text-secondary); line-height: 1.7; }

            /* Forms & pure-CSS Recruiter role toggle */
            .form-group { margin-bottom: 16px; }
            .form-label { display: block; font-weight: 600; font-size: 0.88rem; color: var(--text); margin-bottom: 6px; }
            .form-error { font-size: 0.82rem; color: var(--danger); font-weight: 500; margin-top: 4px; }
            .form-control, select.form-control, textarea.form-control { width: 100%; min-height: 44px; padding: 10px 12px; border: 1px solid var(--border-strong); border-radius: var(--radius-sm); background: var(--surface); color: var(--text); font-family: var(--font-body); font-size: 0.94rem; transition: border-color var(--transition); }
            textarea.form-control { min-height: 110px; resize: vertical; }
            .form-control:focus { border-color: var(--primary); outline: 2px solid var(--primary-soft); outline-offset: 0; }
            .form-row { display: grid; grid-template-columns: repeat(2, 1fr); gap: 14px; }
            .form-row-3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
            .file-drop { border: 1.5px dashed var(--border-strong); border-radius: var(--radius-md); padding: 16px; text-align: center; background: var(--bg); }
            .file-drop input[type="file"] { margin-top: 8px; max-width: 100%; font-size: 0.85rem; }
            .recruiter-only { display: none; }
            form:has(input[name="role"][value="RECRUITER"]:checked) .recruiter-only { display: block; }

            /* Auth */
            .auth-wrap { max-width: 960px; margin: 40px auto; padding: 0 20px; display: grid; grid-template-columns: 1.1fr 0.9fr; gap: 24px; align-items: start; }
            .demo-creds { background: var(--bg-hero); border: 1px solid var(--border-sky); border-radius: var(--radius-md); padding: 20px; }
            .demo-account { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-sm); padding: 10px 12px; margin-top: 10px; display: flex; justify-content: space-between; align-items: center; gap: 8px; font-size: 0.84rem; }

            /* Dashboards */
            .kpi-card { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 18px 20px; }
            .kpi-label { font-size: 0.82rem; font-weight: 600; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.04em; }
            .kpi-value { font-family: var(--font-display); font-size: 1.9rem; font-weight: 800; color: var(--text-strong); margin-top: 4px; }
            .kpi-sub { font-size: 0.8rem; color: var(--text-secondary); margin-top: 2px; }
            .subnav { display: flex; gap: 6px; flex-wrap: wrap; border-bottom: 1px solid var(--border); margin-bottom: 24px; }
            .subnav a { padding: 10px 14px; min-height: 44px; display: inline-flex; align-items: center; gap: 6px; color: var(--text-secondary); font-weight: 600; font-size: 0.9rem; border-bottom: 2px solid transparent; margin-bottom: -1px; }
            .subnav a:hover { color: var(--primary); }
            .subnav a.active { color: var(--primary); border-bottom-color: var(--primary); }

            /* Tables */
            .table-wrap { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); overflow-x: auto; }
            table { width: 100%; border-collapse: collapse; min-width: 680px; }
            th, td { padding: 12px 16px; text-align: left; border-bottom: 1px solid var(--border); vertical-align: middle; font-size: 0.9rem; }
            th { background: var(--surface-muted); color: var(--text-secondary); font-weight: 600; font-size: 0.78rem; text-transform: uppercase; letter-spacing: 0.04em; }
            tr:last-child td { border-bottom: none; }
            tbody tr:hover { background: #F8FAFC; }

            /* Analytics & Runtime */
            .bar-row { margin-bottom: 12px; }
            .bar-row-head { display: flex; justify-content: space-between; font-size: 0.86rem; margin-bottom: 4px; }
            .bar-track { height: 8px; background: var(--surface-muted); border-radius: var(--radius-full); overflow: hidden; }
            .bar-fill { height: 100%; background: var(--primary); border-radius: var(--radius-full); }
            .bar-fill-green { background: var(--cta); }
            .runtime-panel { background: #0F172A; color: #E2E8F0; border-radius: var(--radius-md); padding: 22px; border: 1px solid #1E293B; }
            .runtime-panel h3 { color: #FFFFFF; }
            .runtime-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-top: 14px; }
            .runtime-cell { background: #1E293B; border: 1px solid #334155; border-radius: var(--radius-sm); padding: 12px; }
            .runtime-k { font-size: 0.72rem; color: #94A3B8; text-transform: uppercase; letter-spacing: 0.05em; }
            .runtime-v { font-family: var(--font-mono); font-size: 0.92rem; color: #38BDF8; font-weight: 600; margin-top: 4px; word-break: break-word; }

            /* CTA, Pagination, Footer */
            .cta-banner { background: var(--primary); color: #fff; border-radius: var(--radius-lg); padding: 40px 36px; display: flex; align-items: center; justify-content: space-between; gap: 24px; flex-wrap: wrap; }
            .cta-banner h2 { color: #fff; margin-bottom: 8px; }
            .cta-banner p { color: #E0F2FE; margin: 0; max-width: 560px; }
            .pagination { display: flex; justify-content: center; align-items: center; gap: 8px; margin-top: 28px; flex-wrap: wrap; }
            .empty-state { text-align: center; padding: 48px 24px; background: var(--surface); border: 1px dashed var(--border-strong); border-radius: var(--radius-md); }
            .site-footer { background: var(--surface); border-top: 1px solid var(--border); padding: 36px 0 28px; margin-top: 48px; }
            .footer-grid { display: grid; grid-template-columns: 1.6fr 1fr 1fr 1fr; gap: 24px; margin-bottom: 24px; }
            .footer-title { font-weight: 700; font-size: 0.88rem; color: var(--text); margin-bottom: 10px; }
            .footer-list { list-style: none; padding: 0; margin: 0; display: grid; gap: 6px; }
            .footer-list a { color: var(--text-secondary); font-size: 0.88rem; }
            .footer-list a:hover { color: var(--primary); }
            .footer-bottom { padding-top: 20px; border-top: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; font-size: 0.82rem; color: var(--text-muted); }
            .inline-form { display: inline; }
            .actions-row { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }

            @media (max-width: 1024px) {
              .grid-3, .grid-4 { grid-template-columns: repeat(2, 1fr); }
              .detail-layout, .jobs-layout { grid-template-columns: 1fr; }
              .filter-panel { position: static; }
              .runtime-grid { grid-template-columns: repeat(2, 1fr); }
            }
            @media (max-width: 768px) {
              .hero { padding: 40px 0 36px; }
              .hero-search, .grid-2, .grid-3, .form-row, .form-row-3, .auth-wrap { grid-template-columns: 1fr; }
              .trust-strip, .footer-grid { grid-template-columns: repeat(2, 1fr); }
              .nav-links, .nav-actions { display: none; }
              .mobile-nav { display: block; }
            }
            @media (max-width: 480px) {
              .grid-4, .footer-grid, .runtime-grid { grid-template-columns: 1fr; }
              .cta-banner { padding: 28px 22px; }
            }
            """;
}
