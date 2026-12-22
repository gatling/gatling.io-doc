---
title: MCP tools of Gatling AI Server
menutitle: MCP tools
seotitle: Gatling AI Server MCP tools, what each one does and the arguments it takes
description: Find the MCP tools Gatling AI Server serves to your AI assistant, what each one does, its main arguments, what it writes, and the settings that govern it.
lead: The MCP tools your AI assistant calls on Gatling AI Server, what each one does, and the settings that govern it.
date: 2026-11-23T00:00:00+00:00
---

Your AI assistant works with Gatling AI Server through MCP tools. You don't call them yourself: you ask for a
conversion in plain language, as [Convert a test]({{< ref "/ai/server/convert" >}}) describes, and the assistant picks
the tools and their arguments.

The server serves six tools, in two families: `storage` and `converters`. The settings of the
[configuration reference]({{< ref "/ai/server/configuration" >}}) change what a call may do, not which tools your
assistant sees.

The server checks that each call's token carries the `mcp:tools` scope.

## Upload a file

The `storage` family has one tool:

| **Tool** | **What it does** | **Main arguments** | **Effect** |
| --- | --- | --- | --- |
| `storage.prepare_upload` | Mints a one-time upload URL and token. The assistant sends the file to that URL, outside the conversation, then passes the returned upload ID to the tool that reads the file. | `fileName`, optional: the name of the file to upload. A name that ends in `.jmx` names the simulation class: `checkout.jmx` gives `CheckoutSimulation`. | Creates a one-time upload slot in the server's memory. The file the assistant sends to it is kept in memory too. |

The following settings govern it, as
[Configure the MCP server and HTTP]({{< ref "/ai/server/configuration/conversions-and-limits#configure-the-mcp-server-and-http" >}})
describes:

- `GATLING_UPLOAD_MAX_BYTES`: the largest upload, 10 MiB by default.
- `GATLING_UPLOAD_TTL`: how long the upload URL accepts its upload, 15 minutes by default.

## Convert a plan

The `converters` family has five tools:

| **Tool** | **What it does** | **Main arguments** | **Effect** |
| --- | --- | --- | --- |
| `converters.from_jmeter` | Converts a JMeter test plan into a Gatling Java project, and checks the project by compiling it. The plan is a `.jmx` file, or a zip of the folder JMeter runs it from. Returns a one-time download link to the project, and the code snippets the converter couldn't translate. | `uploadId`, required, then the optional arguments the next table describes. | Keeps the project in the server's memory, behind a one-time download link. Under endpoint completion, sends each snippet's code to your model endpoint. |
| <code>converters.<wbr>from_<wbr>loadrunner</code> | Converts a LoadRunner VuGen Web script into a Gatling Java project, as the JMeter tool does. The script is a zip of its VuGen folder, with its `.usr`, its `.c` action files, its `.prm` and `.dat` parameter files, `default.cfg`, and `default.usp`, or a single `Action.c`. | The same as for JMeter. | The same as for JMeter. |
| <code>converters.<wbr>from_<wbr>neoload</code> | Converts a NeoLoad project into a Gatling Java project, as the JMeter tool does. The project is a zip of its folder, with its `.nlp` and its `config.zip`, `team/`, or `config/` folder, a `config.zip` alone, or an as-code YAML file, alone or zipped. | The same as for JMeter. | The same as for JMeter. |
| `converters.formats` | Lists the formats the server converts: for each one, the file names and suffixes that mark its plans, and what to leave out of an upload of a folder. | None. | Read-only. |
| `converters.porting_rules` | Returns the rules for porting a conversion's code snippets to Java, one entry per snippet language. Under caller completion, the assistant calls it once, before it ports the snippets. | `format`, required: `jmeter`, `loadrunner`, or `neoload`. `languages`, required: the 1 to 16 snippet languages the conversion's result names. | Read-only. |

The three conversion tools, `converters.from_jmeter`, `converters.from_loadrunner`, and `converters.from_neoload`, take
the following arguments:

