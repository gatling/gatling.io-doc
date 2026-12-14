{{- /* Markdown version of arcade.html: a link to the interactive demo. */ -}}
{{- $id := .Get "id" -}}
{{- if not $id -}}
  {{- errorf "%s: missing id" .Position -}}
{{- end -}}
{{- printf "[%s](https://demo.arcade.software/%s)" (.Get "title" | default "Interactive demo") $id -}}
