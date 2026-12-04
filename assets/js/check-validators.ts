// Interactive validators for check expressions, rendered by the check-validator shortcode.
//
// Checks run in the browser, with the actual Gatling implementations compiled to WebAssembly with GraalVM native-image
// (assets/wasm/gatling-checks.{js,wasm}). gatling-checks.js is the GraalVM-generated glue: it defines `GraalVM` on
// globalThis. Starting the VM exports the Java class io.gatling.studio.Checks in vm.exports.

type CheckType = "regex" | "jsonPath" | "jmesPath";

interface Checks {
  // one array of groups (group 0 = whole match, null for groups that didn't participate) per match
  regex(pattern: string, input: string): (string | null)[][];
  // one JSON value per match
  jsonPath(pattern: string, input: string): string[];
  // the JSON result
  jmesPath(pattern: string, input: string): string;
}

declare global {
  // eslint-disable-next-line no-var
  var GraalVM: {
    Config: new () => object;
    run(args: string[], config: object): Promise<{ exports: any }>;
  };
}

const loadChecks = async (glueUrl: string, wasmUrl: string): Promise<Checks> => {
  await import(glueUrl);
  const vm = await globalThis.GraalVM.run([], Object.assign(new globalThis.GraalVM.Config(), { wasm_path: wasmUrl }));
  return new vm.exports.io.gatling.studio.Checks();
};

const format = (result: string | string[] | (string | null)[][]): string =>
  Array.isArray(result)
    ? result.map((match) => (typeof match === "string" ? match : JSON.stringify(match))).join("\n")
    : result;

// Java exceptions are thrown as Java objects, not JS Errors
const formatError = (e: any): string => (typeof e?.getMessage === "function" ? String(e.getMessage()) : String(e));

const initValidators = (validators: HTMLElement[], checks: Promise<Checks>) => {
  for (const validator of validators) {
    const type = validator.dataset.checkType as CheckType;
    const input = validator.querySelector<HTMLTextAreaElement>(".check-validator-input")!;
    const expression = validator.querySelector<HTMLInputElement>(".check-validator-expression")!;
    const output = validator.querySelector<HTMLTextAreaElement>(".check-validator-output")!;

    const showResult = (value: string, invalid: boolean) => {
      output.value = value;
      output.classList.toggle("is-invalid", invalid);
      expression.setAttribute("aria-invalid", String(invalid));
    };

    const run = async () => {
      let loadedChecks: Checks;
      try {
        loadedChecks = await checks;
      } catch (e) {
        showResult(`The validation engine could not be loaded, try reloading the page.\n${formatError(e)}`, true);
        return;
      }
      try {
        showResult(format(loadedChecks[type](expression.value, input.value)), false);
      } catch (e) {
        showResult(`ERROR: ${formatError(e)}`, true);
      }
    };

    input.addEventListener("input", run);
    expression.addEventListener("input", run);
    run();
  }
};

// Module scripts run once per URL, even if the shortcode includes this script several times
const validators = [...document.querySelectorAll<HTMLElement>(".check-validator")];
const { glueUrl, wasmUrl } = validators[0]?.dataset ?? {};
if (glueUrl && wasmUrl) {
  initValidators(validators, loadChecks(glueUrl, wasmUrl));
}

export {};
