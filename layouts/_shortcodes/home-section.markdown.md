{{- /* Markdown version of home-section.html: a heading, its text, then the cards as a list. */ -}}
{{- with .Get "title" }}{{ printf "## %s\n\n" . }}{{ end -}}
{{- with .Get "text" }}{{ printf "%s\n\n" . }}{{ end -}}
{{- strings.TrimSpace .Inner -}}
