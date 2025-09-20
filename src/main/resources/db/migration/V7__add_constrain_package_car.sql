ALTER TABLE car_type ADD CONSTRAINT uq_car_type UNIQUE (car_type, car_name);

ALTER TABLE destination ADD CONSTRAINT uq_destination UNIQUE (name, state);