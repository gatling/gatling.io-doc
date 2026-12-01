---
title: Expression Language
seotitle: Gatling session scripting reference - Expression Language
description: How to use Gatling Expression Language (EL) to compute dynamic parameters based on Session data using a simple text templating engine
lead: Use the Gatling Expression Language (EL) to generate dynamic parameters
date: 2021-04-20T18:30:56+02:00
aliases:
  - /reference/script/core/session/el/
---

Most Gatling SDK methods can be passed **Gatling Expression Language (EL)** Strings.

This is a very convenient feature to pass dynamic parameters.

{{< alert warning >}}
Only Gatling SDK methods will interpolate Gatling EL Strings.
You can't use Gatling EL in your own methods or functions.

For example, `queryParam("latitude", session -> "#{latitude}")` wouldn't work because the parameter is not a String, but a function that returns a String.

Also, `queryParam("latitude", Integer.parseInt("#{latitude}"))` wouldn't work either because `Integer.parseInt` would be called on the `"#{latitude}"` String before trying to pass the result to the `queryParam` method.

The solution here would be to pass a function:

`queryParam("latitude", session -> session.getInt("latitude"))`.
{{< /alert >}}

## Syntax

Gatling EL uses a `#{attributeName}` syntax to define placeholders to be replaced with the value of the matching *attributeName* attribute's value stored in the virtual user's Session, eg: `request("page").get("/foo?param=#{bar}")`.

```java
// direct attribute access
"#{foo}"

// access by index
// supports arrays, Java List, Scala Seq and Product
// n can be either a literal value or the name of another int attribute
// n can be negative to count backward from the end
"#{foo(n)}"

// access by key
// supports Java Map, Java POJO, Java records, Scala Map and Scala case class
"#{foo.bar}"
```

{{< alert warning >}}
The previous `${}` syntax is obsolete because it clashed with Scala and Kotlin String interpolation. 

Use the `#{}` syntax from now on.
{{< /alert >}}

## Built-in functions

Gatling EL provides the following built-in functions:

```java
// collection size
// supports arrays, Java Collection, Java Map, Scala Iterable and Product
"#{foo.size()}"

// collection random element
// supports arrays, Java Collection, Java List, Scala Seq and Product
"#{foo.random()}"
  
// true if the session contains a `foo` attribute
"#{foo.exists()}"
  
// true if the session doesn't contain a `foo` attribute
"#{foo.isUndefined()}"
  
// the value of `foo`, or `bar` if `foo` can't be resolved (since 3.17)
// the default is a literal, typed like randomOneOf values: Boolean, Int, Long, Double, or String otherwise
"#{foo.default(bar)}"
  
// properly formats into a JSON value (wrap Strings with double quotes, deal with null)
"#{foo.jsonStringify()}"
  
// System.currentTimeMillis
"#{currentTimeMillis()}"

// ZonedDateTime.now() formatted with a java.time.format.DateTimeFormatter pattern
"#{currentDate(<pattern>)}"
  
// unescape an HTML String (entities decoded)
"#{foo.htmlUnescape()}"

// generate a random UUID String (fast but cryptographically insecure)
"#{randomUuid()}"

// generate a random UUID String (standard java.util.UUID#randomUUID: cryptographically secure, but slower)
"#{randomSecureUuid()}"

// generate a random Int with full range
"#{randomInt()}"

// generate a random Int, where the number generated is >= 5 and < 10 (the right bound of 10 is excluded)
"#{randomInt(5,10)}"

// generate a random Long with full range
"#{randomLong()}"

// generate a random Long, where the number generated is >= 2147483648 and < 2147483658 (the right bound is excluded)
"#{randomLong(2147483648,2147483658)}"

// The following functions generate a random Double value in a given range
// To use these functions, you must adhere to the following formats and pay attention to the gotchas
// * a valid double string is of the format number.number, ex 0.34 or -12.34, while these are INVALID .34 or 2. or +0.34
//   must be of the format  -?\d+.\d+ (can start with a - then has digit(s) then a . then has digit(s))
// * when the double is converted to a string in the payload,
//   you may end up seeing doubles represented in scientific notation.
//   This can happen when you choose very small or very large numbers or when requesting many decimal places

// generate a random Double, where the number generated is >= -42.42 and < 42.42 (the right bound of 42.42 is excluded)
"#{randomDouble(-42.42,42.42)}"

// generate a random Double, similar to above, but limit to max of 3 decimal places
"#{randomDouble(-42.42,42.42,3)}"

// generate a random alphanumeric with length
"#{randomAlphanumeric(10)}"

// generate a random String of length 10, made of characters from the Basic Multilingual Plane (BMP)
"#{randomString(10)}"

// generate a random String of length 10, made of characters picked from the given charset
"#{randomString(10,abcdef0123456789)}"

// pick a random value among the ones passed as arguments
"#{randomOneOf(GET,POST,PUT)}"

// the unique id of the virtual user, same as Session#userId
"#{userId()}"
```

For `randomString`, `randomOneOf` and `default`, arguments are literal values: they can't contain Gatling EL placeholders, and the charset or values can't contain `#`, `{` or `}`.
`randomOneOf` values are separated with commas, so they can't contain commas or parentheses.
`default` values can't contain parentheses either.
`default` applies to the whole expression on its left: `#{foo.bar(0).default(baz)}` returns `baz` if `foo` is undefined, has no `bar` key, or if `bar` is empty.
Use `#{foo.random()}` instead if you want to pick a random element from a collection stored in the Session.

You can combine different Gatling EL built-in functions, eg:

```java
// return first element of the first list in `foo`
"#{foo(0)(0)}"

// return a random element from the List associated with key `list` in the Map `foo`
"#{foo.list.random()}"
```

## Escaping

To prevent `"#{"` from being interpreted by the EL compiler, prepend your expression with the escape character `\`.
`"\#{foo}"` will be turned into `"#{foo}"`.

Then, if you want to escape the escape character itself, you have to double it:

```
#{foo}    => resolve foo
\#{foo}   => write #{foo}
\\#{foo}  => write \ + resolve foo
\\\#{foo} => write \#{foo}
```

