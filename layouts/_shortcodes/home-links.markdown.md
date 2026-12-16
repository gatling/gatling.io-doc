{{- /* Markdown version of home-links.html: the label, then the links as a list. */ -}}
{{- with .Get "label" }}{{ printf "%s\n\n" . }}{{ end -}}
{{- strings.TrimSpace .Inner -}}
