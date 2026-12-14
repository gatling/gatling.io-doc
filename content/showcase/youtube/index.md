---
title: youtube
description: An embedded YouTube video.
---

An embedded YouTube video, from `youtube-nocookie.com` when the site configuration sets `privacy.youTube.privacyEnhanced`.
The Markdown version of the page links to the video.

## Parameters

| Parameter          | Description                                                          |
|--------------------|----------------------------------------------------------------------|
| `id`, or 1st       | ID of the video: the `v` parameter of its URL                        |
| `title`            | Title of the frame, and text of the link in the Markdown version     |
| `autoplay`         | `true` to start the video when the page opens                        |

## Source

```markdown
{{</* youtube id="jYPc6lwBAAQ" title="Deploy a simulation to Gatling Enterprise Edition" */>}}
```

## Examples

{{< youtube id="jYPc6lwBAAQ" title="Deploy a simulation to Gatling Enterprise Edition" >}}
