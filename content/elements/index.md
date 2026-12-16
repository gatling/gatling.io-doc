---
title: Elements
# At the content root, its type would be `page`, whose padding (`.page .content`) pushes the left menu down
type: elements
description: The plain Markdown and HTML elements of the site, with their source and how they render.
# The header's menu holds the local tools: production builds leave this page, so its entry, out
menus:
  main:
    identifier: elements
    name: Elements
    weight: 10
---

The plain Markdown and HTML elements of the site, with their source and how they render: one section per element.
Read it after a change to the styles, in light and dark mode: an element that no longer matches the others shows here.

Like [Shortcodes]({{< ref "/shortcodes" >}}), which covers what the shortcodes render, this page only exists outside production builds.

## Headings

The title of the page is the only first-level heading. "On this page" lists the second and third levels.

**Source**

```markdown
## Second level

Text under a second-level heading.

### Third level

Text under a third-level heading.
```

**Examples**

## Second level

Text under a second-level heading.

### Third level

Text under a third-level heading.

#### Fourth level

Text under a fourth-level heading.

##### Fifth level

Text under a fifth-level heading.

###### Sixth level

Text under a sixth-level heading.

### With `inline code` and a [link]({{< ref "/shortcodes" >}}) {#heading-with-code-and-link}

Two headings in a row, with no text between them:

### Third level, followed by a heading

#### Fourth level, right below

Text under both.

## Text

Paragraphs, with links, bold, italic, strikethrough, and inline code.

**Source**

```markdown
A [scenario]({{</* ref "/concepts/scenario" */>}}) is the journey of a **virtual user**.
A *simulation* runs ~~one~~ one or more of them, with `setUp`.
```

**Examples**

A [scenario]({{< ref "/concepts/scenario" >}}) is the journey of a **virtual user**.
A *simulation* runs ~~one~~ one or more of them, with `setUp`.

