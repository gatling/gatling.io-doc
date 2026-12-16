{{- /* Markdown version of home-link.html: a list item linking the target's Markdown version. */ -}}
- [{{ strings.TrimSpace .Inner }}]({{ partial "markdown/url.html" (dict "url" (.Get "url")) }})
{{- /**/ -}}
