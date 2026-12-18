# Deploy the Swagger explorer on Render

1. Open [Deploy to Render](https://render.com/deploy?repo=https://github.com/Bernar2005/Exam_scheduler) and sign in.
2. Connect the GitHub repository `Bernar2005/Exam_scheduler` if Render asks for access. Review the service and plan before applying the Blueprint.
3. Supply the three secret values in Render's environment settings. Use your Neon connection details from its **Connect** dialog.
   - `DB_URL` is a JDBC URL, for example `jdbc:postgresql://<neon-host>/neondb?sslmode=require`. Do not include the password in this URL.
   - `DB_USERNAME` is the Neon database role.
   - `DB_PASSWORD` is the current password for that role.
4. Apply the Blueprint and wait for the web service to finish building. The existing Neon database must have `src/main/resources/db/schema-postgres.sql` applied.
5. Open the service's public `onrender.com` URL followed by `/api-docs/`. Select **POST /auth/register** to create a student account or **POST /auth/login** to sign in. Use **Try it out** and **Execute**.

The explorer fetches CSRF tokens automatically and keeps the session cookie on the same origin. API writes change real database records. Never commit credentials to GitHub. The free Render plan can sleep when idle.
