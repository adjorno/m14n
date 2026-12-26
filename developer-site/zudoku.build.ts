import type { ZudokuBuildConfig } from "zudoku";

type Parameter = { required?: boolean; example?: unknown; schema?: { default?: unknown } };
type Operation = { parameters?: Parameter[] };

const fillIn = (parameter: Parameter): Parameter =>
  parameter.required
    ? { ...parameter, schema: { ...parameter.schema, default: parameter.schema?.default ?? parameter.example } }
    : parameter;

const config: ZudokuBuildConfig = {
  processors: [
    // Zudoku fills in only default values. Without this, the first test request would be empty.
    async ({ schema }) => ({
      ...schema,
      paths: Object.fromEntries(
        Object.entries(schema.paths ?? {}).map(([path, operations]) => [
          path,
          Object.fromEntries(
            Object.entries(operations as Record<string, Operation>).map(([method, operation]) => [
              method,
              { ...operation, parameters: operation.parameters?.map(fillIn) },
            ]),
          ),
        ]),
      ),
    }),
  ],
};

export default config;
