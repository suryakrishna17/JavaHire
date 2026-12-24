-- Support real-world external live job feeds (Remotive, Jobicy, Arbeitnow, etc.)
-- across ALL job types & categories with idempotent deduplication.

ALTER TABLE jobs ADD COLUMN external_source VARCHAR(40);
ALTER TABLE jobs ADD COLUMN external_id VARCHAR(160);
ALTER TABLE jobs ADD COLUMN external_company VARCHAR(160);
ALTER TABLE jobs ADD COLUMN apply_url VARCHAR(500);

CREATE UNIQUE INDEX uq_jobs_external ON jobs (external_source, external_id);
CREATE INDEX idx_jobs_external_source ON jobs (external_source);
