{{ with .Site.Params.docSearch }}
import docsearch from "@docsearch/js";

// https://docsearch.algolia.com/docs/api/#transformsearchclient
function debounce(func, wait) {
  let lastTimeout = null;
  return function (...args) {
    const that = this;
    return new Promise((resolve, reject) => {
      if (lastTimeout) {
        clearTimeout(lastTimeout);
      }
      lastTimeout = setTimeout(() => {
        lastTimeout = null;
        Promise.resolve(func.apply(that, args)).then(resolve).catch(reject);
      }, wait);
    });
  };
}

const docSearchToggle = document.getElementById("docSearchToggle");

const search = docsearch({
  appId: "{{ .appId }}",
  apiKey: "{{ .apiKey }}",
  container: "#docSearch",
  indices: ["{{ .indexName }}"],
  insights: true, // Optional, automatically send insights when user interacts with search results
  transformSearchClient: (searchClient: any) => ({
    ...searchClient,
    search: debounce(searchClient.search, 200)
  }),
  // Agent Studio agent; its prompt, model and index are set in the Algolia dashboard.
  askAi: {
    agentId: "{{ .askAi.agentId }}",
  },
  // The modal opens from our button, not DocSearch's hidden one: give the focus back to it.
  onClose: () => docSearchToggle.focus(),
});

docSearchToggle.addEventListener("click", () => search.open(), true);
{{ end }}
