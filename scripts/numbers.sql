-- Read by numbers.mjs. Returns only totals, never a single person.
SELECT json_build_object(
    'newSignedIn', count(*) FILTER (WHERE kind = 'signed-in' AND NOT own AND created_at > now() - :'period'::interval),
    'newSignedInBefore', count(*) FILTER (WHERE kind = 'signed-in' AND NOT own AND created_at > now() - 2 * :'period'::interval AND created_at <= now() - :'period'::interval),
    'allSignedIn', count(*) FILTER (WHERE kind = 'signed-in' AND NOT own),
    'activeSignedIn', count(*) FILTER (WHERE kind = 'signed-in' AND NOT own AND last_login_at > now() - :'period'::interval),
    'newAnonymous', count(*) FILTER (WHERE kind = 'anonymous' AND created_at > now() - :'period'::interval),
    'newAnonymousBefore', count(*) FILTER (WHERE kind = 'anonymous' AND created_at > now() - 2 * :'period'::interval AND created_at <= now() - :'period'::interval),
    'allAnonymous', count(*) FILTER (WHERE kind = 'anonymous'),
    'activeAnonymous', count(*) FILTER (WHERE kind = 'anonymous' AND last_login_at > now() - :'period'::interval),
    'newDevelopers', count(*) FILTER (WHERE kind = 'developer' AND NOT own AND created_at > now() - :'period'::interval),
    'newDevelopersBefore', count(*) FILTER (WHERE kind = 'developer' AND NOT own AND created_at > now() - 2 * :'period'::interval AND created_at <= now() - :'period'::interval),
    'allDevelopers', count(*) FILTER (WHERE kind = 'developer' AND NOT own),
    'newTokens', count(*) FILTER (WHERE kind = 'token' AND NOT own AND created_at > now() - :'period'::interval),
    'newTokensBefore', count(*) FILTER (WHERE kind = 'token' AND NOT own AND created_at > now() - 2 * :'period'::interval AND created_at <= now() - :'period'::interval),
    'allTokens', count(*) FILTER (WHERE kind = 'token' AND NOT own),
    'ownAccounts', count(*) FILTER (WHERE kind = 'signed-in' AND own),
    'ownDevelopers', count(*) FILTER (WHERE kind = 'developer' AND own),
    'ownTokens', count(*) FILTER (WHERE kind = 'token' AND own)
)
FROM (
    WITH own_accounts AS (
        SELECT firebase_uid FROM users.profiles WHERE lower(email) = ANY (string_to_array(:'own_emails', ','))
    )
    SELECT CASE WHEN is_anonymous THEN 'anonymous' ELSE 'signed-in' END AS kind,
        firebase_uid IN (SELECT firebase_uid FROM own_accounts) AS own, created_at::timestamptz, last_login_at::timestamptz
    FROM users.profiles
    UNION ALL
    SELECT 'developer', firebase_uid IN (SELECT firebase_uid FROM own_accounts), created_at, NULL FROM users.developers
    UNION ALL
    SELECT 'token', firebase_uid IN (SELECT firebase_uid FROM own_accounts), created_at, NULL FROM users.access_tokens
) AS entries;
