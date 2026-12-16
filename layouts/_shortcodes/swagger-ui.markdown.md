{{- /* Markdown version of swagger-ui.html: a link to the OpenAPI document the HTML version renders. */ -}}
{{- if not (.Page.Param "swagger-ui") -}}
  {{- errorf "Cannot use swagger-ui shortcode without swagger-ui parameter in the front matter." -}}
{{- end -}}
{{- printf "[OpenAPI document](%s)" (.Get "src") -}}
