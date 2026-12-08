{{- /*
  Markdown version of check-validator.html. The validator is an interactive form running Gatling's checks compiled to
  WebAssembly, so the Markdown points to the live page instead: an agent reading it can send its user there.
*/ -}}
{{- $validators := dict
  "regex" (dict "name" "regex" "expression" "a pattern" "input" "a sample response body")
  "jsonPath" (dict "name" "JsonPath" "expression" "an expression" "input" "a sample JSON payload")
  "jmesPath" (dict "name" "JMESPath" "expression" "an expression" "input" "a sample JSON payload")
-}}
{{- $type := .Get "type" -}}
{{- $validator := index $validators $type -}}
{{- if not $validator -}}
  {{- errorf "%s: check-validator type must be one of regex, jsonPath, jmesPath, got %q" .Position $type -}}
{{- end -}}
{{- $url := printf "%s#%s" (.Page.OutputFormats.Get "html").Permalink (lower $type) -}}
> [!TIP]
> Interactive {{ $validator.name }} validator, running Gatling's own engine in the browser: open {{ $url }} to test {{ $validator.expression }} against {{ $validator.input }}.
{{- /**/ -}}
