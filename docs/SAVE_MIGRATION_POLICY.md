# UltraTech Save Migration Policy

UltraTech 2.0.0-demo preserves existing worlds whenever a compatible
translation is possible.

- Player research and blueprint SavedData use a root `data_version`.
- Research and blueprint terminals use `ultratech_data_version` in their block
  entity NBT.
- Version 0 data is read with documented camelCase and legacy energy aliases,
  then saved in the current snake_case schema.
- Registry renames must use Forge missing-mapping remaps and retain the old
  mapping through the next major version.
- A migration is accepted only after the active-research, completed-research,
  active-blueprint, machine-cache, resource-reload, and exit/rejoin samples
  survive a save/load round trip.
