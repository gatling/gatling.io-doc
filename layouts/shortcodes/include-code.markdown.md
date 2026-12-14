{{- /* Markdown version of include-code.html: every language, a bold label then a fenced block, in tab order. */ -}}
{{- $snippets := partial "shortcodes/include-code.html" . -}}
{{- $single := eq (len $snippets.code) 1 -}}
{{- $blocks := slice -}}
{{- range $snippets.languages -}}
  {{- $content := index $snippets.code . | strings.TrimSpace -}}
  {{- $block := "" -}}
  {{- if eq $content "NOT SUPPORTED" -}}
    {{- $block = "Not supported by Gatling JS." -}}
  {{- else if strings.HasPrefix $content "INFO:" -}}
    {{- $block = partial "markdown/alert.html" (dict "type" "info" "text" (partial "markdown/refs.html" (dict "page" $.Page "text" (strings.TrimPrefix "INFO:" $content)))) -}}
  {{- else -}}
    {{- $block = partial "markdown/fence.html" (dict "code" (index $snippets.code .) "lang" .) -}}
  {{- end -}}
  {{- if not $single -}}
    {{- $block = printf "**%s**\n\n%s" (index $snippets.labels . | default .) $block -}}
  {{- end -}}
  {{- $blocks = $blocks | append $block -}}
{{- end -}}
{{- /* A blank line first: a label right after a line of text would join its paragraph */ -}}
{{- printf "\n%s" (delimit $blocks "\n\n") -}}
