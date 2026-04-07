-- Initial categories setup
-- These will only be inserted if they don't exist
INSERT INTO categories (name, color, bg, icon) VALUES ('Food', 'text-orange-500', 'bg-orange-100', 'coffee') ON CONFLICT DO NOTHING;
INSERT INTO categories (name, color, bg, icon) VALUES ('Shopping', 'text-blue-500', 'bg-blue-100', 'shoppingbag') ON CONFLICT DO NOTHING;
INSERT INTO categories (name, color, bg, icon) VALUES ('Travel', 'text-green-500', 'bg-green-100', 'car') ON CONFLICT DO NOTHING;
