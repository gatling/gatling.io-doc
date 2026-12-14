{{- /*
  Markdown version of include-file.html: every file, a bold label then its content with its shortcodes rendered.
  A file is a resource of the page's bundle, or of a headless bundle next to it (includes/index.md).
*/ -}}
{{- $page := .Page -}}
{{- $blocks := slice -}}
{{- range $label, $path := .Inner | transform.Unmarshal -}}
  {{- $fragment := $page.Resources.Get $path -}}
  {{- if not $fragment -}}
    {{- with $page.GetPage (path.Dir $path) -}}
      {{- $fragment = .Resources.Get (path.Base $path) -}}
    {{- end -}}
  {{- end -}}
  {{- if not $fragment -}}
    {{- errorf "%s: include-file could not find %s" $.Position $path -}}
  {{- end -}}
  {{- $label := replaceRE "(?:[0-9]+-)?(.*)" "$1" $label -}}
  {{- $blocks = $blocks | append (printf "**%s**\n\n%s" $label (strings.TrimSpace $fragment.RenderShortcodes)) -}}
{{- end -}}
{{- /* A blank line first: a label right after a line of text would join its paragraph */ -}}
{{- partial "markdown/indent.html" (dict "shortcode" . "text" (printf "\n%s" (delimit $blocks "\n\n"))) -}}
