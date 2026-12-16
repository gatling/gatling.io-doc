const mode = document.getElementById('mode');
if (mode !== null) {
  const root = document.documentElement;
  window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', event => {
    root.setAttribute('data-bs-theme', event.matches ? 'dark' : 'light');
  })
  mode.addEventListener('click', () => {
    const theme = root.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
    root.setAttribute('data-bs-theme', theme);
    localStorage.setItem('theme', theme);
  });
  root.setAttribute('data-bs-theme', localStorage.getItem('theme') === 'dark' ? 'dark' : 'light');
}
