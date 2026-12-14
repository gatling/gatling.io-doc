---
title: HTTP Checks
seotitle: Gatling HTTP protocol reference - checks
description: How to use HTTP specific checks, such as status, header or currentLocation, to validate your HTTP payloads and capture elements and store them in the Session.
lead: Checks specific to HTTP requests
date: 2021-04-20T18:30:56+02:00
aliases:
  - /reference/script/protocols/http/checks/
---

## HTTP Specific Check Type {#http-check-type}

The HTTP Check implementation provides the following built-ins:

### HTTP status

`status`

Targets the HTTP response status code.

{{< include-code "status" >}}

{{< alert tip >}}
If you don't define an explicit status check on HTTP requests or HTTP protocol, Gatling will perform an implicit check that will verify that the response status code is 2XX or 304.
{{< /alert >}}

### Page location

#### `currentLocation`

Targets the current page absolute URL.
Useful when following redirects in order to check if the landing page is indeed the expected one.

{{< include-code "currentLocation" >}}

#### `currentLocationRegex`

A version of [currentLocation]({{< ref "#currentlocation" >}}) that applies a Java Regular Expression to capture some information out of it, like in the generic [regex]({{< ref "/concepts/checks#regex" >}}).

It takes one single parameter:
* `pattern`  can be a plain `String`, a Gatling Expression Language `String` or a function.

{{< include-code "currentLocationRegex" >}}

### HTTP header

#### `header`

It takes one single parameter:
* `headerName`  can be a plain `String`, a Gatling Expression Language `String` or a function.

{{< include-code "header" >}}

#### `headerRegex`

A version of [header]({{< ref "#header" >}}) that applies a Java Regular Expression to capture some information out of it, like in the generic [regex]({{< ref "/concepts/checks#regex" >}}).

It takes two parameters:
* `headerName`  can be a plain `String`, a Gatling Expression Language `String` or a function.
* `pattern`  can be a plain `String`, a Gatling Expression Language `String` or a function.

{{< include-code "headerRegex" >}}

#### `rawHeadersRegex`

Applies a Java Regular Expression to the raw response headers, like the generic [regex]({{< ref "/concepts/checks#regex" >}}), to match a pattern across all the headers at once, for example to check that none of them leaks a version number, or to match on header names or on the status line.

It takes one single parameter:
* `pattern`  can be a plain `String`, a Gatling Expression Language `String` or a function.

The raw headers are the status line, for example `HTTP/1.1 200 OK` or `HTTP/2 200 OK`, followed by one `Name: value` line per header, each terminated by `\n`.
Header names are the ones the server sent, in lower case with HTTP/2.
Use the `(?i)` flag to match header names in any case, and the `(?m)` flag for `^` and `$` to match at the start and the end of each line.

{{< include-code "rawHeadersRegex" >}}

{{< alert tip >}}
`rawHeadersRegex` doesn't log the text it matched in its error messages, as headers may contain secrets such as cookies.
{{< /alert >}}
