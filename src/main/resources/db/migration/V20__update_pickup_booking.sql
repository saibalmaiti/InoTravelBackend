ALTER TABLE pickup_booking
    ADD COLUMN distance DECIMAL NOT NULL DEFAULT 0.0;
ALTER TABLE pickup_booking
    ADD COLUMN encoded_polyline VARCHAR NOT NULL DEFAULT 'NA';