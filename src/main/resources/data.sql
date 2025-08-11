INSERT INTO theatre_management.theatre_partner (
    name, email, phone, organization_name, gst_number, address, city, state, country, pincode
) VALUES (
    'Anand Kumar', 'anand@example.com', '9876543210', 'CineMax', 'GSTIN1234ABC', '123 Street Name', 'Chennai', 'Tamil Nadu', 'India', '600001'
);

INSERT INTO user_management.users (
    full_name, email, phone, password_hash, role, partner_id, is_verified
) VALUES (
    'Anand Kumar', 'anand@example.com', '9876543210', 'hashed_password', 'partner', 1, true
);