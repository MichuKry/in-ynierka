-- Modele rolet
INSERT INTO price_list_items (category, name, description, pa39_price, pa43_price, price_type, box_height_mm) VALUES
('modele', 'SN/SR ALU NATYNKOWA', 'Roleta natynkowa aluminiowa', 190.00, 210.00, 'm2', 165),
('modele', 'RONDO', 'Roleta natynkowa z zaokrągloną skrzynką', 200.00, 220.00, 'm2', 180),
('modele', 'SP PODTYNKOWA', 'Roleta podtynkowa do zabudowy', 210.00, 230.00, 'm2', 180);

-- Grupy cenowe kolorów (narzut liczony względem wybranej grupy)
INSERT INTO price_list_items (category, name, description, pa39_price, pa43_price, price_type, color_group) VALUES
('kolory_ceny', 'STANDARD', 'Kolory podstawowe bez dopłaty', 0.00, 0.00, 'szt', 'STANDARD'),
('kolory_ceny', 'OKLEINA', 'Okleina drewnopodobna (+15%, min. 100 zł)', 15.00, 15.00, '%', 'OKLEINA'),
('kolory_ceny', 'NIESTANDARD RAL', 'Lakierowanie indywidualne RAL (+25%, min. 100 zł)', 25.00, 25.00, '%', 'NIESTANDARD RAL');

-- Konkretne kolory przypisane do grup cenowych
INSERT INTO price_list_items (category, name, description, pa39_price, pa43_price, price_type, color_group) VALUES
('kolory', 'Biały (RAL 9016)', 'Kolor standardowy', 0.00, 0.00, 'szt', 'STANDARD'),
('kolory', 'Antracyt (RAL 7016)', 'Kolor standardowy', 0.00, 0.00, 'szt', 'STANDARD'),
('kolory', 'Brąz (RAL 8014)', 'Kolor standardowy', 0.00, 0.00, 'szt', 'STANDARD'),
('kolory', 'Złoty Dąb', 'Okleina drewnopodobna', 15.00, 15.00, '%', 'OKLEINA'),
('kolory', 'Orzech', 'Okleina drewnopodobna', 15.00, 15.00, '%', 'OKLEINA'),
('kolory', 'Dowolny kolor RAL', 'Lakierowanie niestandardowe', 25.00, 25.00, '%', 'NIESTANDARD RAL');

-- Silniki i napędy ręczne
INSERT INTO price_list_items (category, name, description, pa39_price, pa43_price, price_type, torque_nm) VALUES
('silniki', 'Zwijacz ręczny taśmy', 'Napęd ręczny do lekkich rolet', 65.00, 65.00, 'szt', 0),
('silniki', 'Silnik kablowy 6 Nm', 'Do rolet o masie do 6 kg', 160.00, 160.00, 'szt', 6),
('silniki', 'Silnik kablowy 10 Nm', 'Do rolet o masie do 10 kg', 190.00, 190.00, 'szt', 10),
('silniki', 'Silnik kablowy 15 Nm', 'Do rolet o masie do 15 kg', 230.00, 230.00, 'szt', 15),
('silniki', 'Silnik kablowy 20 Nm', 'Do rolet o masie do 20 kg', 280.00, 280.00, 'szt', 20),
('silniki', 'Silnik kablowy 30 Nm', 'Do ciężkich pancerzy powyżej 20 kg', 350.00, 350.00, 'szt', 30);

-- Dopłaty konstrukcyjne
INSERT INTO price_list_items (category, name, description, pa39_price, pa43_price, price_type) VALUES
('doplaty', 'Moskitiera zintegrowana', 'Moskitiera rolowana w skrzynce', 120.00, 120.00, 'm2'),
('doplaty', 'Wieszak blokada', 'Zabezpieczenie przed podniesieniem pancerza', 18.00, 18.00, 'szt'),
('doplaty', 'Zamek baskwilowy', 'Ryglowanie dolnej listwy', 95.00, 95.00, 'szt'),
('doplaty', 'PODZIAŁ ROLET', 'Podział pancerza na osobne sekcje w jednej skrzynce', 0.00, 0.00, 'szt');

-- Automatyka i sterowanie
INSERT INTO price_list_items (category, name, description, pa39_price, pa43_price, price_type) VALUES
('automatyka', 'Przełącznik klawiszowy natynkowy', 'Sterowanie przewodowe', 45.00, 45.00, 'szt'),
('automatyka', 'Pilot 1-kanałowy', 'Sterowanie radiowe pojedynczej rolety', 85.00, 85.00, 'szt'),
('automatyka', 'Pilot 5-kanałowy', 'Sterowanie grupą rolet', 140.00, 140.00, 'szt'),
('automatyka', 'Centrala Smart Home', 'Sterowanie przez aplikację mobilną', 650.00, 650.00, 'szt');

-- Przykładowy klient testowy do weryfikacji lokalnej
INSERT INTO clients (company_name, first_name, last_name, nip, street, postal_code, country, city, phone, email) VALUES
('OknoBud Sp. z o.o.', 'Jan', 'Kowalski', '7790001234', 'ul. Głogowska 120', '60-244', 'Polska', 'Poznań', '+48 600 100 200', 'kontakt@oknobud.example.pl');
