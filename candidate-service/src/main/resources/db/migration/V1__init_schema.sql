-- V1: Initial Recruit CRM schema (PostgreSQL / Supabase)

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT users_role_check CHECK (role IN ('ADMIN', 'CANDIDATE'))
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_users_email ON users (email);

CREATE TABLE IF NOT EXISTS skills (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_skills_name ON skills (name);

CREATE TABLE IF NOT EXISTS candidates (
    id UUID PRIMARY KEY,
    user_id UUID UNIQUE REFERENCES users(id),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(180) NOT NULL,
    phone VARCHAR(30),
    current_title VARCHAR(150),
    current_company VARCHAR(150),
    location_city VARCHAR(100),
    location_country VARCHAR(100),
    years_of_experience NUMERIC(4, 1),
    expected_salary NUMERIC(12, 2),
    currency VARCHAR(10),
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    source VARCHAR(20) NOT NULL DEFAULT 'PORTAL',
    resume_url VARCHAR(500),
    summary TEXT,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMPTZ,
    version BIGINT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT candidates_status_check CHECK (status IN ('NEW', 'SCREENING', 'INTERVIEW', 'OFFERED', 'HIRED', 'REJECTED')),
    CONSTRAINT candidates_source_check CHECK (source IN ('LINKEDIN', 'REFERRAL', 'PORTAL', 'AGENCY', 'DIRECT'))
);

CREATE INDEX IF NOT EXISTS idx_candidates_filter ON candidates (status, location_country, years_of_experience);
CREATE INDEX IF NOT EXISTS idx_candidates_email ON candidates (email);
CREATE INDEX IF NOT EXISTS idx_candidates_user_id ON candidates (user_id);
CREATE INDEX IF NOT EXISTS idx_candidates_created_at ON candidates (created_at);

CREATE TABLE IF NOT EXISTS candidate_skills (
    candidate_id UUID NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    skill_id BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    proficiency VARCHAR(20) NOT NULL DEFAULT 'INTERMEDIATE',
    years_used INT,
    PRIMARY KEY (candidate_id, skill_id),
    CONSTRAINT candidate_skills_proficiency_check CHECK (proficiency IN ('BEGINNER', 'INTERMEDIATE', 'EXPERT'))
);

CREATE INDEX IF NOT EXISTS idx_candidate_skills_skill_candidate ON candidate_skills (skill_id, candidate_id);

CREATE TABLE IF NOT EXISTS work_experience (
    id UUID PRIMARY KEY,
    candidate_id UUID NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    company_name VARCHAR(150) NOT NULL,
    job_title VARCHAR(150) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    description TEXT
);

CREATE INDEX IF NOT EXISTS idx_work_exp_candidate_id ON work_experience (candidate_id);
