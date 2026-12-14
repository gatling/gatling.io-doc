{{- /* Markdown version of home-card.html: a list item linking the target's Markdown version, with the card text. */ -}}
{{- $title := .Get "title" -}}
{{- with .Get "subtitle" }}{{ $title = printf "%s: %s" $title . }}{{ end -}}
- [{{ $title }}]({{ partial "markdown/url.html" (dict "url" (.Get "url")) }}): {{ strings.TrimSpace .Inner }}
{{- /**/ -}}
