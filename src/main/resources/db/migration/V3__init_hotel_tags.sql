-- Create hotel_tag table
CREATE TABLE IF NOT EXISTS hotel_tag (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Insert fixed hotel tags
INSERT INTO hotel_tag (name) VALUES
('Backpackers'),
('Couple Friendly'),
('Family Friendly'),
('Senior Citizen Friendly'),
('Solo Traveler Friendly'),
('Group Friendly'),
('Pet Friendly'),
('Child Friendly');