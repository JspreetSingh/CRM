-- V3: Seed diverse skills across Tech, Finance, Accounting, HR, Sales, Marketing, Operations, and Legal

INSERT INTO skills (name) VALUES
    -- Backend & Engineering
    ('java'),
    ('spring boot'),
    ('python'),
    ('node.js'),
    ('go'),
    -- Frontend & Mobile
    ('react'),
    ('typescript'),
    ('flutter'),
    -- Data & AI
    ('sql'),
    ('postgresql'),
    ('mongodb'),
    ('machine learning'),
    ('power bi'),
    -- Cloud, DevOps, QA & Security
    ('aws'),
    ('docker'),
    ('kubernetes'),
    ('ci/cd'),
    ('selenium'),
    ('cybersecurity'),
    -- Product & Project
    ('product management'),
    ('project management'),
    -- Finance & Accounting
    ('accounting'),
    ('financial modeling'),
    ('tally'),
    ('gst & taxation'),
    ('auditing'),
    -- HR & Recruiting
    ('talent acquisition'),
    ('hr operations'),
    ('payroll management'),
    -- Sales & Marketing
    ('b2b sales'),
    ('digital marketing'),
    ('seo'),
    -- Operations & Legal
    ('supply chain'),
    ('contract law')
ON CONFLICT (name) DO NOTHING;
