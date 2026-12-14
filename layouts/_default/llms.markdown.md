{{- /*
  llms.txt (https://llmstxt.org/), rendered from the site's llms page: its title, description and content, then a
  section of links per top-level section, in sidebar order (see markdown/llms-sections.html).
*/ -}}
{{- $blocks := slice (printf "# %s" .Title) (printf "> %s" .Description) (strings.TrimSpace .RenderShortcodes) -}}
{{- range partial "markdown/llms-sections.html" . -}}
  {{- $links := slice -}}
  {{- range .pages -}}
    {{- $links = $links | append (partial "markdown/link.html" .) -}}
  {{- end -}}
  {{- $blocks = $blocks | append (printf "## %s\n\n%s" .title (delimit $links "\n")) -}}
{{- end -}}
{{- delimit $blocks "\n\n" }}
