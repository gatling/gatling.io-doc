# Gatling documentation

## Prerequisites

You need [Hugo](https://gohugo.io/getting-started/installing/), [DartSass](https://sass-lang.com) and [Node.js](https://nodejs.org/) installed.

E.g. on a Mac with Homebrew:

```console
brew install hugo
brew install node
brew trust dart-lang/dart
brew install sass/sass/sass
```

## Installation

Either way, once launched, you can visit at [http://localhost:1313](http://localhost:1313)

Served locally, the site starts its menu with a Shortcodes section: every shortcode, with its parameters, its source and how it renders. Production builds leave it out.

### Docker-compose

This project provides a `docker-compose.yml` configuration

```console
docker-compose up
```

### Local

```console
./bin/entrypoint.sh
```

Or manually:

```console
npm install
hugo server
```

The [check validators page](content/concepts/checks/validators.md) will only work properly if you also build the WebAssembly module. You need [Oracle GraalVM](https://www.graalvm.org/downloads/) (GraalVM Community lacks WebAssembly support) and [Binaryen](https://github.com/WebAssembly/binaryen) in the `PATH`, then run `sbt --server checksWasm/buildChecksWasm`.

## Troubleshooting

### Update Hugo

If you continue to encounter errors, check your installation of Hugo is up-to-date and that you are using the
**extended** edition.

Check the [official documentation](https://gohugo.io/installation/) for all the details.
