-- Only totals of the last day, never who it was. Our own accounts are left out.
-- A developer is active when they used the API today, and new when they accepted the terms, even without a request.
WITH internal AS (
    SELECT firebase_uid FROM users.profiles
    WHERE lower(email) = ANY (string_to_array(:internal, ','))
        OR lower(firebase_uid) = ANY (string_to_array(:internal, ','))
)
SELECT
    CASE WHEN is_anonymous THEN 'app, not signed in' ELSE 'app, signed in' END AS people,
    count(*) FILTER (WHERE created_at > now() - INTERVAL '1 day') AS new,
    count(*) FILTER (
        WHERE last_login_at > now() - INTERVAL '1 day' AND created_at <= now() - INTERVAL '1 day'
    ) AS returned,
    count(*) FILTER (
        WHERE last_login_at > now() - INTERVAL '1 day' OR created_at > now() - INTERVAL '1 day'
    ) AS active
FROM users.profiles
WHERE firebase_uid NOT IN (SELECT firebase_uid FROM internal)
GROUP BY is_anonymous
UNION ALL
SELECT
    'developers',
    count(*) FILTER (WHERE created_at > now() - INTERVAL '1 day'),
    count(*) FILTER (
        WHERE created_at <= now() - INTERVAL '1 day' AND last_used_on = (now() AT TIME ZONE 'UTC')::date
    ),
    count(*) FILTER (WHERE last_used_on = (now() AT TIME ZONE 'UTC')::date)
FROM users.developers
WHERE firebase_uid NOT IN (SELECT firebase_uid FROM internal)
