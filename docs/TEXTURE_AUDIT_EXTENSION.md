# Texture quality management and regeneration closed loops in UltraTech

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Scope

The function is **Client Local** The texture audit flow, Applicable Minecraft 1.20.1 / Forge 47.4.4. It does not call any external API, does not call the intercepts, notes or resource package content.

- Default button: `K`;Relocks after " Texture Quality Check / Recording " can be searched in the " Control " interface for Minecraft.
- Storage Location: `<Game Directory>/texture_audit/`
- Database: `failed_textures.db` (SQLite)
- Original screenshot: `texture_audit/failed_textures/*.png`, saved at the current original resolution of the famebuffer.
- Thumbnails: `*_thumb.png` under the same directory for external audit;The original figure will not be scaled or overwritten.

## Workstream

1. Press `K` after pointing a star to a square.When the squares are not pointed, the system retreats to check the main hand item.
2. Client reads the particle texture used for the current rendering and intercepts the current rendering.
3. Locally inspired checking of areas and expectations
   - The pixel ladder is low: `Blur / Scanners`;
   - Average colour deviation too high: `Colour deviation`;
   - Full transparency pixels are overloaded RGB Residues: `Transparent channel abnormal`.
4. Only `texture_audit_events` statistical records are written when automatically judged to be eligible.
5. (b) Popup raw-style mini-interfaces when checking out;Players can adjust the problem type and fill out comments, and then confirm the entry.
6. The same texture already exists `To be Redo` Recording time, Confirms that the records will be updated, Problem, Remarks and indicators, Instead of creating a duplicate queue,.

> The "System Inconsistency" and the "System Unevenness" in the lens rendering do not have a reliable single image real value, and saves the player with the active selection in GUI to avoid local detector misjudgement of the art style.

## Database structure

`texture_records`: Main queue to do/redo/neglected.

| Fields | Annotations |
|---|---|
| `id` | Local log ID for command |
| `texture_id` | Current Render resource position for sprite |
| `texture_path` | Suggested resource package path, e.g., `assets/ultratech/textures/item/...png` |
| `screenshot_path` / `thumbnail_path` | Original PNG and Thumbnail Path |
| `issue_type` | `blur`, `color`, `transparency`, `distortion`, `style`, `other` |
| `player_note` | Player Comment, maximum 1024 characters |
| `status` | `pending`, `done`, `ignored` |
| Indicator columns | `sharpness`, `color_distance`, `transparent_leak_ratio` |
| Timebar | `created_at`, `updated_at`, Unix milliseconds |

`texture_audit_events`: A light audit history that is qualified, created and updated for subsequent statistics, does not contain hints or remote account information.

All database statements are bound by SQLite `PreparedStatement` parameters;Player notes, registrations and paths will not be collided in SQL.

## Command

These are the client instructions, which read the databases in this game directory:

```text
/texture_regen list
/texture_regen export
/texture_regen mark_done <id>
/texture_regen ignore <id>
```

- `list`: Show maximum 20 bar to be rerecorded.
- `export`: Generate JSON and CSV Present `texture_audit/exports/`, Include for application UltraTexture Studio Batch generated `ultratexture_prompt` Fields.
- `mark_done`: Marked after player manually replaces resource packs.
- `ignore`: Keep history but remove it from the waiting line.

## Closering with UltraTexture Studio

1. (b) Marking problems in games;
2. Run `/texture_regen export`;
3. Importing exported JSON/CSV into the UltraTexture Studio batch, using each `ultratexture_prompt` and the screenshot path as a reference for review;
4. Use `tools/texture_audit_bridge.py stage-replacement` After manual confirmation PNG Writing to Target Resource Package;
5. Recheck the resource after reloading (`F3 + T`) in the game;Confirm correct after `/texture_regen mark_done <id>`.

The design will not cover the mod JAR or original resources without being identified, avoiding damage to the installation and signature assets.

## Configure

Forge generates:

```text
config/ultratech_texture_audit.toml
```

Arguable parameters include switches, the size of the transcapable centre sampling, minimum clarity, maximum colour deviation, transparent RGB residue thresholds and whether automatic eligible events are recorded.See, for example, `docs/ultratech_texture_audit.toml.example`.
