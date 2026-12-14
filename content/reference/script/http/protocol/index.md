---
title: HTTP Protocol
seotitle: Gatling HTTP protocol reference - protocol configuration
description: How to configure Gatling HTTP behavior such as baseUrl, common HTTP headers, common HTTP checks and connection pool sharing.
lead: Learn about connection, redirect, caching, resource infering and dns resolution
date: 2021-04-20T18:30:56+02:00
aliases:
  - /reference/script/protocols/http/protocol/
---

HTTP is the main protocol Gatling targets, so that's where we place most of our effort.

Gatling HTTP allows you to load test web applications, web services or websites.
It supports HTTP and HTTPS with almost every existing feature of common browsers such as caching, cookies, redirect, etc.

However, Gatling **is not a browser**: it won't run JavaScript, won't apply CSS styles and trigger CSS background-images download, won't react to UI events, etc.
Gatling works at the HTTP protocol level.

## Bootstrapping

Use the `http` object in order to create an HTTP protocol.

As every protocol in Gatling, the HTTP protocol can be configured for a scenario.
This is done thanks to the following statements:

{{< include-code "bootstrapping" >}}

## HTTP engine

#### `warmUp`

The Java/NIO engine start up introduces an overhead on the first request to be executed.
In order to compensate this effect, Gatling automatically performs a request to https://gatling.io.

{{< include-code "warmUp" >}}

#### `maxConnectionsPerHost`

In order to mimic real web browser, Gatling can run multiple concurrent connections **per virtual user** when fetching resources on the same hosts over HTTP/1.1.
By default, Gatling caps the number of concurrent connections per remote host per virtual user to 6, which makes sense for modern browsers.
You can change this number with `maxConnectionsPerHost(max: Int)`.

{{< alert warning >}}
This feature only makes sense when fetching concurrent `resources` over HTTP/1.1 with per virtual user connection pools.
It doesn't make sense when using HTTP/2 or when using `.shareConnections`.
{{< /alert >}}

{{< include-code "maxConnectionsPerHost" >}}

#### `shareConnections`

The default behavior is that every virtual user has its own connection pool and its own SSLContext.
This behavior meets your needs when you want to simulate internet traffic where each virtual user simulates a web browser.

Instead, if you want to simulate server to server traffic where the actual client has a long-lived connection pool, you want to have the virtual users share a single global connection pool.

{{< include-code "shareConnections" >}}

#### `enableHttp2`

HTTP/2 support can be enabled with the `.enableHttp2` option.

{{< include-code "enableHttp2" >}}

{{< alert warning >}}
HTTP/2 Push is not supported.
{{< /alert >}}

When HTTP/2 is enabled, Gatling will try to connect to your remotes using HTTP/2 through the ALPN protocol.
If your remote supports HTTP/2, Gatling will use the protocol, and fall back to HTTP/1 otherwise. There is no specific code to add in the middle of your requests.

Next time you use that remote with the same user, if Gatling knows that your remote doesn't support HTTP/2, it won't try again and therefore won't use ALPN.

One of the main purpose of HTTP/2 is to support multiplexing. This means that on a single connection, you are able to send multiple requests, without waiting for the responses,
and receive these responses in whatever order.
It means that, using HTTP/2, browsers and Gatling won't open additional connections to the same remote for a given virtual user (assuming you don't enable `shareConnections`) once they know that the remote is using HTTP/2.
The first time Gatling encounters a remote, the connections will be opened like in HTTP/1 mode if there are multiple requests (for example in a `resources` statement).
If the remote is using HTTP/1, these connections will be used if needed. If it is using HTTP/2, a single connection will be maintained, and the other ones will reach idle timeout and be closed.

