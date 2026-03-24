-- Smart Community Problem Solver Database Schema
-- Generated for MySQL

-- Drop existing tables if they exist (in reverse order of dependencies)
DROP TABLE IF EXISTS user_badges;
DROP TABLE IF EXISTS volunteer_profile_skills;
DROP TABLE IF EXISTS problem_assignments;
DROP TABLE IF EXISTS problems;
DROP TABLE IF EXISTS volunteer_profiles;
DROP TABLE IF EXISTS volunteer_skills;
DROP TABLE IF EXISTS problem_categories;
DROP TABLE IF EXISTS badges;
DROP TABLE IF EXISTS users;

-- Create users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(50) NOT NULL DEFAULT 'COMMUNITY_MEMBER',
    profile_photo_url VARCHAR(500),
    address VARCHAR(500),
    latitude DECIMAL(10,8),
    longitude DECIMAL(11,8),
    points INT NOT NULL DEFAULT 0,
    total_problems_reported INT NOT NULL DEFAULT 0,
    total_problems_solved INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_points (points)
);

-- Create problem_categories table
CREATE TABLE problem_categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    icon_url VARCHAR(300),
    color_code VARCHAR(7),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create badges table
CREATE TABLE badges (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    icon_url VARCHAR(300),
    criteria_type VARCHAR(50) NOT NULL,
    criteria_value INT,
    points_reward INT DEFAULT 100,
    color_code VARCHAR(7),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create volunteer_skills table
CREATE TABLE volunteer_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create problems table
CREATE TABLE problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reported_by_id BIGINT NOT NULL,
    category_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description LONGTEXT,
    severity VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(50) NOT NULL DEFAULT 'REPORTED',
    photo_url VARCHAR(500),
    address VARCHAR(500) NOT NULL,
    latitude DECIMAL(10,8) NOT NULL,
    longitude DECIMAL(11,8) NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    rejection_reason VARCHAR(500),
    FOREIGN KEY (reported_by_id) REFERENCES users(id),
    FOREIGN KEY (category_id) REFERENCES problem_categories(id),
    INDEX idx_status (status),
    INDEX idx_reported_by (reported_by_id),
    INDEX idx_severity (severity),
    INDEX idx_category (category_id),
    INDEX idx_location (latitude, longitude),
    INDEX idx_created_at (created_at)
);

-- Create volunteer_profiles table
CREATE TABLE volunteer_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    bio VARCHAR(500),
    years_experience INT DEFAULT 0,
    availability_status VARCHAR(20) DEFAULT 'AVAILABLE',
    avg_rating DECIMAL(3,2) DEFAULT 0.00,
    total_completed INT DEFAULT 0,
    total_ratings INT DEFAULT 0,
    max_assignments INT DEFAULT 3,
    current_assignments INT DEFAULT 0,
    verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Create volunteer_profile_skills join table
CREATE TABLE volunteer_profile_skills (
    volunteer_id BIGINT NOT NULL,
    skill_id INT NOT NULL,
    PRIMARY KEY (volunteer_id, skill_id),
    FOREIGN KEY (volunteer_id) REFERENCES volunteer_profiles(id),
    FOREIGN KEY (skill_id) REFERENCES volunteer_skills(id)
);

-- Create problem_assignments table
CREATE TABLE problem_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    problem_id BIGINT NOT NULL UNIQUE,
    volunteer_id BIGINT NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    completion_photo_url VARCHAR(500),
    completion_notes LONGTEXT,
    match_score DECIMAL(5,2) DEFAULT 0.00,
    FOREIGN KEY (problem_id) REFERENCES problems(id),
    FOREIGN KEY (volunteer_id) REFERENCES volunteer_profiles(id)
);

-- Create user_badges join table
CREATE TABLE user_badges (
    user_id BIGINT NOT NULL,
    badge_id INT NOT NULL,
    PRIMARY KEY (user_id, badge_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (badge_id) REFERENCES badges(id)
);

-- Insert default problem categories
INSERT INTO problem_categories (name, description, icon_url, color_code) VALUES
('Roads & Infrastructure', 'Potholes, broken sidewalks, street lights', '/icons/roads.png', '#FF6B6B'),
('Water & Sanitation', 'Leaks, blocked drains, water quality issues', '/icons/water.png', '#4ECDC4'),
('Waste Management', 'Illegal dumping, overflowing bins, collection issues', '/icons/waste.png', '#45B7D1'),
('Public Safety', 'Broken street lights, unsafe areas, traffic hazards', '/icons/safety.png', '#FFA07A'),
('Environment', 'Pollution, illegal construction, tree issues', '/icons/environment.png', '#98D8C8'),
('Public Services', 'Power outages, communication issues, facility problems', '/icons/services.png', '#F7DC6F'),
('Other', 'Miscellaneous community problems', '/icons/other.png', '#BB8FCE');

-- Insert default badges
INSERT INTO badges (name, description, criteria_type, criteria_value, points_reward, color_code) VALUES
('First Reporter', 'Reported your first problem', 'PROBLEMS_REPORTED', 1, 50, '#FFD700'),
('Problem Solver', 'Helped solve your first problem', 'PROBLEMS_SOLVED', 1, 100, '#C0392B'),
('Community Helper', 'Reported 10 problems', 'PROBLEMS_REPORTED', 10, 200, '#27AE60'),
('Volunteer Star', 'Solved 25 problems', 'PROBLEMS_SOLVED', 25, 500, '#8E44AD'),
('Top Contributor', 'Earned 1000 points', 'RATING', 1000, 1000, '#E67E22');

-- Insert default volunteer skills
INSERT INTO volunteer_skills (name, description) VALUES
('Plumbing', 'Water pipe repairs and maintenance'),
('Electrical', 'Electrical repairs and installations'),
('Carpentry', 'Woodworking and structural repairs'),
('Painting', 'Interior and exterior painting'),
('Cleaning', 'General cleaning and sanitation'),
('Gardening', 'Landscaping and plant maintenance'),
('Welding', 'Metal work and fabrication'),
('Masonry', 'Brick and concrete work'),
('IT Support', 'Computer and network troubleshooting'),
('General Maintenance', 'Various repair and maintenance tasks');