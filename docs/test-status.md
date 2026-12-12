# Test status

Build 29: 31 focused Node tests passed; 731/731 API entries; 598,798 pure Java model assertions; Kotlin and Java parser checks passed. Full Node suite remains 117 passed / 56 failed. Native compilation and device playback not verified. See [preview-testing.md](preview-testing.md).

Build 26 frame transport update:

- Focused Node suite: 22 passing tests (12 HomeWidget tests). Large frame transport is tested with synthetic base64 and a mocked native compaction endpoint.
- API inventory: 731/731.
- Actual MP4 conversion and generated JavaScript syntax checked.
- Native Android compilation and launcher checks have not been performed for this update.

Previous baseline:

Build 25 source cleanup, December 2026.

- Focused Node suite: 19 passing tests.
- API inventory: 731 of 731 entries present; this is not full iOS behavioral compatibility.
- Full Node suite rerun after cleanup: 107 passed, 56 failed. The environment lacks `@napi-rs/canvas`. The old demo suite additionally expects the original 20 examples rather than the expanded library and retains upstream expectations predating localization. These failures remain visible; the full suite is not a release gate that has passed.
- Native Android compilation, signing and device checks were not performed for this cleanup.
- The remaining legacy browser assets and tests are retained for runtime development; they are not native UI validation.
