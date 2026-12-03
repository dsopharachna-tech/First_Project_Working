CREATE TABLE IF NOT EXISTS leave_requests (
    id            BIGSERIAL PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    leave_type    VARCHAR(30)  NOT NULL, -- ANNUAL, SICK, PERSONAL
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    reason        VARCHAR(500) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO leave_requests (employee_name, leave_type, start_date, end_date, reason, status)
VALUES
    ('Alice Johnson', 'ANNUAL', '2026-12-10', '2026-12-12', 'Family year-end trip', 'PENDING'),
    ('Bob Smith', 'SICK', '2026-12-02', '2026-12-03', 'Flu recovery', 'APPROVED'),
    ('Charlie Lee', 'PERSONAL', '2026-12-15', '2026-12-15', 'Bank and passport appointment', 'PENDING'),
    ('Diana Patel', 'ANNUAL', '2026-12-20', '2026-12-24', 'Holiday travel', 'REJECTED'),
    ('Evan Kim', 'SICK', '2026-12-04', '2026-12-04', 'Dental checkup', 'APPROVED');
