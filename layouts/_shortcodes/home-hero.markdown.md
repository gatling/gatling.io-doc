{{- /* Markdown version of home-hero.html: the page title, tagline and lead. */ -}}
# {{ .Get "title" }}
{{- with .Get "tagline" }}{{ printf "\n\n%s" . }}{{ end }}
{{- with strings.TrimSpace .Inner }}{{ printf "\n\n%s" . }}{{ end -}}
