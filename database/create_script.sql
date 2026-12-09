-- -----------------------------------------------------
-- Schema ukf_pizzery
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `ukf_pizzery` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ukf_pizzery`;

-- -----------------------------------------------------
-- Table `ukf_pizzery`.`pizza`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`pizza` (
                                                     `id` INT NOT NULL AUTO_INCREMENT,
                                                     `name` VARCHAR(45) NOT NULL,
    `description` VARCHAR(255) NULL,
    `slug` VARCHAR(100) NOT NULL,
    `image_url` VARCHAR(255) NOT NULL,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NULL,
    `deleted_at` DATETIME NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `slug_UNIQUE` (`slug` ASC))
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`ingredient`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`ingredient` (
                                                          `id` INT NOT NULL AUTO_INCREMENT,
                                                          `name` VARCHAR(45) NOT NULL,
    `description` VARCHAR(255) NULL,
    `is_vegan` TINYINT(1) NOT NULL DEFAULT 0,
    `is_spicy` TINYINT(1) NOT NULL DEFAULT 0,
    `is_base` TINYINT(1) NOT NULL DEFAULT 0,
    `is_vegetarian` TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `name_UNIQUE` (`name` ASC))
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`customer`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`customer` (
                                                        `id` INT NOT NULL AUTO_INCREMENT,
                                                        `username` VARCHAR(25) NOT NULL,
    `password_hash` VARCHAR(255) NOT NULL,
    `first_name` VARCHAR(50) NOT NULL,
    `last_name` VARCHAR(50) NOT NULL,
    `email` VARCHAR(100) NOT NULL,
    `birth_date` DATE NULL,
    `role` VARCHAR(25) NOT NULL,
    `city` VARCHAR(25) NULL,
    `address` VARCHAR(255) NULL,
    `phone` VARCHAR(25) NULL,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NULL,
    `hired_on` DATE NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `email_UNIQUE` (`email` ASC),
    UNIQUE INDEX `username_UNIQUE` (`username` ASC))
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`orders`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`orders` (
                                                      `id` INT NOT NULL AUTO_INCREMENT,
                                                      `customer_id` INT NOT NULL,
                                                      `cook_id` INT NULL,
                                                      `courier_id` INT NULL,
                                                      `status` VARCHAR(25) NOT NULL,
    `contact_name` VARCHAR(100) NOT NULL,
    `contact_email` VARCHAR(100) NOT NULL,
    `contact_phone` VARCHAR(20) NOT NULL,
    `delivery_street` VARCHAR(100) NOT NULL,
    `delivery_city` VARCHAR(45) NOT NULL,
    `delivery_postal_code` VARCHAR(10) NOT NULL,
    `total_price` DECIMAL(10,2) NOT NULL,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NULL,
    `accepted_at` DATETIME NULL,
    `picked_up_at` DATETIME NULL,
    `delivered_at` DATETIME NULL,
    `cancelled_at` DATETIME NULL,
    PRIMARY KEY (`id`),
    INDEX `fk_orders_customer1_idx` (`customer_id` ASC),
    INDEX `fk_orders_customer2_idx` (`courier_id` ASC),
    INDEX `fk_orders_customer3_idx` (`cook_id` ASC),
    CONSTRAINT `fk_orders_customer1`
    FOREIGN KEY (`customer_id`)
    REFERENCES `ukf_pizzery`.`customer` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_orders_customer2`
    FOREIGN KEY (`courier_id`)
    REFERENCES `ukf_pizzery`.`customer` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_orders_customer3`
    FOREIGN KEY (`cook_id`)
    REFERENCES `ukf_pizzery`.`customer` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`pizza_ingredient`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`pizza_ingredient` (
                                                                `id` INT NOT NULL AUTO_INCREMENT,
                                                                `pizza_id` INT NOT NULL,
                                                                `ingredient_id` INT NOT NULL,
                                                                PRIMARY KEY (`id`),
    UNIQUE INDEX `pizza_ingredient_UNIQUE` (`pizza_id` ASC, `ingredient_id` ASC),
    INDEX `fk_pizza_has_ingredient_ingredient1_idx` (`ingredient_id` ASC),
    INDEX `fk_pizza_has_ingredient_pizza1_idx` (`pizza_id` ASC),
    CONSTRAINT `fk_pizza_has_ingredient_pizza1`
    FOREIGN KEY (`pizza_id`)
    REFERENCES `ukf_pizzery`.`pizza` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_pizza_has_ingredient_ingredient1`
    FOREIGN KEY (`ingredient_id`)
    REFERENCES `ukf_pizzery`.`ingredient` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`size`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`size` (
                                                    `id` INT NOT NULL AUTO_INCREMENT,
                                                    `name` VARCHAR(25) NOT NULL,
    `diameter_cm` INT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `name_UNIQUE` (`name` ASC))
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`pizza_size`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`pizza_size` (
                                                          `id` INT NOT NULL AUTO_INCREMENT,
                                                          `size_id` INT NOT NULL,
                                                          `pizza_id` INT NOT NULL,
                                                          `active` TINYINT(1) NOT NULL DEFAULT 1,
    `price` DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `pizza_size_UNIQUE` (`pizza_id` ASC, `size_id` ASC),
    INDEX `fk_size_has_pizza_pizza1_idx` (`pizza_id` ASC),
    INDEX `fk_size_has_pizza_size1_idx` (`size_id` ASC),
    CONSTRAINT `fk_size_has_pizza_size1`
    FOREIGN KEY (`size_id`)
    REFERENCES `ukf_pizzery`.`size` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_size_has_pizza_pizza1`
    FOREIGN KEY (`pizza_id`)
    REFERENCES `ukf_pizzery`.`pizza` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`order_pizza`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`order_pizza` (
                                                           `id` INT NOT NULL AUTO_INCREMENT,
                                                           `pizza_size_id` INT NOT NULL,
                                                           `orders_id` INT NOT NULL,
                                                           `pizza_name` VARCHAR(45) NOT NULL,
    `size_name` VARCHAR(25) NOT NULL,
    `unit_price` DECIMAL(10,2) NOT NULL,
    `quantity` INT NOT NULL,
    `created_at` DATETIME NOT NULL,
    PRIMARY KEY (`id`),
    INDEX `fk_order_pizza_pizza_size1_idx` (`pizza_size_id` ASC),
    INDEX `fk_order_pizza_orders1_idx` (`orders_id` ASC),
    CONSTRAINT `fk_order_pizza_pizza_size1`
    FOREIGN KEY (`pizza_size_id`)
    REFERENCES `ukf_pizzery`.`pizza_size` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_order_pizza_orders1`
    FOREIGN KEY (`orders_id`)
    REFERENCES `ukf_pizzery`.`orders` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`cart_item`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`cart_item` (
                                                         `id` INT NOT NULL AUTO_INCREMENT,
                                                         `quantity` INT NOT NULL,
                                                         `customer_id` INT NOT NULL,
                                                         `pizza_size_id` INT NOT NULL,
                                                         PRIMARY KEY (`id`),
    UNIQUE INDEX `customer_pizza_size_UNIQUE` (`customer_id` ASC, `pizza_size_id` ASC),
    INDEX `fk_cart_item_pizza_size1_idx` (`pizza_size_id` ASC),
    CONSTRAINT `fk_cart_item_customer1`
    FOREIGN KEY (`customer_id`)
    REFERENCES `ukf_pizzery`.`customer` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_cart_item_pizza_size1`
    FOREIGN KEY (`pizza_size_id`)
    REFERENCES `ukf_pizzery`.`pizza_size` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`tag`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`tag` (
                                                   `id` INT NOT NULL AUTO_INCREMENT,
                                                   `name` VARCHAR(25) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `name_UNIQUE` (`name` ASC))
    ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `ukf_pizzery`.`pizza_tag`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `ukf_pizzery`.`pizza_tag` (
                                                         `pizza_id` INT NOT NULL,
                                                         `tag_id` INT NOT NULL,
                                                         PRIMARY KEY (`pizza_id`, `tag_id`),
    INDEX `fk_pizza_has_tag_tag1_idx` (`tag_id` ASC),
    INDEX `fk_pizza_has_tag_pizza1_idx` (`pizza_id` ASC),
    CONSTRAINT `fk_pizza_has_tag_pizza1`
    FOREIGN KEY (`pizza_id`)
    REFERENCES `ukf_pizzery`.`pizza` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_pizza_has_tag_tag1`
    FOREIGN KEY (`tag_id`)
    REFERENCES `ukf_pizzery`.`tag` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;