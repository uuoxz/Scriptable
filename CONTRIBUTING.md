# Contributing

Report bugs with the Android version, app version, reproduction steps and a minimal script or redacted log. Do not include private files, credentials, signing keys or personal data.

Keep changes focused and test affected behavior. Run `npm run test:focused`, `npm run test:api`, `npm test` and relevant Android tests. See [test status](docs/test-status.md) for existing limitations. Browser tests cannot establish native Compose or Android widget behavior.

Do not remove failing tests just to obtain a green result. Document Android-only restrictions and any compatibility changes. Preserve upstream copyright and license notices. Do not commit APKs, generated reports, caches, signing material or local SDK configuration. Contributions to original project code are under MIT.
