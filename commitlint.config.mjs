export default {
  extends: ["@commitlint/config-conventional"],
  defaultIgnores: false,
  rules: {
    "scope-case": [2, "always", "kebab-case"],
  },
};
