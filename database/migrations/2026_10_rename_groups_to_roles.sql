USE `koperasi_raya_abadi`;

DELIMITER $$

DROP PROCEDURE IF EXISTS `migrate_groups_to_roles_2026_10` $$

CREATE PROCEDURE `migrate_groups_to_roles_2026_10`()
BEGIN
    -- 1. Jika tabel groups masih ada, migrasikan data sebelum rename
    IF EXISTS (
        SELECT 1 FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'groups'
    ) THEN
        -- Pastikan role Admin dan Pengguna ada
        INSERT IGNORE INTO `groups` (`nama_group`, `deskripsi`)
        VALUES 
            ('Admin', 'Akses administrasi dan pengelolaan data'),
            ('Pengguna', 'Akses pengguna atau anggota koperasi');

        -- Pindahkan user dari Super Admin ke Admin
        SET @id_admin = (SELECT id_group FROM `groups` WHERE nama_group = 'Admin' LIMIT 1);
        SET @id_superadmin = (SELECT id_group FROM `groups` WHERE nama_group = 'Super Admin' LIMIT 1);

        IF @id_superadmin IS NOT NULL AND @id_admin IS NOT NULL THEN
            UPDATE `users` SET id_group = @id_admin WHERE id_group = @id_superadmin;
            DELETE FROM `groups` WHERE id_group = @id_superadmin;
        END IF;

        -- Drop foreign key lama jika ada
        IF EXISTS (
            SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
            WHERE CONSTRAINT_SCHEMA = DATABASE()
              AND TABLE_NAME = 'users'
              AND CONSTRAINT_NAME = 'fk_users_group'
        ) THEN
            ALTER TABLE `users` DROP FOREIGN KEY `fk_users_group`;
        END IF;

        -- Rename tabel groups ke roles
        RENAME TABLE `groups` TO `roles`;
    END IF;

    -- 2. Jika tabel roles sudah ada, sesuaikan kolomnya
    IF EXISTS (
        SELECT 1 FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'roles'
    ) THEN
        -- Rename id_group -> id_role
        IF EXISTS (
            SELECT 1 FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'roles'
              AND COLUMN_NAME = 'id_group'
        ) THEN
            ALTER TABLE `roles` CHANGE COLUMN `id_group` `id_role` int(11) NOT NULL AUTO_INCREMENT;
        END IF;

        -- Rename nama_group -> nama_role
        IF EXISTS (
            SELECT 1 FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'roles'
              AND COLUMN_NAME = 'nama_group'
        ) THEN
            ALTER TABLE `roles` CHANGE COLUMN `nama_group` `nama_role` varchar(50) NOT NULL;
        END IF;

        -- Pastikan Super Admin dihapus dari roles jika masih ada
        SET @id_superadmin_roles = (SELECT id_role FROM `roles` WHERE nama_role = 'Super Admin' LIMIT 1);
        SET @id_admin_roles = (SELECT id_role FROM `roles` WHERE nama_role = 'Admin' LIMIT 1);

        IF @id_superadmin_roles IS NOT NULL AND @id_admin_roles IS NOT NULL THEN
            IF EXISTS (
                SELECT 1 FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'id_group'
            ) THEN
                UPDATE `users` SET id_group = @id_admin_roles WHERE id_group = @id_superadmin_roles;
            ELSEIF EXISTS (
                SELECT 1 FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'id_role'
            ) THEN
                UPDATE `users` SET id_role = @id_admin_roles WHERE id_role = @id_superadmin_roles;
            END IF;
            DELETE FROM `roles` WHERE id_role = @id_superadmin_roles;
        END IF;
    END IF;

    -- 3. Sesuaikan kolom pada tabel users
    IF EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'id_group'
    ) THEN
        ALTER TABLE `users` CHANGE COLUMN `id_group` `id_role` int(11) NOT NULL;
    END IF;

    -- 4. Tambahkan index dan foreign key fk_users_role jika belum ada
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND INDEX_NAME = 'fk_users_role'
    ) THEN
        ALTER TABLE `users` ADD KEY `fk_users_role` (`id_role`);
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND CONSTRAINT_NAME = 'fk_users_role'
    ) THEN
        ALTER TABLE `users`
            ADD CONSTRAINT `fk_users_role`
            FOREIGN KEY (`id_role`) REFERENCES `roles` (`id_role`)
            ON UPDATE CASCADE;
    END IF;
END $$

CALL `migrate_groups_to_roles_2026_10`() $$

DROP PROCEDURE IF EXISTS `migrate_groups_to_roles_2026_10` $$

DELIMITER ;

