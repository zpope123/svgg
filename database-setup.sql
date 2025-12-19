-- 1. DROP DATABASE (Hapus database lama)
DROP DATABASE IF EXISTS saving_db;

-- 2. BUAT DATABASE BARU
CREATE DATABASE saving_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 3. GUNAKAN DATABASE
USE saving_db;

-- 4. BUAT TABLE CUSTOMER
CREATE TABLE customer (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          government_id VARCHAR(255) NOT NULL UNIQUE,
                          email VARCHAR(255) NOT NULL UNIQUE,
                          phone VARCHAR(50) NOT NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. BUAT TABLE SAVING
CREATE TABLE saving (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(255) NOT NULL UNIQUE,
                        account_number VARCHAR(50) NOT NULL UNIQUE,
                        balance DOUBLE NOT NULL DEFAULT 0.0,
                        customer_id BIGINT NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. BUAT INDEX (Sudah otomatis untuk UNIQUE, jadi skip yang duplicate)
CREATE INDEX idx_saving_customer_id ON saving(customer_id);

-- 7. INSERT SAMPLE DATA CUSTOMER
INSERT INTO customer (name, government_id, email, phone) VALUES
                                                             ('John Doe', '3201234567890001', 'john.doe@email.com', '081234567890'),
                                                             ('Jane Smith', '3201234567890002', 'jane.smith@email.com', '081234567891'),
                                                             ('Bob Johnson', '3201234567890003', 'bob.johnson@email.com', '081234567892');

-- 8. INSERT SAMPLE DATA SAVING
INSERT INTO saving (name, account_number, balance, customer_id) VALUES
                                                                    ('John Emergency Fund', '1234567890', 5000000.00, 1),
                                                                    ('John Vacation Fund', '1234567891', 3000000.00, 1),
                                                                    ('Jane Education Fund', '1234567892', 10000000.00, 2),
                                                                    ('Bob Retirement Fund', '1234567893', 50000000.00, 3);