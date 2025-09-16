-- PostgreSQL Database Schema for Fitness Tracker System
-- This script creates the database schema for the application

-- Create database (run this manually if needed)
-- CREATE DATABASE fitnesstrackersystem;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    age INTEGER CHECK (age >= 1 AND age <= 120),
    gender VARCHAR(10) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    height DECIMAL(5,2) CHECK (height > 0 AND height <= 300),
    weight DECIMAL(5,2) CHECK (weight > 0 AND weight <= 500),
    fitness_level VARCHAR(20) CHECK (fitness_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN', 'TRAINER')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create workout_plans table
CREATE TABLE IF NOT EXISTS workout_plans (
    id BIGSERIAL PRIMARY KEY,
    plan_name VARCHAR(100) NOT NULL,
    description TEXT,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    difficulty_level VARCHAR(20) NOT NULL CHECK (difficulty_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    duration_weeks INTEGER NOT NULL CHECK (duration_weeks >= 1 AND duration_weeks <= 52),
    sessions_per_week INTEGER NOT NULL CHECK (sessions_per_week >= 1 AND sessions_per_week <= 14),
    session_duration_minutes INTEGER NOT NULL CHECK (session_duration_minutes >= 15 AND session_duration_minutes <= 300),
    plan_type VARCHAR(30) NOT NULL CHECK (plan_type IN ('STRENGTH_TRAINING', 'CARDIO', 'FLEXIBILITY', 'MIXED', 'WEIGHT_LOSS', 'MUSCLE_GAIN', 'ENDURANCE')),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create activity_logs table
CREATE TABLE IF NOT EXISTS activity_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    workout_plan_id BIGINT REFERENCES workout_plans(id) ON DELETE SET NULL,
    activity_name VARCHAR(100) NOT NULL,
    notes TEXT,
    activity_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME,
    duration_minutes INTEGER CHECK (duration_minutes >= 1 AND duration_minutes <= 600),
    calories_burned DECIMAL(8,2) CHECK (calories_burned >= 0 AND calories_burned <= 10000),
    sets INTEGER CHECK (sets >= 0 AND sets <= 100),
    reps INTEGER CHECK (reps >= 0 AND reps <= 1000),
    weight_kg DECIMAL(6,2) CHECK (weight_kg >= 0 AND weight_kg <= 1000),
    distance_km DECIMAL(8,2) CHECK (distance_km >= 0 AND distance_km <= 1000),
    activity_type VARCHAR(30) NOT NULL CHECK (activity_type IN ('RUNNING', 'WALKING', 'CYCLING', 'SWIMMING', 'WEIGHT_LIFTING', 'YOGA', 'PILATES', 'CARDIO', 'STRETCHING', 'SPORTS', 'DANCING', 'HIKING', 'CLIMBING', 'OTHER')),
    intensity_level VARCHAR(20) CHECK (intensity_level IN ('LOW', 'MODERATE', 'HIGH', 'VERY_HIGH')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_fitness_level ON users(fitness_level);

CREATE INDEX IF NOT EXISTS idx_workout_plans_user_id ON workout_plans(user_id);
CREATE INDEX IF NOT EXISTS idx_workout_plans_difficulty ON workout_plans(difficulty_level);
CREATE INDEX IF NOT EXISTS idx_workout_plans_type ON workout_plans(plan_type);
CREATE INDEX IF NOT EXISTS idx_workout_plans_active ON workout_plans(is_active);

CREATE INDEX IF NOT EXISTS idx_activity_logs_user_id ON activity_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_activity_logs_workout_plan_id ON activity_logs(workout_plan_id);
CREATE INDEX IF NOT EXISTS idx_activity_logs_activity_date ON activity_logs(activity_date);
CREATE INDEX IF NOT EXISTS idx_activity_logs_activity_type ON activity_logs(activity_type);
CREATE INDEX IF NOT EXISTS idx_activity_logs_intensity ON activity_logs(intensity_level);

-- Create triggers for updated_at timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_workout_plans_updated_at BEFORE UPDATE ON workout_plans
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_activity_logs_updated_at BEFORE UPDATE ON activity_logs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
