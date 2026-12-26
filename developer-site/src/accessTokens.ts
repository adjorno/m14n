import type { useZudoku } from "zudoku/hooks";

const API = "https://api.m14n.com/v1";
const URL = `${API}/access-tokens`;

// The backend counts requests by this name, so that the statistics show what comes from this site.
export const nameClient = (request: Request): Request => {
  request.headers.set("X-M14N-Client", "docs");
  return request;
};

type Context = ReturnType<typeof useZudoku>;

export type AccessToken = { id: string; start: string; scopes: string[]; expiresAt: string };
export type CreatedAccessToken = { token: string; info: AccessToken };
export type Terms = { version: string; accepted: boolean };

const send = async (context: Context, method: string, url = URL): Promise<Response> => {
  const response = await fetch(await context.signRequest(nameClient(new Request(url, { method }))));
  if (!response.ok) throw new Error("That did not work. Please try again in a minute.");
  return response;
};

export const findAccessTokens = async (context: Context): Promise<AccessToken[]> =>
  (await send(context, "GET")).json();

export const createAccessToken = async (context: Context): Promise<CreatedAccessToken> =>
  (await send(context, "POST")).json();

export const deleteAccessToken = async (context: Context, id: string): Promise<void> => {
  await send(context, "DELETE", `${URL}/${id}`);
};

export const findTerms = async (context: Context): Promise<Terms> =>
  (await send(context, "GET", `${API}/terms`)).json();

export const acceptTerms = async (context: Context, version: string): Promise<void> => {
  await send(context, "PUT", `${API}/terms/${version}/acceptance`);
};
