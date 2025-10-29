CREATE TABLE IF NOT EXISTS bookings (
    id UUID PRIMARY KEY,
    property_id UUID NOT NULL,
    start_date TIMESTAMP WITH TIME ZONE NOT NULL,
    end_date TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    canceled_at TIMESTAMP WITH TIME ZONE,
    last_modified_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE,
    guest_details JSON,
    version INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_bookings_property_start_end ON bookings(property_id, start_date, end_date);


CREATE TABLE IF NOT EXISTS booking_blocks (
    id UUID PRIMARY KEY,
    property_id UUID NOT NULL,
    start_date TIMESTAMP WITH TIME ZONE NOT NULL,
    end_date TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_modified_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE,
    version INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_booking_blocks_property_start_end ON booking_blocks(property_id, start_date, end_date);