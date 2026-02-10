ALTER TABLE pickup_booking
    ALTER COLUMN journey_start_date TYPE TIMESTAMP
        USING journey_start_date::timestamp;