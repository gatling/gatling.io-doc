# Gatling documentation

## Prerequisites

You need [Go](https://golang.org/doc/install), [Hugo](https://gohugo.io/getting-started/installing/), and [DartSass](https://sass-lang.com) installed.

E.g. on a Mac with Homebrew:

```console
brew install go
brew install hugo
brew trust dart-lang/dart
brew install sass/sass/sass
```

## Installation

Either way, once launched, you can visit at [http://localhost:1313](http://localhost:1313)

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
hugo mod get -u
hugo mod npm pack
npm install
hugo server
```

The [check validators page](content/concepts/checks/validators.md) will only work properly if you also build the WebAssembly module. You need [Oracle GraalVM](https://www.graalvm.org/downloads/) (GraalVM Community lacks WebAssembly support) and [Binaryen](https://github.com/WebAssembly/binaryen) in the `PATH`, then run `sbt --server checksWasm/buildChecksWasm`.

## Troubleshooting

### Invalid version: unknown revision

In case of issues such as:

```
go: github.com/gatling/gatling.io-doc-theme@v0.0.0-20240222160400-c0fbf7866574: invalid version: unknown revision c0fbf7866574
```

In the file `go.mod`, in the last line (with the `require` keyword), replace the hash with `main`:

```diff
 module github.com/gatling/gatling

 go 1.21

-require github.com/gatling/gatling.io-doc-theme v0.0.0-20240220083005-6f637476df1d // indirect
+require github.com/gatling/gatling.io-doc-theme main // indirect
```

Then, run `hugo mod get -u`.

### Template for shortcode "img" not found

In case of issues such as:

```
failed to extract shortcode: template for shortcode "img" not found
```

Run `hugo mod clean`.

### Update Hugo

If you continue to encounter errors, check your installation of Hugo is up-to-date and that you are using the
**extended** edition.

Check the [official documentation](https://gohugo.io/installation/) for all the details.
