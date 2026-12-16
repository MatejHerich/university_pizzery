USE `ukf_pizzery`;

-- 1. Veľkosti pízz
INSERT INTO `size` (`id`, `name`, `diameter_cm`) VALUES
                                                     (1, 'Malá', 28),
                                                     (2, 'Klasik', 32),
                                                     (3, 'Rodinná', 45);

-- 2. Tagy (kategórie na filtrovanie)
INSERT INTO `tag` (`id`, `name`) VALUES
                                     (1, 'Klasika'),
                                     (2, 'Vegetariánska'),
                                     (3, 'Pikantná'),
                                     (4, 'Syrová'),
                                     (5, 'Mäsová'),
                                     (6, 'Morské plody'),
                                     (7, 'Smotanový základ'),
                                     (8, 'Slovenská');

-- 3. Ingrediencie (is_vegan, is_spicy, is_base, is_vegetarian)
INSERT INTO `ingredient` (`id`, `name`, `description`, `is_vegan`, `is_spicy`, `is_base`, `is_vegetarian`) VALUES
                                                                                                               (1,  'Paradajkový základ',  'Domáci základ z lúpaných talianskych paradajok', 1, 0, 1, 1),
                                                                                                               (2,  'Smotanový základ',    'Jemný smotanový základ',                         0, 0, 1, 1),
                                                                                                               (3,  'Syr',                 'Strúhaný polotvrdý syr',                         0, 0, 0, 1),
                                                                                                               (4,  'Mozzarella',          'Čerstvá talianska mozzarella',                   0, 0, 0, 1),
                                                                                                               (5,  'Niva',                'Syr s ušľachtilou modrou plesňou',               0, 0, 0, 1),
                                                                                                               (6,  'Parmezán',            'Zrejúci taliansky tvrdý syr',                    0, 0, 0, 1),
                                                                                                               (7,  'Oregano',             'Aromatické sušené oregano',                      1, 0, 0, 1),
                                                                                                               (8,  'Prosciutto',          'Tenké plátky talianskej sušenej šunky',          0, 0, 0, 0),
                                                                                                               (9,  'Šampiňóny',           'Čerstvé krájané šampiňóny',                      1, 0, 0, 1),
                                                                                                               (10, 'Kukurica',            'Sladká sterilizovaná kukurica',                  1, 0, 0, 1),
                                                                                                               (11, 'Čierne olivy',        'Vykôstkované čierne olivy',                      1, 0, 0, 1),
                                                                                                               (12, 'Čerstvá paradajka',   'Plátky zrelých čerstvých paradajok',             1, 0, 0, 1),
                                                                                                               (13, 'Brokolica',           'Čerstvé ružičky brokolice',                      1, 0, 0, 1),
                                                                                                               (14, 'Slanina',             'Údená oravská slanina',                          0, 0, 0, 0),
                                                                                                               (15, 'Klobása',             'Tradičná jemne pikantná klobása',                0, 1, 0, 0),
                                                                                                               (16, 'Chilli papričky',     'Štipľavé krájané chilli papričky',               1, 1, 0, 1),
                                                                                                               (17, 'Červená fazuľa',      'Sterilizovaná červená fazuľa',                   1, 0, 0, 1),
                                                                                                               (18, 'Zmes morských plodov','Krevety, slávky a kalamáre',                     0, 0, 0, 0),
                                                                                                               (19, 'Šunka',               'Kvalitná bravčová dusená šunka',                 0, 0, 0, 0),
                                                                                                               (20, 'Saláma',              'Jemná trvanlivá saláma',                         0, 0, 0, 0),
                                                                                                               (21, 'Vajce',               'Čerstvé slepačie vajce',                         0, 0, 0, 1),
                                                                                                               (22, 'Čerstvá rukola',      'Svieže lístky mladej rukoly',                    1, 0, 0, 1),
                                                                                                               (23, 'Ananás',              'Sladké kúsky ananásu',                           1, 0, 0, 1),
                                                                                                               (24, 'Cibuľa',              'Čerstvá krájaná červená cibuľa',                 1, 0, 0, 1),
                                                                                                               (25, 'Bryndza',             'Pravá slovenská ovčia bryndza',                  0, 0, 0, 1),
                                                                                                               (26, 'Cesnak',              'Aromatický čerstvý cesnak',                      1, 0, 0, 1);

