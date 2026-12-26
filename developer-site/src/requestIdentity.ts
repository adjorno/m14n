import { createApiIdentityPlugin, type ZudokuPlugin } from "zudoku/plugins";
import { nameClient } from "./accessTokens";

const STORAGE_KEY = "m14n-access-token";

export const REQUEST_IDENTITY = "me";

// Only this browser tab keeps the token, and only until it is closed or the developer signs out.
export const rememberAccessToken = (token: string) => sessionStorage.setItem(STORAGE_KEY, token);
export const forgetAccessToken = () => sessionStorage.removeItem(STORAGE_KEY);

export const requestIdentityPlugins: ZudokuPlugin[] = [
  createApiIdentityPlugin({
    getIdentities: async (context) => {
      const token = sessionStorage.getItem(STORAGE_KEY);
      if (!token) {
        return [{ id: REQUEST_IDENTITY, label: "Your sign-in", authorizeRequest: (it) => context.signRequest(nameClient(it)) }];
      }
      return [
        {
          id: REQUEST_IDENTITY,
          label: "Your access token",
          authorizationFields: { headers: ["Authorization"] },
          authorizeRequest: (request) => {
            request.headers.set("Authorization", `Bearer ${token}`);
            return nameClient(request);
          },
        },
      ];
    },
  }),
  {
    events: {
      auth: ({ next }) => {
        if (!next.isAuthenticated && !next.isPending) forgetAccessToken();
      },
    },
  },
];
