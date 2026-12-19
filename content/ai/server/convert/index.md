---
title: Convert a test with Gatling AI Server
menutitle: Convert
seotitle: Convert a JMeter, LoadRunner, or NeoLoad test to a Gatling Java project from your AI assistant
description: Ask your AI assistant to convert a JMeter test plan, a LoadRunner script, or a NeoLoad project with Gatling AI Server, then build and run the Gatling project you download.
lead: Hand a JMeter test plan, a LoadRunner script, or a NeoLoad project to your AI assistant and get back a Gatling Java project the server checked by compiling it.
date: 2026-11-13T00:00:00+00:00
---

Once your AI assistant is [connected to Gatling AI Server]({{< ref "/ai/server/connect" >}}), you convert a test by
asking for it in plain language.

## Ask for a conversion

Ask your assistant to convert a JMeter `.jmx` file, a LoadRunner script, a NeoLoad project, a folder, or a zip. For
example, the repository of the [Helm chart](https://github.com/gatling/helm-gatling-ai-server) and of each
[Terraform module]({{< ref "/ai/server/installation/terraform" >}}) holds a sample JMeter plan,
`samples/EcommApp.zip`. From a clone of the one your operator installed from, ask:

```text
Convert samples/EcommApp.zip to a Gatling simulation.
```

The sample holds the JMeter plan of an e-commerce site and the two CSV files it reads.

The assistant uploads the plan to the server, starts the conversion, and returns a summary with a link to download
the Gatling project.

A LoadRunner VuGen Web script converts the same way, from a zip of its folder or a single `Action.c`, and so does a
NeoLoad project, from a zip of its folder, a `config.zip`, or an as-code YAML file. The assistant picks the conversion
tool of the format, as [MCP tools]({{< ref "/ai/server/tools#convert-a-plan" >}}) describes.

You don't have to zip anything yourself. To convert several plans at once, or a plan with the files it reads, such as
CSV data files or scripts, point the assistant at the files or at their folder:

```text
Convert every .jmx file in tests/ to Gatling simulations.
```

The assistant zips the files, keeping their relative paths, uploads the zip once, and converts each plan from it, with
one project per plan. By default, an upload is at most 10 MiB, and a zip holds at most 256 entries, or 16,384 for a
NeoLoad project.

{{< alert info >}}
When the server refuses a plan, it tells the assistant to show you the refusal, and not to change the plan or convert
a changed copy without your consent.
{{< /alert >}}

## Choose the build tool

The server generates a Maven project by default. To get a Gradle project instead, ask for it, for example "convert it
as a Gradle project". The assistant passes the `build` argument, `maven` or `gradle`, to the conversion. When you ask
for the simulation file only, the server ignores the build tool.

## Ask for the simulation file only

By default, you download the whole Gatling project: the simulation, the files it reads, and the build with its
wrapper. To put the simulation in a Gatling project of your own instead, ask for the simulation file alone, for
example "convert it, simulation file only". The assistant passes the `packaging` argument to the conversion:

- `project`, the default: the whole Gatling project, in `gatling-project.zip`.
- `simulation_file_only`: the simulation's `.java` file alone, in a zip named after the simulation's class.

Either zip holds a `README.md` that says what the conversion did. With the simulation file only, the zip holds no build
and none of the files the simulation reads: the `README.md` lists the files the simulation needs, and says where to put
the simulation in your project.

## Ask for the source tool's behavior

By default, the server writes the simulation the way a Gatling user would, even where it then behaves differently from
the source tool: for example, a new virtual user for each iteration rather than a loop. The project's `README.md` lists
each such place, with the id that restores the source tool's behavior there.

To get the source tool's behavior, ask for it, for example "convert it with parity", or name the ids from the
`README.md`. The assistant passes the `fidelity` argument to the conversion:

- `idiomatic`, the default: the code a Gatling user writes.
- `parity`: code that behaves as the source tool does, at every such place.
- `parity=<id>,<id>`: that code only at the places those ids name.

Your operator can change the default.

## Choose who ports the code snippets

The converter translates the plan's elements without a model. The code snippets it can't translate, such as JMeter's
JSR223 or BeanShell scripts, LoadRunner's C code, or NeoLoad's JavaScript, are ported to Java by a
[model]({{< ref "/ai/server/introduction" >}}), in one of two ways:

- **Endpoint (default)**

  The model endpoint your operator configured ports the snippets.

  Each snippet's code and the porting instructions go to that endpoint.

- **Caller**

  Your assistant's own model ports the snippets. The assistant receives them in the conversion's result, fetches the
  porting rules with `converters.porting_rules`, and ports the snippets in the project you download.

  No snippet code goes to the model endpoint.

To use caller completion, ask for it, for example "convert it and port the snippets yourself". Your operator decides
which modes the server allows: a conversion that asks for a mode the server doesn't allow is refused.

## Answer the assistant's questions

Some snippets port only partially: their Java body compiles but keeps a `// FIXME` line, for an API Gatling has no
equivalent for, or a `// TODO` line, for what the scenario has to do. By default, the server asks no question: it keeps
the partial ports, and the plan's JDBC and TCP requests as plain Java.

To be asked instead, tell your assistant to convert with questions on (the tool's `elicitation` argument set to
`ask`). When your assistant supports MCP forms, the server then asks you, through a form, whether to keep each partial
port or to skip it and keep its stub, and whether to keep the JDBC and TCP requests as plain Java or to leave them out.
If you don't answer, the server keeps the partial ports and the plain Java requests. Your operator can turn the
questions off.

## Download the project

The download link works once, and expires 15 minutes after the server issues it, by default. Download the project before
then, or convert the plan again.

The project is a Maven or Gradle project with its wrapper, so you don't need Maven or Gradle installed: it needs Java
21 or later by default. Its `README.md` says what the conversion did:

- the source plan, the build tool, the packaging, who ported the code snippets, and the guardian's level;
- whether the project compiled;
- the code snippets ported, each marked "Ported by LLM" in its Javadoc, and those not converted, with the stub that
  takes their place;
- the conversion's warnings, gaps, and the elements of protocols no Gatling module sends;
- how to compile the project and run the simulation, or, for the simulation file only, the files it needs and where
  to put it.

Review every ported snippet before you trust it. The `README.md` names the plan's elements but holds none of their
code or values, so you can send it to Gatling support as it is.

## Run the simulation

Follow the "Build and run" section of the project's `README.md` to compile it and run the simulation locally. To run
it on Gatling Enterprise, package and deploy it as any Gatling project.

## Next steps

- [See the MCP tools your assistant calls, and their arguments]({{< ref "/ai/server/tools" >}}).
- [Understand what data leaves the server, and what it keeps]({{< ref "/ai/server/data-and-security" >}}).
