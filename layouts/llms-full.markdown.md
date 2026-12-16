{{- /*
  llms-full.txt: the llms page's header, then the Markdown version of every page llms.txt lists, in the same order.
*/ -}}
{{- $llms := site.GetPage "/llms" -}}
{{- if not $llms -}}
  {{- errorf "%s: llms-full needs the llms page, content/llms.md" .File.Path -}}
{{- end -}}
{{- $blocks := slice (printf "# %s" $llms.Title) (printf "> %s" $llms.Description) (strings.TrimSpace $llms.RenderShortcodes) -}}
{{- range partial "markdown/llms-sections.html" $llms -}}
  {{- range .pages -}}
    {{- $blocks = $blocks | append (printf "---\n\n%s" (partial "markdown/page.html" .)) -}}
  {{- end -}}
{{- end -}}
{{- delimit $blocks "\n\n" }}
