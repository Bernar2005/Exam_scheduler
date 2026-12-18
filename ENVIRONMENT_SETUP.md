# Runtime database configuration

The application reads its database connection details from environment variables. Do not add database credentials to source control or to `database.properties`.

Required variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL for the Neon PostgreSQL database |
| `DB_USERNAME` | Database role/user |
| `DB_PASSWORD` | Database password |
| `DB_DRIVER` | JDBC driver class, normally `org.postgresql.Driver` |
| `DB_DIALECT` | Database dialect, `postgresql` for Neon |

These values are configured in the current Windows user environment. Restart Tomcat after changing environment variables so the Java process reads the updated values. `database.properties` contains only non-secret driver/dialect defaults.
