#!/bin/sh

(
    set -eu

    : "${MYSQL_ROOT_PASSWORD:?Root password is required}"
    : "${MYSQL_APP_PASSWORD:?Application password is required}"
    : "${MYSQL_MIGRATION_PASSWORD:?Migration password is required}"

    # Validate generated hexadecimal passwords
    for password in "$MYSQL_APP_PASSWORD" "$MYSQL_MIGRATION_PASSWORD"; do
        case "$password" in
            *[!0-9a-fA-F]*|'')
                echo "Invalid database password format"
                exit 1
                ;;
        esac

        if [ "${#password}" -lt 32 ]; then
            echo "Database password is too short"
            exit 1
        fi
    done

    MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket --user=root <<SQL
CREATE USER 'resolvehub_app'@'%'
IDENTIFIED BY '${MYSQL_APP_PASSWORD}';

GRANT SELECT, INSERT, UPDATE, DELETE
ON \`resolvehub\\_docker\`.*
TO 'resolvehub_app'@'%';

CREATE USER 'resolvehub_migration'@'%'
IDENTIFIED BY '${MYSQL_MIGRATION_PASSWORD}';

GRANT ALL PRIVILEGES
ON \`resolvehub\\_docker\`.*
TO 'resolvehub_migration'@'%';
SQL

    echo "ResolveHub database users created successfully."
)
