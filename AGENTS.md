# Unofficial AoTD fork

Never create or submit a pull request to any upstream AoTD repository, including Kaysaar's original projects. This applies to draft and automated pull requests as well.

- Keep upstream read-only. Fetch and compare changes as needed.
- Work on the single `master` branch of `mordzerat/Kaysaar-AshLib`. Push commits, tags and releases only to this fork.
- Label documentation and releases as unofficial forks. Credit Kaysaar for the original work.

## Release checks

- Keep source in `src/`, standalone tests in `tests/` and the runtime JAR in `jars/`. Keep IDE settings and local dependencies out of Git.
- Build with Mikohime's JDK targeting Java 17. Keep xCORE optional and outside the JAR. Run tests with and without xCORE.
- Match the version in `mod_info.json`, the version checker file and the README. Keep the mod ID, runtime JAR path and update URLs stable.
- Run `python tools/verify.py` before committing. Verify the full mod ZIP with the same command and the ZIP path. Publish the ZIP and `SHA256SUMS.txt` under a `vMAJOR.MINOR.PATCH` tag.
