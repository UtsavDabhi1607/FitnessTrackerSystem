-- Sample data for Fitness Tracker System
-- This script inserts sample data for testing and demonstration

-- Insert sample users
INSERT INTO users (username, email, password, first_name, last_name, age, gender, height, weight, fitness_level, role) VALUES
('admin', 'admin@fitnesstracker.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'Admin', 'User', 30, 'MALE', 180.0, 75.0, 'ADVANCED', 'ADMIN'),
('trainer1', 'trainer@fitnesstracker.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'John', 'Trainer', 28, 'MALE', 175.0, 80.0, 'EXPERT', 'TRAINER'),
('user1', 'user1@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'Alice', 'Johnson', 25, 'FEMALE', 165.0, 60.0, 'BEGINNER', 'USER'),
('user2', 'user2@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'Bob', 'Smith', 32, 'MALE', 180.0, 85.0, 'INTERMEDIATE', 'USER'),
('user3', 'user3@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'Carol', 'Davis', 29, 'FEMALE', 170.0, 65.0, 'ADVANCED', 'USER');

-- Insert sample workout plans
INSERT INTO workout_plans (plan_name, description, user_id, difficulty_level, duration_weeks, sessions_per_week, session_duration_minutes, plan_type, is_active) VALUES
('Beginner Strength Training', 'A comprehensive 12-week strength training program designed for beginners', 3, 'BEGINNER', 12, 3, 60, 'STRENGTH_TRAINING', true),
('Intermediate Cardio Program', 'An 8-week cardio program for intermediate fitness enthusiasts', 4, 'INTERMEDIATE', 8, 4, 45, 'CARDIO', true),
('Advanced Weight Loss Plan', 'A 16-week intensive weight loss program for advanced users', 5, 'ADVANCED', 16, 5, 75, 'WEIGHT_LOSS', true),
('Flexibility & Yoga', 'A 6-week flexibility and yoga program for all levels', 3, 'BEGINNER', 6, 2, 30, 'FLEXIBILITY', true),
('Mixed Training Program', 'A balanced 10-week program combining strength and cardio', 4, 'INTERMEDIATE', 10, 4, 60, 'MIXED', true);

-- Insert sample activity logs
INSERT INTO activity_logs (user_id, workout_plan_id, activity_name, notes, activity_date, start_time, end_time, duration_minutes, calories_burned, activity_type, intensity_level, distance_km) VALUES
(3, 1, 'Morning Workout', 'Great session today!', '2024-01-15', '07:00:00', '08:00:00', 60, 300, 'WEIGHT_LIFTING', 'MODERATE', NULL),
(3, 1, 'Evening Cardio', 'Treadmill run', '2024-01-15', '18:00:00', '18:30:00', 30, 250, 'RUNNING', 'HIGH', 5.0),
(4, 2, 'Cycling Session', 'Outdoor cycling in the park', '2024-01-16', '08:00:00', '09:00:00', 60, 400, 'CYCLING', 'MODERATE', 15.0),
(4, 2, 'Swimming', 'Pool swimming session', '2024-01-17', '19:00:00', '20:00:00', 60, 500, 'SWIMMING', 'HIGH', NULL),
(5, 3, 'HIIT Workout', 'High-intensity interval training', '2024-01-16', '06:30:00', '07:30:00', 60, 600, 'CARDIO', 'VERY_HIGH', NULL),
(5, 3, 'Weight Training', 'Upper body strength training', '2024-01-17', '17:00:00', '18:00:00', 60, 350, 'WEIGHT_LIFTING', 'HIGH', NULL),
(3, 4, 'Yoga Session', 'Morning yoga for flexibility', '2024-01-18', '07:30:00', '08:00:00', 30, 150, 'YOGA', 'LOW', NULL),
(4, 5, 'Cross Training', 'Mixed cardio and strength', '2024-01-18', '18:30:00', '19:30:00', 60, 450, 'CARDIO', 'MODERATE', NULL);

-- Insert some activity logs without workout plans
INSERT INTO activity_logs (user_id, activity_name, notes, activity_date, start_time, end_time, duration_minutes, calories_burned, activity_type, intensity_level, distance_km) VALUES
(3, 'Morning Walk', 'Casual walk in the neighborhood', '2024-01-19', '08:00:00', '08:30:00', 30, 100, 'WALKING', 'LOW', 2.0),
(4, 'Basketball Game', 'Pickup basketball with friends', '2024-01-19', '16:00:00', '17:30:00', 90, 500, 'SPORTS', 'HIGH', NULL),
(5, 'Hiking', 'Mountain hiking trail', '2024-01-20', '09:00:00', '12:00:00', 180, 800, 'HIKING', 'MODERATE', 8.0);
