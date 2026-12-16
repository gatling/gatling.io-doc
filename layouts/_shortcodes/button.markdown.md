{{- /* Markdown version of button.html: a link. */ -}}
{{- printf "[%s](%s)" (.Get "title" | plainify) (strings.TrimSpace .Inner) -}}