| **Argument** | **Values** | **What it does** |
| --- | --- | --- |
| `uploadId` | Required. | The upload ID `storage.prepare_upload` returned. One upload serves one call per plan. |
| `plan` | A path in the zip: a JMeter plan, such as `tests/checkout.jmx`; a LoadRunner script's `.usr`, such as <code>scripts/<wbr>Login/<wbr>Login.usr</code>, or its `Action.c` when the zip holds no `.usr`; or a NeoLoad project's `.nlp`, such as <code>MyProject/<wbr>MyProject.nlp</code>. | The plan, script, or project to convert. Required when the zip holds several, with one call for each and the same `uploadId`. For JMeter, a plan that another plan includes doesn't count. Left out for an upload of a single file. |
| <code>target_<wbr>language</code> | `java`, the default and only value. | The language of the project: Gatling AI Server writes Gatling Java projects. |
| `build` | `maven` (default) or `gradle`. | The build the project ships with, wrapper included. The packaging `simulation_file_only` ignores it. |
| `packaging` | `project` (default) or `simulation_file_only`. | What the download holds: the whole Gatling project, or the simulation file alone. |
| `completion` | `endpoint` (default) or `caller`. | Who ports the code snippets: your model endpoint, or the assistant's own model. |
| `elicitation` | `never` (default) or `ask`. | Whether the server asks the user questions through an MCP form, about the partial ports and the plan's JDBC and TCP requests. It asks only when the assistant supports MCP forms. |
| <code>simulation_<wbr>package</code> | A Java package name, such as `com.example.load`. | The package the simulation, and the helper classes it calls, are written in. A package under `java` or `io.gatling` is refused. Left out, the server's package applies, `converted` by default. |
| `fidelity` | `idiomatic`, `parity`, or <code>parity=<wbr>&lt;id&gt;,<wbr>&lt;id&gt;</code>. | What the simulation does where idiomatic Gatling behaves differently from the source tool. `idiomatic` writes the code a Gatling user writes. `parity` writes code that behaves as the source tool does. <code>parity=<wbr>&lt;id&gt;,<wbr>&lt;id&gt;</code> does so only at the places those ids name, which the project's `README.md` lists. Left out, the server's fidelity applies, `idiomatic` by default. |
| `guardian` | `standard` or `strict`. | How strictly the [guardian]({{< ref "/ai/server/data-and-security#understand-the-guardian" >}}) screens this conversion. It can only raise the server's level, never lower it: a looser level is refused. Left out, the server's level applies. |

The following settings govern the three conversion tools:

- `GATLING_CONVERSION_COMPLETION_MODES` and `GATLING_CONVERSION_ELICITATION_MODES`: the modes a call may ask for. A call
  that asks for a mode the server doesn't allow is refused. A call that leaves `completion` out gets `endpoint` when
  the server allows it, and `caller` otherwise. A call that leaves `elicitation` out gets `never` when the server
  allows it, and `ask` otherwise. See
  [Configure the conversions]({{< ref "/ai/server/configuration/conversions-and-limits#configure-the-conversions" >}}).
- `GATLING_GUARDIAN_STRICTNESS`: the server's guardian level, which a call can raise but not lower, and
  `GATLING_CONVERSION_GUARDIAN_REPAIR`: whether a body the guardian refuses for a model's slip goes back to the model
  once. See
  [Configure the conversions]({{< ref "/ai/server/configuration/conversions-and-limits#configure-the-conversions" >}}).
- `GATLING_CONVERTER_FIDELITY` and `GATLING_CONVERTER_SIMULATION_PACKAGE`: the fidelity and the package of a call that
  names none. See
  [Choose the form of the simulation]({{< ref "/ai/server/configuration/conversions-and-limits#choose-the-form-of-the-simulation" >}}).
- `GATLING_CONVERSION_DOWNLOAD_TTL`: how long the download link is valid, 15 minutes by default. See
  [Set the time limits of a conversion]({{< ref "/ai/server/configuration/conversions-and-limits#set-the-time-limits-of-a-conversion" >}}).
- `GATLING_CONVERTER_JMETER_MAX_ENTRIES`, `GATLING_CONVERTER_LOADRUNNER_MAX_ENTRIES`, and
  `GATLING_CONVERTER_NEOLOAD_MAX_ENTRIES`: the most entries a zip uploaded to each tool may hold. See
  [Configure the converters and the compilation]({{< ref "/ai/server/configuration/conversions-and-limits#configure-the-converters-and-the-compilation" >}}).
- The model endpoint and the token budgets, under endpoint completion. See
  [Model endpoint and tokens]({{< ref "/ai/server/configuration/model-endpoint" >}}).

[Conversions and limits]({{< ref "/ai/server/configuration/conversions-and-limits" >}}) describes the other settings
that bound a conversion. `converters.formats` and `converters.porting_rules` have no setting.

## Next steps

- [Convert a test from your AI assistant]({{< ref "/ai/server/convert" >}}).
- [Understand what data leaves the server, and what it keeps]({{< ref "/ai/server/data-and-security" >}}).
