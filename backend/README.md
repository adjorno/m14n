# Backend

The API, the import of new charts and the Telegram bot.

## Run it on your own computer

Run all commands in the main folder of the repository. You need JDK 21, Docker, Git Bash or another Unix shell, and the chart files from [adjorno/billibdata](https://github.com/adjorno/billibdata).

```bash
# 1. Start a database and create the tables
docker run -d --name m14ndb -p 127.0.0.1:5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=m14ndb postgres:17
migrations=backend/src/main/resources/db/migration
cat libraries/m14n-importer/src/main/resources/db/schema.sql $migrations/V{1,2,4,5}__*.sql \
  | docker exec -i m14ndb psql -U postgres -d m14ndb

# 2. Import the charts, takes about 6 minutes
./gradlew :libraries:m14n-importer:import \
  --args="--data-path=/path/to/billibdata/data --db-url=jdbc:postgresql://localhost:5432/m14ndb"

# 3. Start the backend
export SPRING_PROFILES_ACTIVE=production
export DATABASE_URL=jdbc:postgresql://localhost:5432/m14ndb DATABASE_USERNAME=postgres DATABASE_PASSWORD=postgres
export USE_FIREBASE_EMULATOR=true FIREBASE_AUTH_EMULATOR_HOST=localhost:9099
export FIREBASE_PROJECT_ID=local-test FB_WEB_API_KEY=local-test-key
./gradlew :backend:bootJar
java -jar backend/build/libs/M14N-*.jar

# 4. Try it in a second terminal
curl -H "Authorization: Bearer local-test-key" "http://localhost:8080/v1/charts/1?date=1985-07-13"
```

`schema.sql` already contains the migrations 3, 6, 7 and 8. If another PostgreSQL already uses port 5432, stop it first.

While the backend runs, it looks for new charts every 3 hours.
