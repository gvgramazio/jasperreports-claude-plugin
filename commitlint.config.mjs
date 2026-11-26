export default {
  extends: ["@commitlint/config-conventional"],
  defaultIgnores: false,
  rules: {
    "body-max-line-length": [0],
    "footer-max-line-length": [0],
    "scope-case": [2, "always", "kebab-case"],
  },
};
