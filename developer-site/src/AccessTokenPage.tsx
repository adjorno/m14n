import { Button, ClientOnly, Head, Link } from "zudoku/components";
import { useApiIdentitySelection, useAuth, useCache, useZudoku } from "zudoku/hooks";
import { useMutation, useQuery } from "zudoku/react-query";
import { Secret } from "zudoku/ui/Secret";
import { AcceptTerms } from "./AcceptTerms";
import { acceptTerms, createAccessToken, deleteAccessToken, findAccessTokens, findTerms } from "./accessTokens";
import { forgetAccessToken, rememberAccessToken, REQUEST_IDENTITY } from "./requestIdentity";

const formatDate = (date: string) =>
  new Date(date).toLocaleString("en", { dateStyle: "long", timeStyle: "short" });

const SignIn = () => {
  const { login } = useAuth();
  return (
    <>
      <p>Sign in with Google or GitHub to create an access token. Please use the same one every time.</p>
      <Button onClick={() => login()}>Sign in</Button>
    </>
  );
};

const AccessTokens = () => {
  const context = useZudoku();
  const { selectIdentity } = useApiIdentitySelection();
  const { invalidateCache } = useCache();
  const tokens = useQuery({ queryKey: ["access-tokens"], queryFn: () => findAccessTokens(context) });
  const terms = useQuery({ queryKey: ["terms"], queryFn: () => findTerms(context) });
  const accept = useMutation({
    mutationFn: (version: string) => acceptTerms(context, version),
    onSuccess: () => terms.refetch(),
  });
  const create = useMutation({
    mutationFn: () => createAccessToken(context),
    onSuccess: async ({ token }) => {
      rememberAccessToken(token);
      await invalidateCache("API_IDENTITIES");
      selectIdentity(REQUEST_IDENTITY);
      await tokens.refetch();
    },
  });
  const remove = useMutation({
    mutationFn: (id: string) => deleteAccessToken(context, id),
    onSuccess: async () => {
      forgetAccessToken();
      create.reset();
      await invalidateCache("API_IDENTITIES");
      await tokens.refetch();
    },
  });
  const error = tokens.error ?? terms.error ?? accept.error ?? create.error ?? remove.error;
  const busy = tokens.isFetching || terms.isFetching || accept.isPending || create.isPending || remove.isPending;
  const hasToken = Boolean(tokens.data?.length);
  const newTerms = terms.data?.accepted ? undefined : terms.data?.version;

  return (
    <>
      {error && <p role="alert" className="text-destructive">{error.message}</p>}
      {create.data && (
        <div className="flex flex-col gap-2 rounded-xl border bg-card p-4">
          <p className="font-medium">Copy your access token now. It is shown only once.</p>
          <Secret secret={create.data.token} revealed noReveal />
          <p>Or try it here: open the search, select Test, then Send. Your token is already filled in.</p>
          <Button asChild className="self-start">
            <Link to="/api/search">Try it</Link>
          </Button>
        </div>
      )}
      {tokens.data?.map((token) => (
        <div key={token.id} className="flex flex-wrap items-center justify-between gap-4 rounded-xl border p-4">
          <div>
            <p className="font-mono">{token.start}…</p>
            <p className="text-sm text-muted-foreground">Valid until {formatDate(token.expiresAt)}</p>
          </div>
          <Button variant="outline" disabled={busy} onClick={() => remove.mutate(token.id)}>Delete</Button>
        </div>
      ))}
      {newTerms && <AcceptTerms disabled={busy} onAccept={() => accept.mutate(newTerms)} />}
      {tokens.data && terms.data?.accepted && (
        <div className="flex flex-col items-start gap-2">
          <Button variant={hasToken ? "outline" : "default"} disabled={busy} onClick={() => create.mutate()}>
            {hasToken ? "Replace the access token" : "Create an access token"}
          </Button>
          {hasToken && <p className="text-sm text-muted-foreground">The current one stops working immediately.</p>}
        </div>
      )}
    </>
  );
};

const Content = () => (useAuth().isAuthenticated ? <AccessTokens /> : <SignIn />);

export const AccessTokenPage = () => (
  <div className="flex max-w-2xl flex-col items-start gap-6 py-10 *:max-w-full">
    <Head>
      <title>Access token</title>
    </Head>
    <h1 className="text-3xl font-bold">Access token</h1>
    <p>Every request to the M14N API needs an access token. It is valid for one week.</p>
    <ClientOnly>
      <Content />
    </ClientOnly>
  </div>
);
