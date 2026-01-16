-- =============================================
-- POS System Database Initialization Script
-- Moroccan Products and Sample Data
-- =============================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

USE ventes;

-- =============================================
-- Table: users
-- =============================================

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- Table: categories
-- =============================================
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    description TEXT
);

-- =============================================
-- Table: clients
-- =============================================
CREATE TABLE IF NOT EXISTS clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100),
    telephone VARCHAR(20),
    email VARCHAR(100),
    adresse TEXT,
    ville VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- Table: produits
-- =============================================
CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code_barre VARCHAR(50) NOT NULL UNIQUE,
    designation VARCHAR(100) NOT NULL,
    prix_achat DECIMAL(10, 2) NOT NULL DEFAULT 0,
    prix_vente DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    id_categorie INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_categorie) REFERENCES categories(id) ON DELETE SET NULL
);

-- =============================================
-- Table: ventes
-- =============================================
CREATE TABLE IF NOT EXISTS ventes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_vente TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10, 2) NOT NULL DEFAULT 0,
    user_id INT NOT NULL,
    client_id INT,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

Create TABLE IF NOT EXISTS detail_vente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vente_id INT NOT NULL,
    produit_id INT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (vente_id) REFERENCES ventes(id) ON DELETE CASCADE,
    FOREIGN KEY (produit_id) REFERENCES produits(id)
);

Create TABLE IF NOT EXISTS shop_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    shop_name VARCHAR(100) NOT NULL,
    address TEXT,
    phone VARCHAR(20),
    email VARCHAR(100),
    currency VARCHAR(10) DEFAULT 'MAD'
);

-- =============================================
-- Insert Users
-- =============================================

INSERT INTO shop_settings (shop_name, address, phone, email, currency) VALUES
('Benachour SHOP', '5 Rue De La Mer Adriatique, Casablanca', '0661234567', 'contact@benachourshop.ma', 'MAD');

INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'admin'),
('vendeur', 'ven123', 'vendeur'),
('responsable', 'resp123', 'responsable');

-- =============================================
-- Insert Categories (Moroccan Products)
-- =============================================
INSERT INTO categories (nom, description) VALUES
('Épices Marocaines', 'Épices traditionnelles du Maroc'),
('Pâtisseries', 'Gâteaux et pâtisseries marocaines'),
('Huiles', 'Huiles naturelles marocaines'),
('Thé et Infusions', 'Thé vert et infusions traditionnelles'),
('Fruits Secs', 'Dattes, amandes, noix et autres fruits secs'),
('Céréales et Légumineuses', 'Couscous, semoule, lentilles'),
('Conserves', 'Olives, citrons confits et conserves'),
('Artisanat Culinaire', 'Tajines, théières et ustensiles');

-- =============================================
-- Insert Products (Moroccan Products)
-- =============================================
INSERT INTO produits (code_barre, designation, prix_achat, prix_vente, stock, id_categorie) VALUES
-- Épices Marocaines
('EP001', 'Ras El Hanout', 15.00, 25.00, 100, 1),
('EP002', 'Cumin Moulu', 8.00, 15.00, 150, 1),
('EP003', 'Safran Taliouine', 50.00, 80.00, 30, 1),
('EP004', 'Paprika Doux', 6.00, 12.00, 120, 1),
('EP005', 'Cannelle en Bâtons', 10.00, 18.00, 80, 1),
('EP006', 'Gingembre Moulu', 7.00, 14.00, 100, 1),

-- Pâtisseries
('PA001', 'Cornes de Gazelle', 40.00, 65.00, 25, 2),
('PA002', 'Chebakia', 35.00, 55.00, 30, 2),
('PA003', 'Ghriba Bahla', 25.00, 40.00, 40, 2),
('PA004', 'Briouates aux Amandes', 45.00, 70.00, 20, 2),
('PA005', 'Fekkas', 30.00, 50.00, 35, 2),

