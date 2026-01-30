CREATE TABLE pickup_car_details
(
    id           BIGINT           NOT NULL,
    latitude     DOUBLE PRECISION NOT NULL,
    longitude    DOUBLE PRECISION NOT NULL,
    is_available BOOLEAN          NOT NULL,

    CONSTRAINT pk_pickup_car_details PRIMARY KEY (id),

    CONSTRAINT fk_pickup_car_details_car
        FOREIGN KEY (id)
            REFERENCES car_details (id)
            ON DELETE CASCADE
);
ALTER TABLE pickup_booking
    ADD COLUMN car_id BIGINT;
ALTER TABLE pickup_booking
    ADD CONSTRAINT fk_pickup_booking_car
        FOREIGN KEY (car_id)
            REFERENCES pickup_car_details(id);