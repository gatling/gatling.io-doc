{{- /* Markdown version of youtube.html: a link to the video. */ -}}
{{- printf "[%s](https://www.youtube.com/watch?v=%s)" (.Get "title" | default "YouTube video") (.Get "id" | default (.Get 0)) -}}
