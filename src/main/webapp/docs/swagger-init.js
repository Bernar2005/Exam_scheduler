window.addEventListener("load", function () {
  const csrfUrl = new URL("../api/v1/auth/csrf", window.location.href);
  SwaggerUIBundle({
    url: new URL("../api-docs/spec.yaml?v=2", window.location.href).href,
    dom_id: "#swagger-ui",
    deepLinking: true,
    withCredentials: true,
    validatorUrl: null,
    presets: [SwaggerUIBundle.presets.apis],
    requestInterceptor: async function (request) {
      const url = new URL(request.url, window.location.href);
      const method = (request.method || "GET").toUpperCase();
      const apiPrefix = new URL("../api/v1/", window.location.href).pathname;
      if (url.origin === window.location.origin && url.pathname.startsWith(apiPrefix) &&
          ["POST", "PUT", "PATCH", "DELETE"].includes(method)) {
        const response = await fetch(csrfUrl, { credentials: "same-origin", cache: "no-store" });
        if (!response.ok) throw new Error("Could not obtain a security token. Please try again.");
        const data = await response.json();
        if (!data.csrfToken) throw new Error("The security token was missing.");
        if (request.headers instanceof Headers) {
          request.headers.set("X-CSRF-Token", data.csrfToken);
        } else {
          const headers = new Headers(request.headers || {});
          headers.set("X-CSRF-Token", data.csrfToken);
          request.headers = Object.fromEntries(headers.entries());
        }
      }
      return request;
    }
  });
});