You can configure which remotes support HTTP/2 or not.
It means that if you are setting a remote to true (it supports HTTP/2), additional connections won't be created the first time the remote is encountered in the simulation.
If you are setting a remote to false (it doesn't support HTTP/2), ALPN won't be used, and additional connections will be created.

This option is useful to simulate users that already went to your website, and whose browsers already cached the fact that your website is using HTTP/2 or HTTP/1.

{{< include-code "http2PriorKnowledge" >}}

{{< alert warning >}}
If you configure a remote in prior knowledge and set it to true, but that the ALPN ends in the remote only supporting HTTP/1, the request will crash.

Use this option only if you are sure about your remote configuration.
{{< /alert >}}

When you send HTTPS requests through a [proxy]({{< ref "#proxy" >}}), Gatling tunnels the connection through the proxy and negotiates HTTP/2 with the remote through ALPN, like with a direct connection.
The proxy only relays the bytes, and the `CONNECT` request to the proxy itself still uses HTTP/1.1.

By default, Gatling only uses HTTP/2 over TLS.
To load test a server that speaks HTTP/2 without TLS (h2c), such as a gRPC server or an internal API behind a TLS-terminating load balancer, set its `http://` remote to `true` in `http2PriorKnowledge`.
Gatling then sends the HTTP/2 connection preface right away, as defined by [RFC 9113 prior knowledge](https://www.rfc-editor.org/rfc/rfc9113.html#section-3.3).
Without prior knowledge, `http://` requests keep using HTTP/1.1.

Remotes in `http2PriorKnowledge` are hostnames or `hostname:port` pairs, where the port defaults to 443.
Specify the port for `http://` remotes, for example `localhost:8080`:

{{< include-code "http2PriorKnowledge-h2c" >}}

If the server closes the connection before confirming it speaks HTTP/2, the requests fail with an explicit error.
Gatling doesn't use h2c for requests sent through a proxy.

{{< alert info >}}
HTTP/2 through proxies and h2c are available since Gatling 3.16.1 and the JavaScript and TypeScript SDK 3.16.101.
{{< /alert >}}

#### `http2StreamWindowSize` and `http2ConnectionWindowSize`

HTTP/2 flow control caps how many bytes the server can send before the client acknowledges them.
Gatling advertises the same flow-control windows as Chrome:

| Option | Applies to | Default | Constraint |
| --- | --- | --- | --- |
| `http2StreamWindowSize(bytes)` | Each stream | 6MB | Must be strictly positive |
| `http2ConnectionWindowSize(bytes)` | All the streams of a connection | 15MB | Can't be lower than 65,535 bytes, the window every HTTP/2 connection starts with |

Tune these windows, for example, to mimic a client with smaller buffers:

{{< include-code "http2WindowSize" >}}

{{< alert info >}}
These options are available since Gatling 3.16.1 and the JavaScript and TypeScript SDK 3.16.101.
{{< /alert >}}

#### `JDK Blocking Resolver (default)`

By default, Gatling uses Java's DNS name resolution. This cache has a TTL of 30s by default on OpenJDK and doesn't honor the DNS records' own TTL.
You can control the TTL with:
* the now deprecated `sun.net.inetaddr.ttl` System property: `-Dsun.net.inetaddr.ttl=N` where `N` is a number of seconds
* the now recommended `networkaddress.cache.ttl` Security property, see [reference here](https://docs.oracle.com/en/java/javase/17/docs/api/system-properties.html).

If you're using the Java DNS name resolution and have multiple IP (multiple DNS records) for a given hostname, Gatling will automatically shuffle them
to emulate DNS round-robin.

#### `asyncNameResolution`

You can use Gatling's own async DNS resolver instead, with `.asyncNameResolution()`.

{{< include-code "dns-async" >}}

#### `hostNameAliases`

You can of course define hostname aliases at the OS level in the `/etc/hosts` file.

But you can use pass aliases programmatically.

{{< include-code "hostNameAliases" >}}

#### `localAddress`

It's possible to have multiple IP addresses for your load generators, typically using [IP-aliasing or `iproute2`](https://www.kernel.org/doc/html/v5.8/networking/alias.html).

In this case, you can bind the sockets from specific local addresses instead of the default one:

{{< include-code "localAddress" >}}

Note that when setting multiple addresses, each virtual user is assigned to one single local address once and for all in a round-robin fashion.

{{< alert warning >}}
Some tools have been misnaming this feature as IP spoofing. This is plain wrong. [IP spoofing](https://www.cloudflare.com/en-gb/learning/ddos/glossary/ip-spoofing/) is a way to generate malicious traffic, which is something Gatling will never do. Anyway, if by "IP spoofing" you mean "having the load generator use multiple source IP addresses", this is the feature you're looking for.
{{< /alert >}}

#### `perUserKeyManagerFactory`

By default, Gatling uses the KeyManagerFactory configuration defined in `gatling.conf`, or if undefined, falls back to the JVM's default one.

Then, it's possible to have per virtual user KeyManagerFactories, typically if you want them to use different sets of keys.

{{< include-code "perUserKeyManagerFactory" >}}

This function's input is the virtual user's id (if you need it to generate some file's name) and returns a [javax.net.ssl.KeyManagerFactory](https://docs.oracle.com/javase/8/docs/api/javax/net/ssl/KeyManagerFactory.html).

If you'd rather not manage one file per virtual user, you can store all your keys in a single PKCS#12 file, with one key entry (alias) per virtual user, and let Gatling do the work.
You can generate such a file with the JDK's `keytool`.
The password is optional.

{{< include-code "perUserKeyManagerFactory-keystore" >}}

Note that:

* The file is located either on the classpath or as an absolute path on the filesystem.
* Key entries are assigned to virtual users in the alphabetical order of their aliases: the virtual user with id 1 gets the first alias, and so on.
* Each key entry is used by one single virtual user. If the file contains fewer key entries than virtual users, the run is stopped.
* On Gatling Enterprise with multiple load generators, aliases are split so that each load generator gets its own distinct subset, hence a key entry is never used by 2 different load generators.

Here is a sample script that uses `openssl` and `keytool` to generate such a keystore:
a self-signed root CA, and a PKCS#12 file with 20 client key entries signed by this CA, with aliases `mykey0001`, `mykey0002`, etc.
Aliases are zero-padded so that their alphabetical order matches their numerical order.

```bash
#!/usr/bin/env bash
# Generates a self-signed root CA, then NB_CERTS client key/certificate pairs signed by this CA,
# and merges the latter into a single PKCS#12 keystore, one alias per client: mykey0001, mykey0002, ...
#
# openssl alone cannot merge several independent key+cert pairs into one PKCS#12
# (it only keeps the last private key found), so each client is first exported
# to its own single-entry file with openssl, then merged into the final keystore
# with `keytool -importkeystore`.
#
# Output (in OUT_DIR):
#   ca-key.pem, ca-cert.pem - the CA, needed to sign client certificates
#                             and to be trusted by the server
#   clients-keystore.p12    - the keystore to pass to perUserKeyManagerFactory
#
# Env overrides: OUT_DIR (default keys), PASSWORD (default changeit),
#                CA_DAYS (default 3650), CLIENT_DAYS (default 730), NB_CERTS (default 20)
set -euo pipefail

OUT_DIR="${OUT_DIR:-keys}"
PASSWORD="${PASSWORD:-changeit}"
CA_DAYS="${CA_DAYS:-3650}"
CLIENT_DAYS="${CLIENT_DAYS:-730}"
NB_CERTS="${NB_CERTS:-20}"

if (( NB_CERTS > 9999 )); then
  echo "NB_CERTS=$NB_CERTS exceeds the mykeyNNNN 4-digit alias format (max 9999)" >&2
  exit 1
fi

mkdir -p "$OUT_DIR"
WORK_DIR="$(mktemp -d)"
trap 'rm -rf "$WORK_DIR"' EXIT

echo "Generating root CA (RSA 2048, $CA_DAYS days) in $OUT_DIR"
openssl genrsa -out "$OUT_DIR/ca-key.pem" 2048
openssl req -x509 -new -nodes -key "$OUT_DIR/ca-key.pem" -sha256 -days "$CA_DAYS" \
  -subj "/O=Gatling Demo/CN=Gatling Demo Root CA" \
  -out "$OUT_DIR/ca-cert.pem"

rm -f "$OUT_DIR/clients-keystore.p12"

echo "Generating $NB_CERTS client certificates (RSA 2048, $CLIENT_DAYS days)"
for i in $(seq 1 "$NB_CERTS"); do
  alias=$(printf "mykey%04d" "$i")

  openssl genrsa -out "$WORK_DIR/${alias}-key.pem" 2048 2>/dev/null
  openssl req -new -key "$WORK_DIR/${alias}-key.pem" \
    -subj "/O=Gatling Demo/CN=${alias}" \
    -out "$WORK_DIR/${alias}.csr"
  openssl x509 -req -in "$WORK_DIR/${alias}.csr" \
    -CA "$OUT_DIR/ca-cert.pem" -CAkey "$OUT_DIR/ca-key.pem" -CAcreateserial \
    -days "$CLIENT_DAYS" -sha256 \
    -out "$WORK_DIR/${alias}-cert.pem"

  openssl pkcs12 -export \
    -inkey "$WORK_DIR/${alias}-key.pem" \
    -in "$WORK_DIR/${alias}-cert.pem" \
    -certfile "$OUT_DIR/ca-cert.pem" \
    -name "$alias" \
    -out "$WORK_DIR/${alias}.p12" \
    -passout "pass:$PASSWORD"

  keytool -importkeystore -noprompt \
    -srckeystore "$WORK_DIR/${alias}.p12" -srcstoretype PKCS12 -srcstorepass "$PASSWORD" \
    -destkeystore "$OUT_DIR/clients-keystore.p12" -deststoretype PKCS12 -deststorepass "$PASSWORD" \
    >/dev/null

  echo "Added $alias ($i/$NB_CERTS)"
done

echo "Done: $OUT_DIR/clients-keystore.p12 ($NB_CERTS entries)"
```

## Request Generation

#### `baseUrl`

As you may have seen in the previous example, you can set a base URL.
This base URL will be prepended to all urls that does not start with `http`, e.g.:

{{< include-code "baseUrl" >}}

#### `baseUrls`

You might want to load test several servers at the same time, to bypass a load-balancer for example.

{{< include-code "baseUrls" >}}

Each virtual user will pick one of the baseUrls from the list once and for all when it starts, based on a round-robin strategy.

#### `disableAutoReferer`

By default, Gatling automatically computes the `Referer` HTTP header from the request history, like a browser, honoring the `Referrer-Policy` response header and, with [`inferHtmlResources`](#inferhtmlresources), the `meta` referrer and `referrerpolicy` attributes of HTML pages.
You can disable this feature.

{{< include-code "disableAutoReferer" >}}

#### `disableCaching`

By default, each virtual user caches responses like Chrome does, following [RFC 9111](https://www.rfc-editor.org/rfc/rfc9111):

* freshness from the `Cache-Control` and `Expires` response headers, or a heuristic freshness based on `Last-Modified` when they're absent
* revalidation with conditional requests, based on `ETag` and `Last-Modified`
* the cache directives and conditional headers you set on the requests, such as `Cache-Control: no-cache` or `If-None-Match`
* invalidation of the cached responses when a request with an unsafe method, such as `POST`, succeeds

You can disable this feature.

{{< include-code "disableCaching" >}}

{{< alert tip >}}
When a response gets cached, checks are disabled.
{{< /alert >}}

#### `disableUrlEncoding`

Url components are supposed to be [urlencoded](http://www.w3schools.com/tags/ref_urlencode.asp).
By default, Gatling will encode them for you.

If you know that your urls are already properly encoded and want to optimize performance, you can disable this feature.

{{< include-code "disableUrlEncoding" >}}

Note that this feature can also be [disabled per request]({{< ref "request#disableurlencoding" >}}).

#### `silentUri`

Request stats are logged and then used to produce reports.
Sometimes, some requests may be important for you for generating load, but you don't actually want to report them.
Typically, reporting all static resources might generate a lot of noise, and yet failed static resources might not be blocking from a user experience perspective.

Gatling provides several means to turn requests silent.
Silent requests won't be reported and won't influence error triggers such as [tryMax]({{< ref "/concepts/scenario#trymax" >}}) and [exitHereIfFailed]({{< ref "/concepts/scenario#exithereiffailed" >}}).
Yet, response times will be accounted for in `group` times.

Some parameters are available here at protocol level, some others are available at request level.

Rules are:
* explicitly turning a given request [silent]({{< ref "request#silent" >}}) or [notSilent]({{< ref "request#silent" >}}) has precedence over everything else
* otherwise, a request is silent if it matches protocol's `silentUri` filter
* otherwise, a request is silent if it's a resource (not a top level request) and protocol's `silentResources` flag has been turned on
* otherwise, a request is not silent

{{< include-code "silentUri" >}}

#### `header`

Gatling lets you define some [HTTP headers](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers) to be set once for all requests.

{{< include-code "headers" >}}

You have also the following built-ins for the more common headers.

{{< include-code "headers-built-ins" >}}

#### `sign`

You can set a function to sign a request once Gatling has built it, just before it's being sent over the wire.
Typically, you would compute an extra HTTP header.

{{< include-code "sign" >}}

We also provide a built-in for OAuth1.

{{< include-code "sign-oauth1" >}}

#### `basicAuth` and `digestAuth` {#authorization}

You can set the authentication methods at protocol level to be applied to all requests.

{{< include-code "authorization" >}}

To send a given request without these credentials, for example a health check or a request that expects a `401`, use [`ignoreProtocolAuth`]({{< ref "request#ignoreprotocolauth" >}}) on that request.

#### `enableCors` {#enablecors}

By default, Gatling doesn't apply [CORS (Cross-Origin Resource Sharing)](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/CORS): it sends every request as is, and always sends and stores cookies.
`enableCors` makes virtual users behave like a browser running `fetch` or `XMLHttpRequest` calls, for the requests carrying an `Origin` header with another origin than the request's, set with `originHeader` or as a plain header:

- requests that aren't [simple](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/CORS#simple_requests), for example a `PUT` or a `POST` with a JSON body, get a preflight `OPTIONS` request first, sent without credentials and reported as `<request name> Preflight`
- a failed preflight fails both the preflight and the request, which Gatling doesn't send
- like Chrome, each virtual user caches the results of the preflights, for the duration of the `Access-Control-Max-Age` response header, 5 seconds by default and 2 hours at most
- Gatling checks every response, redirects included, against the `Access-Control-Allow-Origin` and `Access-Control-Allow-Credentials` headers: when this check fails, the request fails without running its checks nor following redirects
- the [credentials mode](#credentials) decides whether the request sends cookies and HTTP authentication, and whether Gatling stores the cookies of the response

{{< include-code "enableCors" >}}

The HTML resources that [`inferHtmlResources`](#inferhtmlresources) fetches are never CORS requests.
Navigations that carry an `Origin` header, such as cross-origin form submissions, aren't CORS requests either: use [`disableCors`]({{< ref "request#disablecors" >}}) on them.

{{< alert warning >}}
With `enableCors`, cross-origin requests no longer send nor store cookies by default, as the default credentials mode is `same-origin`, like `fetch`.
Use the `include` credentials mode for the requests that a browser sends with `credentials: 'include'` or `withCredentials`.
{{< /alert >}}

#### `credentials` {#credentials}

Defines the credentials mode of the requests, like the `credentials` option of `fetch`:

- `omit`: never send cookies nor HTTP authentication, and never store the cookies of the responses
- `same-origin`, the default: only send and store them for same-origin requests
- `include`: always send and store them

{{< include-code "credentials" >}}

The credentials mode requires [`enableCors`](#enablecors): building a protocol with `credentials` but without `enableCors` fails.
You can override it [per request]({{< ref "request#credentials" >}}).

## Response Handling

#### `disableFollowRedirect`

By default, Gatling automatically follows redirects in case of 301, 302, 303, 307 or 308 response status code.
You can disable this behavior.

{{< include-code "disableFollowRedirect" >}}

To follow redirects on some requests only, for example in a login flow, use [`enableFollowRedirect`]({{< ref "request#enablefollowredirect" >}}) on these requests.

To avoid infinite redirection loops, Gatling sets a limit on the number of redirects.
The default value is 20. You can tune this limit with: `.maxRedirects(int)`

By default, Gatling will change the method to "GET" on 302 to conform to most user agents' behavior.
You can disable this behavior and keep the original method with `.strict302Handling`.

#### `redirectNamingStrategy`

By default, Gatling will generate redirected request names such as "<ORIGINAL_REQUEST_NAME> Redirect <REDIRECT_COUNT>".
You can define your own custom strategy.

The function takes 3 parameters
* `uri` the target Location, of type `io.gatling.http.client.uri.Uri`
* `originalRequestName`
* `redirectCount`

{{< include-code "redirectNamingStrategy" >}}

#### `transformResponse`

You might want to process manually the response.

{{< include-code "transformResponse" >}}

{{< alert tip >}}
For more details see the dedicated section [here]({{< ref "request#transformresponse" >}}).
{{< /alert >}}

#### `check`

You can define checks at the http protocol definition level with: `check(checks: HttpCheck*)`.
They will be applied on all the requests, however you can disable them for given request thanks to the `ignoreProtocolChecks` method.

{{< alert tip >}}
For more details see the dedicated section [here]({{< ref "checks" >}}).
{{< /alert >}}

#### `postCheck`

You can define a function that will be applied on all the requests, on the Session resulting from the checks, after they've been applied.
Throw an exception to make the request fail with the exception's message (in Scala, the function returns a `Validation`: a `Success` wrapping the new Session, or a `Failure`).

{{< include-code "postCheck" >}}

#### `inferHtmlResources`

Gatling can fetch resources in parallel in order to emulate the behavior of a real web browser.

At the protocol level, you can use `inferHtmlResources` methods, so Gatling will automatically parse HTML to find embedded resources and load them asynchronously.

The supported resources are:

* `<script>`
* `<base>`
* `<link>` (stylesheet, icon and prefetch resources)
* `<bgsound>`
* `<frame>`
* `<iframe>`
* `<img>`
* `<input>`
* `<body>`
* `<applet>`
* `<embed>`
* `<object>`
* import directives in HTML and @import CSS rule.

Other resources are not supported: css images, javascript triggered resources, conditional comments, etc.

You can also specify `AllowList` and `DenyList` based on Java Regex patterns to have a more fine grain control on resource fetching.

{{< include-code "inferHtmlResources" >}}

#### `nameInferredHtmlResources`

By default, Gatling will generate resource request names automatically.
You can control this behavior and even define your own custom strategy.

{{< include-code "nameInferredHtmlResources" >}}

{{< alert warning >}}
Naming resource requests with a custom strategy is not supported by the JavaScript SDK. If this functionality is important to you, add a comment to our [public roadmap](https://portal.productboard.com/gatling/1-gatling-roadmap/c/113-javascript-sdk-expansion?&utm_medium=docs&utm_source=callout)
{{< /alert >}}

## Proxy

You can tell Gatling to use a proxy to send the HTTP requests.
You can optionally specify Basic auth credentials.
For HTTP(S) proxies, you can also specify custom CONNECT request headers.

{{< include-code "proxy" >}}

You can also disable the use of proxy for some hosts with `noProxyFor`:

{{< include-code "noProxyFor" >}}

Finally, you can use `proxyProtocolSourceIpV4Address` and `proxyProtocolSourceIpV6Address` to generate fake [PROXY protocol](https://www.haproxy.org/download/1.8/doc/proxy-protocol.txt) headers.

{{< include-code "proxyProtocolSource" >}}
