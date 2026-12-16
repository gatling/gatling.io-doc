// Source: https://github.com/thuliteio/doks-core/blob/v1.9.4/assets/js/basiclightbox.js
// Source: https://github.com/electerious/basicLightbox/issues/10#issuecomment-346898146
import * as basicLightbox from "basiclightbox";

let lightboxOpen = false;

// gatling: one listener on the links the img shortcode puts around its images, which upstream does not have
document.addEventListener("click", (event) => {
  const link = event.target.closest("a.lightbox");
  // gatling: with a modifier key, the browser opens the image in a new tab or window
  if (link === null || event.ctrlKey || event.metaKey || event.shiftKey) {
    return;
  }
  event.preventDefault();

  // gatling: a double-click, or Enter on the link that keeps the focus, reaches it again while its image is open
  if (lightboxOpen) {
    return;
  }

  // gatling: a new image rather than a copy of the one in the page, which can still be its blurred preview
  const image = document.createElement("img");
  image.src = link.href;
  image.alt = link.querySelector("img").alt;
  const content = document.createElement("div");
  content.append(image);

  const handleEscapeKey = (event) => {
    if (event.key === "Escape") {
      instance.close();
    }
  };

  const instance = basicLightbox.create(content, {
    onShow: () => {
      lightboxOpen = true;
      document.addEventListener("keydown", handleEscapeKey);
    },
    onClose: () => {
      lightboxOpen = false;
      document.removeEventListener("keydown", handleEscapeKey);
    },
  });

  instance.show();
});