-- 4. Pizze (10 aktívnych pízz s fotkami z Pizzeria UKF v Nitre)
INSERT INTO `pizza` (`id`, `name`, `description`, `slug`, `image_url`, `created_at`, `updated_at`, `deleted_at`) VALUES
                                                                                                                     (1,  'Pizza Margerita',       'Tradičná talianska klasika s paradajkovým základom, roztečeným syrom a aromatickým oreganom.',                       'pizza-margerita',       '/images/pizza-1.webp',  NOW(), NULL, NULL),
                                                                                                                     (2,  'Pizza Bianco',          'Krémový smotanový základ s mozzarellou, plátkami prosciutta, nivou a oreganom.',                                      'pizza-bianco',          '/images/pizza-2.webp',  NOW(), NULL, NULL),
                                                                                                                     (3,  'Pizza Vegetariana',     'Bohatá bezmäsitá pizza so šampiňónmi, kukuricou, čiernymi olivami, čerstvou paradajkou a brokolicou.',                 'pizza-vegetariana',     '/images/pizza-3.webp',  NOW(), NULL, NULL),
                                                                                                                     (4,  'Pizza Mexicana',        'Výrazne pikantná pizza so slaninou, klobásou, chilli papričkami, kukuricou, čiernymi olivami a červenou fazuľou.',    'pizza-mexicana',        '/images/pizza-4.webp',  NOW(), NULL, NULL),
                                                                                                                     (5,  'Pizza Di Mare',         'Stredomorská špecialita s paradajkovým základom, syrom, zmesou morských plodov a čiernymi olivami.',                  'pizza-di-mare',         '/images/pizza-5.webp',  NOW(), NULL, NULL),
                                                                                                                     (6,  'Pizza Quatro Formaggi', 'Dokonalá kombinácia štyroch druhov syra na paradajkovom základe doplnená oreganom.',                                  'pizza-quatro-formaggi', '/images/pizza-6.webp',  NOW(), NULL, NULL),
                                                                                                                     (7,  'Pizza O Sole Mio',      'Výdatná mäsová pizza so šunkou, salámou, slaninou a zapečeným vajcom.',                                               'pizza-o-sole-mio',      '/images/pizza-7.webp',  NOW(), NULL, NULL),
                                                                                                                     (8,  'Pizza Di Parma',        'Talianska elegancia s tenkými plátkami prosciutta, mozzarellou, čerstvou paradajkou a sviežou rukolou.',              'pizza-di-parma',        '/images/pizza-8.webp',  NOW(), NULL, NULL),
                                                                                                                     (9,  'Pizza Hawai',           'Obľúbená sladko-slaná kombinácia kvalitnej šunky a šťavnatých kúskov ananásu.',                                       'pizza-hawai',           '/images/pizza-9.webp',  NOW(), NULL, NULL),
                                                                                                                     (10, 'Pizza Gazdovská',       'Tradičná slovenská chuť so šunkou, slaninou, šampiňónmi, cibuľou, pravou bryndzou a cesnakom.',                       'pizza-gazdovska',       '/images/pizza-10.webp', NOW(), NULL, NULL);

-- 5. Ceny podľa veľkostí (Malá 28 cm, Klasik 32 cm, Rodinná 45 cm)
INSERT INTO `pizza_size` (`size_id`, `pizza_id`, `active`, `price`) VALUES
                                                                        (1, 1,  1, 6.20), (2, 1,  1, 7.50), (3, 1,  1, 11.50),
                                                                        (1, 2,  1, 7.90), (2, 2,  1, 9.50), (3, 2,  1, 14.50),
                                                                        (1, 3,  1, 7.20), (2, 3,  1, 8.80), (3, 3,  1, 13.40),
                                                                        (1, 4,  1, 8.20), (2, 4,  1, 9.90), (3, 4,  1, 14.90),
                                                                        (1, 5,  1, 8.50), (2, 5,  1, 10.20),(3, 5,  1, 15.50),
                                                                        (1, 6,  1, 7.60), (2, 6,  1, 9.20), (3, 6,  1, 13.90),
                                                                        (1, 7,  1, 7.90), (2, 7,  1, 9.60), (3, 7,  1, 14.60),
                                                                        (1, 8,  1, 8.40), (2, 8,  1, 10.10),(3, 8,  1, 15.20),
                                                                        (1, 9,  1, 7.30), (2, 9,  1, 8.90), (3, 9,  1, 13.50),
                                                                        (1, 10, 1, 8.10), (2, 10, 1, 9.80), (3, 10, 1, 14.80);

