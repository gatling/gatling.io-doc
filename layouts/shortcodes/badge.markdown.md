{{- /* Markdown version of badge.html: the badge's text, in bold. */ -}}
{{- printf "**%s**" (strings.TrimSpace .Inner | default (.Get 1)) -}}
