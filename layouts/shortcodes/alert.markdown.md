{{- /* Markdown version of alert.html: a GitHub-style alert. */ -}}
{{- partial "markdown/indent.html" (dict "shortcode" . "text" (partial "markdown/alert.html" (dict "type" (.Get 0) "text" .InnerDeindent))) -}}