-- 6. Zloženie pízz (pizza_ingredient)
INSERT INTO `pizza_ingredient` (`pizza_id`, `ingredient_id`) VALUES
-- 1. Pizza Margerita: paradajkový základ, syr, oregano
(1, 1), (1, 3), (1, 7),
-- 2. Pizza Bianco: smotanový základ, mozzarella, prosciutto, niva, oregano
(2, 2), (2, 4), (2, 8), (2, 5), (2, 7),
-- 3. Pizza Vegetariana: paradajkový základ, syr, šampiňóny, kukurica, čierne olivy, čerstvá paradajka, brokolica, oregano
(3, 1), (3, 3), (3, 9), (3, 10), (3, 11), (3, 12), (3, 13), (3, 7),
-- 4. Pizza Mexicana: paradajkový základ, syr, slanina, klobása, chilli papričky, kukurica, čierne olivy, červená fazuľa, oregano
(4, 1), (4, 3), (4, 14), (4, 15), (4, 16), (4, 10), (4, 11), (4, 17), (4, 7),
-- 5. Pizza Di Mare: paradajkový základ, syr, zmes morských plodov, čierne olivy, oregano
(5, 1), (5, 3), (5, 18), (5, 11), (5, 7),
-- 6. Pizza Quatro Formaggi: paradajkový základ, 4 druhy syra (syr, mozzarella, niva, parmezán), oregano
(6, 1), (6, 3), (6, 4), (6, 5), (6, 6), (6, 7),
-- 7. Pizza O Sole Mio: paradajkový základ, syr, šunka, saláma, slanina, vajce, oregano
(7, 1), (7, 3), (7, 19), (7, 20), (7, 14), (7, 21), (7, 7),
-- 8. Pizza Di Parma: paradajkový základ, syr, prosciutto, čerstvá paradajka, mozzarella, čerstvá rukola, oregano
(8, 1), (8, 3), (8, 8), (8, 12), (8, 4), (8, 22), (8, 7),
-- 9. Pizza Hawai: paradajkový základ, syr, šunka, ananás, oregano
(9, 1), (9, 3), (9, 19), (9, 23), (9, 7),
-- 10. Pizza Gazdovská: paradajkový základ, syr, šunka, slanina, šampiňóny, cibuľa, bryndza, cesnak, oregano
(10, 1), (10, 3), (10, 19), (10, 14), (10, 9), (10, 24), (10, 25), (10, 26), (10, 7);

-- 7. Priradenie tagov (pizza_tag)
INSERT INTO `pizza_tag` (`pizza_id`, `tag_id`) VALUES
                                                   (1, 1), (1, 2),
                                                   (2, 4), (2, 7),
                                                   (3, 2),
                                                   (4, 3), (4, 5),
                                                   (5, 6),
                                                   (6, 2), (6, 4),
                                                   (7, 5),
                                                   (8, 1), (8, 5),
                                                   (9, 1),
                                                   (10, 5), (10, 8);

-- 8. Pridanie demo účtov
SET @demo_hash = (SELECT `password_hash` FROM `customer` ORDER BY `id` ASC LIMIT 1);
INSERT INTO `customer` (`username`, `password_hash`, `first_name`, `last_name`, `email`, `role`, `city`, `address`, `phone`, `created_at`, `hired_on`) VALUES
                                                                                                                                                           ('kuchar',  @demo_hash, 'Peter', 'Kuchár',  'kuchar@ukfpizzeria.sk',  'ROLE_COOK',    'Nitra', 'Trieda A. Hlinku 1', '+421901111111', NOW(), '2025-01-15'),
                                                                                                                                                           ('kurier',  @demo_hash, 'Marek', 'Kuriér',  'kurier@ukfpizzeria.sk',  'ROLE_COURIER', 'Nitra', 'Štefánikova 12',     '+421902222222', NOW(), '2025-02-01'),
                                                                                                                                                           ('manazer', @demo_hash, 'Jana',  'Manažér', 'manazer@ukfpizzeria.sk', 'ROLE_MANAGER', 'Nitra', 'Kupecká 5',          '+421903333333', NOW(), '2024-09-01');