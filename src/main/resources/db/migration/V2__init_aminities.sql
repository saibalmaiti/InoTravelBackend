-- Create amenity table
CREATE TABLE IF NOT EXISTS amenity (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(100) NOT NULL UNIQUE,
                         image_url TEXT
);

-- Insert fixed amenities with empty image_url
INSERT INTO amenity (name, image_url) VALUES
                                          ('On-site Restaurant / Kitchen', ''),
                                          ('Room Service', ''),
                                          ('Power Backup', ''),
                                          ('Parking Facility', ''),
                                          ('Laundry Service', ''),
                                          ('Caretaker on Site', ''),
                                          ('Reception', ''),
                                          ('Luggage Storage', ''),
                                          ('First Aid Kit', ''),
                                          ('CCTV Surveillance', ''),
                                          ('Hot Water', ''),
                                          ('Room Heater', ''),
                                          ('Wi-Fi', ''),
                                          ('Bonfire Facility', ''),
                                          ('Seating Area', ''),
                                          ('Water Purifier', '');
