# UltraTech Codex Project

Use the installed `ultratech-forge-1-20-1` skill for all mod work.

- Target only Minecraft 1.20.1, Forge 47.4.4, Java 17, and Parchment 2023.06.26-1.20.1.
- Read existing `content/`, `registry/`, DataGen, and nearest working implementation before changing code. Do not infer APIs or import Fabric/Yarn patterns.
- Preserve the staged industrial progression, energy/FloPS separation, existing `DeferredRegister` registries, and DataGen-first bulk-content workflow.
- Run `scripts/check-forge-env.ps1` from the installed skill before work. Use `runData`, `build`, and `runClient` according to the change surface; report evidence and residual risk.
- This checkout uses Git partial clone/sparse checkout. Before judging a missing non-source resource, inspect `git sparse-checkout list` and fetch the relevant path.