A link to another site, such as [gatling.io](https://gatling.io), opens in a new tab.

Inline code in a sentence: call `exec` to run an action, then `pause` to wait. A long name, such as `io.gatling.javaapi.http.HttpRequestActionBuilder`, moves to the next line, and breaks on a phone.

Combined: ***bold and italic***, **bold with `code`**, *italic with `code`*, [a link with `code`]({{< ref "/shortcodes" >}}), [**a bold link**]({{< ref "/shortcodes" >}}), ~~strikethrough~~, and ~~`struck code`~~.

A paragraph starts after an empty line. A single line break in the source,
as here, doesn't show.

## Bullet lists

Items in no particular order, each after a `-`.

**Source**

```markdown
- Checks
- Assertions
```

**Examples**

- Checks
- Assertions
- An item long enough to wrap on a second line, to see how the text aligns under its first line: a virtual user runs the requests of its scenario one after the other, and keeps its own session.

With an empty line between the items, each one is a paragraph:

- Checks verify a response.

- Assertions verify the results of the whole run.

## Numbered lists

Steps to follow in order.

**Source**

```markdown
1. Create the project.
2. Run the simulation.
3. Open the report.
```

**Examples**

1. Create the project.
2. Run the simulation.
3. Open the report.

With a code block and a second paragraph in an item:

1. Create the project.
2. Run the simulation:

   ```console
   ./mvnw gatling:test
   ```

   The first run downloads the dependencies.

3. Open the report.

## Nested lists

A list in an item of another list, indented to align with the item's text.

**Source**

```markdown
1. Choose a build tool:
   - Maven
   - Gradle
2. Run the simulation:
   1. Start the application.
   2. Start Gatling.
```

**Examples**

1. Choose a build tool:
   - Maven
   - Gradle
     - with the Groovy DSL
     - with the Kotlin DSL
2. Run the simulation:
   1. Start the application.
   2. Start Gatling.

## Tables

Columns between pipes. A colon in the separator row aligns a column.

**Source**

```markdown
| Method  | Description           | Default |
|---------|-----------------------|--------:|
| `get`   | Sends a `GET` request |      10 |
| `close` | Closes the connection |     200 |
```

**Examples**

| Method  | Description           | Default |
|---------|-----------------------|--------:|
| `get`   | Sends a `GET` request |      10 |
| `close` | Closes the connection |     200 |

With line breaks (`<br>`, and `<wbr>` where a long name can break), a link, and a `<pre>` block in its cells:

| Feature      | Before                          | After                                                                        |
|--------------|---------------------------------|------------------------------------------------------------------------------|
| Headers      | `header`                        | `header`<br>`headers`<br>`asciiHeader`<br>`asciiHeaders`                     |
| Status       | One line,<br>then another       | See the [badge shortcode]({{< ref "/shortcodes#badge" >}})                |
| Address      | None                            | <code>http://<wbr>localhost:<wbr>4317/</code>                                |
| JVM options  | None                            | <pre>[<br>  '-server',<br>  '-Xmx1G'<br>]</pre>                              |

Wider than its column, as on the Gradle plugin page:

| Simulation                                      | Requests | Errors | Mean response time | 95th percentile | 99th percentile | Maximum  |
|-------------------------------------------------|---------:|-------:|-------------------:|----------------:|----------------:|---------:|
| `com.example.catalog.BrowseProductsSimulation`  |   12,000 |     12 |             120 ms |          310 ms |          540 ms | 1,200 ms |
| `com.example.checkout.PlaceOrderSimulation`     |    3,400 |      0 |             230 ms |          620 ms |          890 ms | 2,100 ms |

## Horizontal rules

A line between two blocks: three hyphens, between empty lines.

**Source**

```markdown
A paragraph.

---

Another paragraph.
```

**Examples**

A paragraph.

---

Another paragraph.

## Blockquotes

A passage set apart from the text, each line after a `>`.

**Source**

```markdown
> Why use `injectOpen` instead of `injectClosed`?
```

**Examples**

> Why use `injectOpen` instead of `injectClosed`?

With paragraphs, a list, and a code block:

> **A:** Use the `saveAs` check to extract the token, then read it back from the session. You need:
> - a request that returns the token,
> - a [check]({{< ref "/concepts/checks" >}}) that saves it.
>
> For example:
>
> ```typescript
> const login = http("Log in").post("/login").check(jsonPath("$.token").saveAs("authToken"));
> const profile = http("Get the profile").get("/profile").header("Authorization", "Bearer #{authToken}");
> ```
>
> Every virtual user has its own token.

## Code blocks

A button to copy the code shows on hover. Each example has a line too long for its column.

**Source**

````markdown
```console
./mvnw gatling:test -Dgatling.simulationClass=example.BasicSimulation -Dgatling.runDescription="Nightly run of the basic simulation"
```
````

**Examples**

`console`:

```console
./mvnw gatling:test -Dgatling.simulationClass=example.BasicSimulation -Dgatling.runDescription="Nightly run of the basic simulation"
```

`java`:

```java
// A virtual user lists the products, then waits
public class BasicSimulation extends Simulation {
  private static final int USERS = Integer.getInteger("users", 10);

  ScenarioBuilder browse = scenario("Browse")
    .exec(http("List the products").get("https://api-ecomm.gatling.io/products?page=1").check(status().is(200), jsonPath("$.products[0].id").saveAs("productId")))
    .pause(Duration.ofMillis(500));

  {
    setUp(browse.injectOpen(atOnceUsers(USERS)));
  }
}
```

`kotlin`:

```kotlin
// A virtual user lists the products, then waits
class BasicSimulation : Simulation() {
  private val users = Integer.getInteger("users", 10)

  val browse = scenario("Browse")
    .exec(http("List the products").get("https://api-ecomm.gatling.io/products?page=1").check(status().shouldBe(200), jsonPath("$.products[0].id").saveAs("productId")))
    .pause(Duration.ofMillis(500))

  init {
    setUp(browse.injectOpen(atOnceUsers(users)))
  }
}
```

`scala`:

```scala
// A virtual user lists the products, then waits
class BasicSimulation extends Simulation {
  private val users = Integer.getInteger("users", 10)

  val browse = scenario("Browse")
    .exec(http("List the products").get("https://api-ecomm.gatling.io/products?page=1").check(status.is(200), jsonPath("$.products[0].id").saveAs("productId")))
    .pause(500.milliseconds)

  setUp(browse.inject(atOnceUsers(users)))
}
```

`typescript`:

```typescript
// A virtual user lists the products, then waits
export default simulation((setUp) => {
  const users = parseInt(getParameter("users", "10"));

  const browse = scenario("Browse")
    .exec(http("List the products").get("https://api-ecomm.gatling.io/products?page=1").check(status().is(200), jsonPath("$.products[0].id").saveAs("productId")))
    .pause({ amount: 500, unit: "milliseconds" });

  setUp(browse.injectOpen(atOnceUsers(users)));
});
```

`json`:

```json
{
  "products": [{ "id": 1, "name": "Gatling", "available": true, "price": null, "description": "A load testing tool for web applications" }]
}
```

`yaml`:

```yaml
# Runs the simulation every night
on:
  schedule:
    - cron: "0 2 * * *"
jobs:
  run:
    timeout-minutes: 60
    name: "Run the nightly simulation against the staging environment, then publish its report for the whole team to read"
```

`hocon`:

```hocon
# The control plane of the private locations
control-plane {
  token = ${?CONTROL_PLANE_TOKEN}
  description = "The control plane of the private locations that run in the staging environment, next to the application under test"
  configuration {
    scan = true
  }
}
```

`xml`:

```xml
<!-- The Maven plugin of Gatling -->
<plugin>
  <groupId>io.gatling</groupId>
  <artifactId>gatling-maven-plugin</artifactId>
  <configuration><simulationClass>example.BasicSimulation</simulationClass><runDescription>Nightly run</runDescription></configuration>
</plugin>
```

Without a language:

```
A code block without a language has no colors, and a line as long as this one still scrolls inside its block rather than with the page.
```

## Mermaid diagrams

A code block whose language is `mermaid` renders as a [Mermaid](https://mermaid.js.org/) diagram.

**Source**

````markdown
```mermaid
sequenceDiagram
    participant Client
    participant Server

    Client->>Server: stream start
    activate Server
    Client->>Server: send message
    Note right of Server: The server processes the message
    Server-->>Client: receive message
    deactivate Server
    Server-->>Client: stream end
```
````

**Examples**

```mermaid
sequenceDiagram
    participant Client
    participant Server

    Client->>Server: stream start
    activate Server
    Client->>Server: send message
    Note right of Server: The server processes the message
    Server-->>Client: receive message
    deactivate Server
    Server-->>Client: stream end
```

## Elements no page uses yet

These render too, but no other page has one so far.

**Source**

```markdown
Open model
: You set the rate at which new virtual users arrive.

<details>
<summary>Show the options</summary>

The content is Markdown, after an empty line.

- `--simulation`
- `--run-description`

</details>

Keyboard keys: press <kbd>Ctrl</kbd> + <kbd>K</kbd> to search.

A footnote, whose text is at the bottom of the page: response times are in milliseconds.[^unit]

[^unit]: One second is 1,000 milliseconds.

- [x] Create the project
- [ ] Run the simulation
```

**Examples**

A definition list:

Open model
: You set the rate at which new virtual users arrive.

Closed model
: You set the number of concurrent virtual users.
: A new one starts when another one ends.

Collapsible content:

<details>
<summary>Show the options</summary>

The content is Markdown, after an empty line.

- `--simulation`
- `--run-description`

</details>

Keyboard keys: press <kbd>Ctrl</kbd> + <kbd>K</kbd> to search.

A footnote, whose text is at the bottom of the page: response times are in milliseconds.[^unit]

[^unit]: One second is 1,000 milliseconds.

A task list:

- [x] Create the project
- [ ] Run the simulation