-- Huiles
('HU001', 'Huile d''Argan Alimentaire', 80.00, 120.00, 40, 3),
('HU002', 'Huile d''Argan Cosmétique', 60.00, 95.00, 50, 3),
('HU003', 'Huile d''Olive Vierge', 45.00, 70.00, 60, 3),
('HU004', 'Amlou', 50.00, 80.00, 35, 3),

-- Thé et Infusions
('TH001', 'Thé Vert Gunpowder', 25.00, 40.00, 100, 4),
('TH002', 'Menthe Séchée', 10.00, 18.00, 80, 4),
('TH003', 'Verveine', 12.00, 22.00, 60, 4),
('TH004', 'Fleur d''Oranger Séchée', 15.00, 28.00, 45, 4),

-- Fruits Secs
('FS001', 'Dattes Medjool', 40.00, 65.00, 50, 5),
('FS002', 'Amandes Grillées', 30.00, 48.00, 70, 5),
('FS003', 'Noix de Cajou', 35.00, 55.00, 55, 5),
('FS004', 'Figues Séchées', 25.00, 42.00, 45, 5),
('FS005', 'Raisins Secs', 15.00, 28.00, 80, 5),

-- Céréales et Légumineuses
('CL001', 'Couscous Fin', 12.00, 22.00, 100, 6),
('CL002', 'Couscous Moyen', 12.00, 22.00, 100, 6),
('CL003', 'Semoule d''Orge (Belboula)', 10.00, 18.00, 60, 6),
('CL004', 'Lentilles Vertes', 8.00, 15.00, 90, 6),
('CL005', 'Pois Chiches', 7.00, 14.00, 85, 6),

-- Conserves
('CO001', 'Olives Vertes Meslalla', 15.00, 28.00, 70, 7),
('CO002', 'Olives Noires', 18.00, 32.00, 65, 7),
('CO003', 'Citrons Confits', 20.00, 35.00, 50, 7),
('CO004', 'Harissa Marocaine', 12.00, 22.00, 80, 7),

-- Artisanat Culinaire
('AR001', 'Tajine en Terre Cuite (Petit)', 60.00, 95.00, 20, 8),
('AR002', 'Tajine en Terre Cuite (Grand)', 90.00, 140.00, 15, 8),
('AR003', 'Théière Marocaine', 70.00, 110.00, 25, 8),
('AR004', 'Verres à Thé (Lot de 6)', 35.00, 55.00, 40, 8),
('AR005', 'Couscoussier', 120.00, 180.00, 12, 8);

-- =============================================
-- Insert Sample Clients
-- =============================================
INSERT INTO clients (nom, prenom, telephone, email) VALUES
('Benjelloun', 'Ahmed', '0661234567', 'ahmed.benjelloun@email.ma'),
('El Fassi', 'Khadija', '0672345678', 'khadija.elfassi@email.ma'),
('Tazi', 'Omar', '0653456789', 'omar.tazi@email.ma'),
('Alaoui', 'Fatima Zahra', '0664567890', 'fz.alaoui@email.ma'),
('Bennani', 'Youssef', '0675678901', 'youssef.bennani@email.ma'),
('Chraibi', 'Salma', '0646789012', 'salma.chraibi@email.ma'),
('Idrissi', 'Hassan', '0687890123', 'hassan.idrissi@email.ma'),
('Lahlou', 'Nadia', '0658901234', 'nadia.lahlou@email.ma');

INSERT INTO ventes (date_vente, total, user_id, client_id) VALUES
(NOW(), 150.00, 2, 1),
(NOW(), 200.00, 3, 2);
INSERT INTO detail_vente (vente_id, produit_id, quantite, prix_unitaire) VALUES
(1, 1, 2, 25.00),
(1, 7, 1, 65.00),
(2, 3, 1, 80.00),
(2, 12, 2, 70.00);

SELECT "Database initialization completed successfully." as status;
