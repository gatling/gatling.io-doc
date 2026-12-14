/*
 * Copyright 2011-2026 GatlingCorp (https://gatling.io)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.Credentials;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.InputStream;
import java.security.KeyStore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.net.ssl.KeyManagerFactory;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.Proxy;
import static io.gatling.javaapi.http.HttpDsl.http;

class HttpProtocolSampleJava extends Simulation {

  {
//#bootstrapping
HttpProtocolBuilder httpProtocol = http.baseUrl("https://gatling.io");

ScenarioBuilder scn = scenario("Scenario"); // etc...

setUp(scn.injectOpen(atOnceUsers(1)).protocols(httpProtocol));
//#bootstrapping
    }

  {
//#baseUrl
HttpProtocolBuilder httpProtocol = http.baseUrl("https://gatling.io");

ScenarioBuilder scn = scenario("Scenario")
  // will make a request to "https://gatling.io/docs/"
  .exec(
    http("Relative").get("/docs/")
  )
  // will make a request to "https://github.com/gatling/gatling"
  .exec(
    http("Absolute").get("https://github.com/gatling/gatling")
  );

setUp(scn.injectOpen(atOnceUsers(1)).protocols(httpProtocol));
//#baseUrl
  }

  {
//#baseUrls
http.baseUrls(
  "https://gatling.io",
  "https://github.com"
);
//#baseUrls

//#warmUp
// change the warm up URL to https://www.google.com
http.warmUp("https://www.google.com");
// disable warm up
http.disableWarmUp();
//#warmUp

//#maxConnectionsPerHost
http.maxConnectionsPerHost(10);
//#maxConnectionsPerHost

//#shareConnections
http.shareConnections();
//#shareConnections

//#enableHttp2
http.enableHttp2();
//#enableHttp2

//#http2PriorKnowledge
Map<String, Boolean> priorKnowledge = new HashMap<>();
priorKnowledge.put("www.google.com", true);
priorKnowledge.put("gatling.io", false);

http
  .enableHttp2()
  .http2PriorKnowledge(priorKnowledge);
//#http2PriorKnowledge

//#http2PriorKnowledge-h2c
http
  .baseUrl("http://localhost:8080")
  .enableHttp2()
  // clear http:// remote: the port is mandatory
  .http2PriorKnowledge(Map.of("localhost:8080", true));
//#http2PriorKnowledge-h2c

//#http2WindowSize
http
  .enableHttp2()
  // flow-control window of each stream, 6MB by default
  .http2StreamWindowSize(1024 * 1024)
  // flow-control window of each connection, 15MB by default
  .http2ConnectionWindowSize(10 * 1024 * 1024);
//#http2WindowSize

//#dns-async
// use hosts' configured DNS servers on Linux and MacOS
// use Google's DNS servers on Windows
http.asyncNameResolution();

// force DNS servers
http.asyncNameResolution("8.8.8.8");

// instead of having a global DNS resolver
// have each virtual user to have its own (hence own cache, own UDP requests)
// only effective with asyncNameResolution
http
  .asyncNameResolution()
  .perUserNameResolution();
//#dns-async

//#hostNameAliases
http
  .hostNameAliases(Map.of("gatling.io", List.of("192.168.0.1", "192.168.0.2")));
//#hostNameAliases

//#localAddress
http.localAddress("localAddress");

http.localAddresses("localAddress1", "localAddress2");

// automatically discover all bindable local addresses
http.useAllLocalAddresses();

// automatically discover all bindable local addresses
// matching one of the Java Regex patterns
http.useAllLocalAddressesMatching("pattern1", "pattern2");
//#localAddress

//#perUserKeyManagerFactory
// userId is the 0-based incremental id of the virtual user
http.perUserKeyManagerFactory(
  userId -> {
    try {
      KeyStore keyStore = KeyStore.getInstance("PKCS12");
      // P12 files stored under src/test/resources/keys
      try (InputStream is =
        getClass()
        .getClassLoader()
        .getResourceAsStream("keys/pk-" + userId + ".p12")) {
        keyStore.load(is, null);
      }
      KeyManagerFactory kmf =
        KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
      kmf.init(keyStore, null);
      return kmf;
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
});
//#perUserKeyManagerFactory

//#perUserKeyManagerFactory-keystore
// keys/multi-alias.p12 is a PKCS#12 file with one key entry per virtual user
http.perUserKeyManagerFactory("keys/multi-alias.p12", "password");

// no password
http.perUserKeyManagerFactory("keys/multi-alias.p12");
//#perUserKeyManagerFactory-keystore

//#disableAutoReferer
http.disableAutoReferer();
//#disableAutoReferer

//#disableCaching
http.disableCaching();
//#disableCaching

//#disableUrlEncoding
http.disableUrlEncoding();
//#disableUrlEncoding

//#silentUri
// make all requests whose url matches the provided Java Regex pattern silent
http.silentUri("https://myCDN/.*");
// make all resource requests silent
http.silentResources();
//#silentUri

//#headers
http
  // with a static header value
  .header("foo", "bar")
  // with a Gatling EL string header value
  .header("foo", "#{headerValue}")
  // with a function value
  .header("foo", session -> session.getString("headerValue"))
  .headers(Map.of("foo", "bar"));
//#headers

//#headers-built-ins
// all those also accept a Gatling EL string or a function parameter
http
  .acceptHeader("value")
  .acceptCharsetHeader("value")
  .acceptEncodingHeader("value")
  .acceptLanguageHeader("value")
  .authorizationHeader("value")
  .connectionHeader("value")
  .contentTypeHeader("value")
  .doNotTrackHeader("value")
  .originHeader("value")
  .userAgentHeader("value")
  .upgradeInsecureRequestsHeader("value");
//#headers-built-ins

//#sign
http.sign(request -> {
  // import org.apache.commons.codec.digest.DigestUtils
  String md5 = DigestUtils.md5Hex(request.getBody().getBytes());
  request.getHeaders().add("X-MD5", md5);
  return request;
});

// or with access to the Session
http.sign((request, session) -> request);
//#sign

//#sign-oauth1
// with static values
http.signWithOAuth1(
  "consumerKey",
  "clientSharedSecret",
  "token",
  "tokenSecret"
);
// with functions
http.signWithOAuth1(
  session -> session.getString("consumerKey"),
  session -> session.getString("clientSharedSecret"),
  session -> session.getString("token"),
  session -> session.getString("tokenSecret")
);
// pass signature as form params or query params instead of an Authorization header
http.signWithOAuth1(
  "consumerKey",
  "clientSharedSecret",
  "token",
  "tokenSecret",
  false
);
//#sign-oauth1

//#authorization
// with static values
http.basicAuth("username", "password");
// with Gatling El strings
http.basicAuth("#{username}", "#{password}");
// with functions
http.basicAuth(session -> session.getString("username"), session -> session.getString("password"));

// with static values
http.digestAuth("username", "password");
// with Gatling El strings
http.digestAuth("#{username}", "#{password}");
// with functions
http.digestAuth(session -> session.getString("username"), session -> session.getString("password"));
//#authorization

//#enableCors
http
  .originHeader("https://www.example.com")
  .enableCors();
//#enableCors

//#credentials
http
  .enableCors()
  .credentials(Credentials.INCLUDE);
//#credentials

//#disableFollowRedirect
http.disableFollowRedirect();
//#disableFollowRedirect

//#redirectNamingStrategy
http.redirectNamingStrategy(
  (uri, originalRequestName, redirectCount) -> "redirectedRequestName"
);
//#redirectNamingStrategy

//#transformResponse
http.transformResponse((response, session) -> response);
//#transformResponse

//#postCheck
http
  .postCheck(session -> {
    if (!session.contains("foo")) {
      throw new IllegalStateException("foo is missing");
    }
    return session.set("bar", 1);
  });
//#postCheck

//#inferHtmlResources
// fetch only resources matching one of the patterns in the allow list
http.inferHtmlResources(AllowList("pattern1", "pattern2"));
// fetch all resources except those matching one of the patterns in the deny list
http.inferHtmlResources(DenyList("pattern1", "pattern2"));
// fetch only resources matching one of the patterns in the allow list
// but not matching one of the patterns in the deny list
http.inferHtmlResources(AllowList("pattern1", "pattern2"), DenyList("pattern3", "pattern4"));
//#inferHtmlResources

//#nameInferredHtmlResources
// (default): name requests after the resource's url tail (after last `/`)
http.nameInferredHtmlResourcesAfterUrlTail();
// name requests after the resource's path
http.nameInferredHtmlResourcesAfterPath();
// name requests after the resource's absolute url
http.nameInferredHtmlResourcesAfterAbsoluteUrl();
// name requests after the resource's relative url
http.nameInferredHtmlResourcesAfterRelativeUrl();
// name requests after the resource's last path element
http.nameInferredHtmlResourcesAfterLastPathElement();
// name requests with a custom strategy
http.nameInferredHtmlResources(uri -> "name");
//#nameInferredHtmlResources

//#proxy
// clear HTTP proxy
http.proxy(
  Proxy("myHttpProxyHost", 8080)
    // credential as static values (optional)
    .credentials("myUsername", "myPassword")
    // credential as static values (optional)
    .credentials("#{myUsername}", "#{myPassword}")
    // credential as functions (optional)
    .credentials(session -> "myUsername", session -> "myPassword")
    // custom CONNECT header, can be dynamic as well (optional)
    .connectHeader("customHeaderName", "customHeaderValue")
    // custom CONNECT headers, can be dynamic as well (optional)
    .connectHeaders(Map.of("customHeaderName1", "customHeaderValue1", "customHeaderName2", "customHeaderValue2"))
);

// HTTPS proxy
// https://everything.curl.dev/usingcurl/proxies/https.html
http.proxy(
  Proxy("myHttpProxyHost", 8080)
    .https()
);

// SOCKS4 proxy
http.proxy(
  Proxy("mySocks4ProxyHost", 8080)
    .socks4()
);

// SOCKS5 proxy
http.proxy(
  Proxy("mySocks5ProxyHost", 8080)
    .socks5()
);
//#proxy

//#noProxyFor
http
  .proxy(Proxy("myProxyHost", 8080))
  .noProxyFor("www.github.com", "gatling.io");
//#noProxyFor

//#proxyProtocolSource
http
    // use a Gatling EL to pass the IPV4 local address
    // to be used to generate a PROXY protocol header
    // when the connection uses IPv4
    .proxyProtocolSourceIpV4Address("#{myIpV4AddressString}")
    // use a function instead,
    // but it will be resolved on each request execution
    .proxyProtocolSourceIpV4Address(session -> "199.60.103.60")
    // use a Gatling EL to pass the IPV6 local address
    // to be used to generate a PROXY protocol header
    // when the connection uses IPv6
    .proxyProtocolSourceIpV6Address("#{myIpV6AddressString}")
    // use a function instead,
    // but it will be resolved on each request execution
    .proxyProtocolSourceIpV6Address(session -> "2a00:1450:4007:810::200e");
//#proxyProtocolSource
  }
}
