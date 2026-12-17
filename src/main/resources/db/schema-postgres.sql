CREATE TABLE IF NOT EXISTS users (
    user_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('student', 'admin')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subjects (
    subject_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    subject_name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, subject_name)
);

CREATE TABLE IF NOT EXISTS topics (
    topic_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    subject_id INT NOT NULL REFERENCES subjects(subject_id) ON DELETE CASCADE,
    topic_name VARCHAR(160) NOT NULL,
    estimated_time INT NOT NULL CHECK (estimated_time > 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (subject_id, topic_name)
);

CREATE TABLE IF NOT EXISTS sessions (
    session_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topic_id INT NOT NULL REFERENCES topics(topic_id) ON DELETE CASCADE,
    scheduled_date DATE NOT NULL,
    scheduled_time TIME NOT NULL,
    duration INT NOT NULL CHECK (duration > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'planned' CHECK (status IN ('planned', 'completed')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS progress (
    progress_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    subject_id INT NOT NULL REFERENCES subjects(subject_id) ON DELETE CASCADE,
    completion_percentage NUMERIC(5,2) NOT NULL DEFAULT 0.00,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, subject_id)
);

CREATE INDEX IF NOT EXISTS idx_subject_user ON subjects(user_id);
CREATE INDEX IF NOT EXISTS idx_topic_subject ON topics(subject_id);
CREATE INDEX IF NOT EXISTS idx_session_topic ON sessions(topic_id);
CREATE INDEX IF NOT EXISTS idx_session_date ON sessions(scheduled_date, status);

-- Optional seed admin user (password must be replaced with a real PBKDF2 hash from the app).
-- INSERT INTO users(name, email, password, role) VALUES ('Admin', 'admin@example.com', '<HASH>', 'admin');
