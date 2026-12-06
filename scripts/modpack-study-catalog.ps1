$ErrorActionPreference = "Stop"

function Get-UltraTechModpackStudyProfile {
    param([Parameter(Mandatory = $true)][string]$Category)

    $profiles = @{
        gregtech_longform = [ordered]@{
            progression_pattern = "Long-form capability gates turn established materials into standardized, parallel factory work instead of replacing a tier with one expensive craft."
            recipe_pattern = "Use intermediate depth only when it creates a durable machine, batch, recovery, or infrastructure decision."
            ux_pattern = "Show the first viable machine, its first consumer, and the old bottleneck replaced at each transition."
            failure_pattern = "Reject hidden prerequisite chains and hand-crafted repetition that has no early automation exit."
            adopted_rule = "idea_gated_parallelization"
            rejected_rule = "reject_hidden_tier_knowledge"
            stage_band = @(1, 30)
            recipe_archetypes = @("standard_components", "precision_materials", "multiblock_startup")
            industrial_routes = @("standard_parts_backbone", "precision_campus", "large_scale_infrastructure")
            milestones = @("M2", "M4", "M6")
        }
        factory_automation = [ordered]@{
            progression_pattern = "Automation capacity, throughput, and stable logistics are treated as capability gates rather than optional optimizations."
            recipe_pattern = "Prefer compact production cells that later expand through batching, parallel lanes, buffers, and controlled returns."
            ux_pattern = "Every production line needs an explicit source, consumer, throughput constraint, and observable output-full state."
            failure_pattern = "Reject opaque throughput loss, silent voiding, and single-use machines with no visible factory role."
            adopted_rule = "idea_factory_feedback_contract"
            rejected_rule = "reject_silent_logistics_loss"
            stage_band = @(4, 22)
            recipe_archetypes = @("mineral_beneficiation", "standard_components", "circular_recovery")
            industrial_routes = @("mechanical_foundation", "mineral_to_metal", "circular_reclamation")
            milestones = @("M1", "M3", "M4")
        }
        expert_crossmod = [ordered]@{
            progression_pattern = "Parallel domains remain meaningful when a visible convergence project converts their outputs into a new capability."
            recipe_pattern = "Use cross-domain intermediates to create choice and integration, not to hide unrelated prerequisite chains."
            ux_pattern = "Surface the required domain, first missing input, alternative route, and convergence target in the same player-facing view."
            failure_pattern = "Reject arbitrary cross-domain locks, duplicated grind, and guidance that disagrees with the active recipe."
            adopted_rule = "idea_visible_domain_convergence"
            rejected_rule = "reject_arbitrary_crossmod_lock"
            stage_band = @(8, 26)
            recipe_archetypes = @("chlor_alkali_polymer", "industrial_gas_synthesis", "domain_infusion")
            industrial_routes = @("electrochemical_polymer", "gas_and_catalyst", "three_domain_infusion")
            milestones = @("M3", "M4", "M5")
        }
        hard_survival = [ordered]@{
            progression_pattern = "Environmental pressure is valuable only while it creates a readable preparation, shelter, or renewable-resource decision."
            recipe_pattern = "Early recipes should transform scarce natural inputs into renewable industrial feedstocks before scaling complexity."
            ux_pattern = "Expose hazards, preparation requirements, and the recovery action before a player loses a production line."
            failure_pattern = "Reject irreversible early traps, unexplained attrition, and hazards with no practical mitigation route."
            adopted_rule = "idea_recoverable_survival_pressure"
            rejected_rule = "reject_irreversible_early_trap"
            stage_band = @(1, 12)
            recipe_archetypes = @("raw_material_preparation", "biofuel_biorefinery", "steam_cycle")
            industrial_routes = @("mechanical_foundation", "biobased_industry", "thermal_logistics")
            milestones = @("M1", "M2")
        }
        sky_resource_constrained = [ordered]@{
            progression_pattern = "Finite starting resources become renewable through deliberate loops, then scale through automation and containment."
            recipe_pattern = "Every constrained input needs a visible bootstrap, a renewable route, and a controlled waste or recycling outlet."
            ux_pattern = "Show which loop is currently blocked and whether the block is material, energy, storage, or machine capacity."
            failure_pattern = "Reject one-time resources, irreversible voiding, and progression that depends on undocumented reset behavior."
            adopted_rule = "idea_resource_loop_visibility"
            rejected_rule = "reject_unrecoverable_resource_sink"
            stage_band = @(3, 20)
            recipe_archetypes = @("mineral_beneficiation", "circular_recovery", "ae2_factory_network")
            industrial_routes = @("mineral_to_metal", "circular_reclamation", "ae2_factory_fabric")
            milestones = @("M1", "M3", "M4")
        }
        space_endgame = [ordered]@{
            progression_pattern = "Exploration and terminal infrastructure should unlock a distinct capability while retaining logistics, power, cooling, and research obligations."
            recipe_pattern = "Late-game construction must consume mature production batches and preserve a recovery or maintenance path."
            ux_pattern = "Present launch, destination, payload, return, and next infrastructure requirement as one navigable objective."
            failure_pattern = "Reject terminal crafts that collapse prior infrastructure or strand players without a return and recovery route."
            adopted_rule = "idea_infrastructure_backed_exploration"
            rejected_rule = "reject_terminal_single_craft"
            stage_band = @(20, 30)
            recipe_archetypes = @("nuclear_fuel_cycle", "cryogenic_superconducting", "endgame_materials")
            industrial_routes = @("nuclear_material_cycle", "cryogenic_field_infrastructure", "cosmic_materials")
            milestones = @("M5", "M6")
        }
    }

    if (-not $profiles.ContainsKey($Category)) {
        throw "Unknown modpack study category: $Category"
    }
    return $profiles[$Category]
}

function Get-UltraTechModpackStudyCatalog {
    $rows = @'
category|id|name|source|collection_mode|evidence_grade|study_lens
gregtech_longform|gtnh|GT New Horizons|https://github.com/GTNewHorizons/GT-New-Horizons-Modpack.git|github_sparse|A|long_form_stage_gates
gregtech_longform|nomifactory_ceu|Nomifactory CEu|https://github.com/Nomifactory/Nomifactory.git|github_sparse|A|factory_scaling
gregtech_longform|monifactory|Monifactory|https://github.com/ThePansmith/Monifactory.git|github_sparse|A|modern_balance
gregtech_longform|gtcp_modern|GregTech Community Pack Modern|https://github.com/GregTechCEu/GregTech-Modern-Community-Pack.git|github_sparse|A|modern_gtceu
gregtech_longform|terrafirmagreg_modern|TerraFirmaGreg Modern|https://github.com/TerraFirmaGreg-Team/Modpack-Modern.git|github_sparse|A|survival_to_industry
gregtech_longform|star_technology|Star Technology|https://github.com/StarT-Dev-Team/Star-Technology.git|github_sparse|A|space_progression
gregtech_longform|sky_of_grind|Sky of Grind|https://github.com/MaGeBZz/Sky-Of-Grind.git|github_sparse|A|resource_loops
gregtech_longform|supersymmetry|Supersymmetry|https://www.curseforge.com/minecraft/modpacks/supersymmetry|public_distribution|B|chemistry_and_scale
gregtech_longform|gregtech_vr_edition|GregTech VR Edition|https://modrinth.com/modpack/gregtech-vr-edition|public_distribution|B|modern_gt_compatibility
gregtech_longform|gregtech_pack_forge|GregTech Pack Forge|https://modrinth.com/modpack/gregtech-pack-forge|public_distribution|B|compact_gt_progression
gregtech_longform|gt6_pack|GT6 Pack|https://www.curseforge.com/minecraft/modpacks/gt6-pack|public_distribution|B|legacy_gregtech_constraints
gregtech_longform|gregtech_ceu_optimization|GregTechCEU Modern with Optimization|https://modrinth.com/modpack/gregtech-ceu-with-optimization|public_distribution|B|modern_performance_constraints
gregtech_longform|operation_gregtech_to_space|Operation GregTech to Space|https://modrinth.com/modpack/operation-gregtech-to-space|public_distribution|B|space_bound_gt
gregtech_longform|crafted_madness_modern_era|Crafted Madness Modern Era|https://modrinth.com/modpack/crafted-madness-modern-era|public_distribution|B|modern_industrial_convergence
gregtech_longform|angel_tech_greg_age|Angel Tech The Greg Age|https://modrinth.com/modpack/angel-tech-the-greg-age|public_distribution|B|age_transition
gregtech_longform|most_technological_experience|The Most Technological Experience|https://modrinth.com/modpack/the-most-technological-experience|public_distribution|B|technology_density
gregtech_longform|technologically_advanced_survival|Technologically Advanced Survival|https://modrinth.com/modpack/technologically-advanced-survival|public_distribution|B|survival_technology_transition
gregtech_longform|qilby_industries|Qilby Industries|https://modrinth.com/modpack/qilby-industries|public_distribution|B|industrial_identity
gregtech_longform|meatballcraft|MeatballCraft|https://www.curseforge.com/minecraft/modpacks/meatballcraft|public_distribution|B|long_form_system_interleaving
gregtech_longform|technological_journey|Technological Journey|https://www.curseforge.com/minecraft/modpacks/technological-journey|public_distribution|B|technology_gating
gregtech_longform|gregblock|GregBlock|https://www.curseforge.com/minecraft/modpacks/gregblock|public_distribution|B|sky_gt_batching
gregtech_longform|gregblock_2|GregBlock 2|https://www.curseforge.com/minecraft/modpacks/gregblock-2|public_distribution|B|branching_gt_routes
gregtech_longform|ftb_interactions|FTB Interactions|https://www.feed-the-beast.com/modpacks/64-ftb-interactions|public_distribution|B|domain_interactions
gregtech_longform|ftb_continuum|FTB Continuum|https://www.feed-the-beast.com/modpacks/73-ftb-continuum|public_distribution|B|expert_automation
gregtech_longform|age_of_engineering|Age of Engineering|https://www.curseforge.com/minecraft/modpacks/age-of-engineering|public_distribution|B|age_locked_factories
gregtech_longform|per_fabrica_ad_astra|Per Fabrica Ad Astra|https://modrinth.com/modpack/per-audacia-ad-astra|public_distribution|B|factory_to_space
gregtech_longform|nomifactory|Nomifactory|https://www.curseforge.com/minecraft/modpacks/nomifactory|public_distribution|B|automation_first
gregtech_longform|omnifactory|Omnifactory|https://www.curseforge.com/minecraft/modpacks/omnifactory|public_distribution|B|resource_to_factory
gregtech_longform|terrafirmagreg|TerraFirmaGreg|https://www.curseforge.com/minecraft/modpacks/terrafirmagreg|public_distribution|B|material_staging
gregtech_longform|greedycraft|GreedyCraft|https://www.curseforge.com/minecraft/modpacks/greedycraft|public_distribution|B|large_pack_integration
gregtech_longform|multiblock_madness|Multiblock Madness|https://www.curseforge.com/minecraft/modpacks/multiblock-madness|public_distribution|B|multiblock_escalation
gregtech_longform|winter_rescue|The Winter Rescue|https://www.curseforge.com/minecraft/modpacks/the-winter-rescue|public_distribution|B|survival_industrial_recovery
gregtech_longform|ftb_infinity_evolved|FTB Infinity Evolved|https://www.feed-the-beast.com/modpacks/18-ftb-infinity-evolved|public_distribution|B|legacy_expert_gates
gregtech_longform|enigmatica_2_expert|Enigmatica 2 Expert|https://github.com/EnigmaticaModpacks/Enigmatica2Expert.git|github_sparse|A|parallel_expert_routes
gregtech_longform|divine_journey_2|Divine Journey 2|https://github.com/Divine-Journey-2/Divine-Journey-2.git|github_sparse|A|long_form_convergence
factory_automation|feed_the_factory|Feed the Factory|https://github.com/vinni57/feed-the-factory.git|github_sparse|A|production_contracts
factory_automation|create_arcane_engineering|Create Arcane Engineering|https://github.com/CoolerGangster/Create-Arcane-Engineering.git|github_sparse|A|automation_magic_boundary
factory_automation|create_advanced_industries|Create Advanced Industries|https://github.com/omgimanerd/create-advanced-industries.git|github_sparse|A|manufacturing_layers
factory_automation|create_above_and_beyond|Create Above and Beyond|https://www.curseforge.com/minecraft/modpacks/create-above-and-beyond|public_distribution|B|chaptered_factory_growth
factory_automation|create_prepare_to_dye|Create Prepare to Dye|https://modrinth.com/modpack/create-prepare-to-dye|public_distribution|B|automation_learning_curve
factory_automation|create_aeronautic|Create Aeronautic|https://modrinth.com/modpack/createaeronautic|public_distribution|B|mobile_factory_constraints
factory_automation|create_ultimate_selection|Create Ultimate Selection|https://modrinth.com/modpack/create-ultimate-selection|public_distribution|B|selection_based_factory_goals
factory_automation|create_ultimate_selection_2|Create Ultimate Selection 2|https://modrinth.com/modpack/create-ultimate-selection-2|public_distribution|B|late_create_scale
factory_automation|create_factory_floor|Create Factory Floor|https://modrinth.com/modpack/create-factory-floor|public_distribution|B|factory_floor_layout
factory_automation|factory_revival|Factory Revival|https://modrinth.com/modpack/factory-revival|public_distribution|B|industrial_rebuild
factory_automation|jaffa_factory_2|Jaffa Factory 2|https://modrinth.com/modpack/jaffa-factory-2|public_distribution|B|guided_factory_growth
factory_automation|create_rising_factory|Create Rising Factory|https://modrinth.com/modpack/create-rising-factory|public_distribution|B|vertical_factory_scaling
factory_automation|create_mechanical_factory|Create Mechanical Factory|https://modrinth.com/modpack/create-mechanical-factory|public_distribution|B|machine_role_clarity
factory_automation|create_expanded_factory|Create Expanded Factory|https://modrinth.com/modpack/create-expanded-factory|public_distribution|B|factory_expansion
factory_automation|vuur_create_factory|Vuur Create Factory|https://modrinth.com/modpack/vuur-create-factory|public_distribution|B|industrial_flow
factory_automation|factoryland|Create FactoryLand Industrial Revolution|https://modrinth.com/modpack/factoryland|public_distribution|B|factory_territory_growth
factory_automation|project_create_2|Project Create 2|https://modrinth.com/modpack/project-create-2|public_distribution|B|project_based_automation
factory_automation|neoindustrial|NeoIndustrial|https://modrinth.com/modpack/neoindustrial|public_distribution|B|modern_industry
factory_automation|industrial_odyssey|Industrial Odyssey|https://modrinth.com/modpack/industrial-odyssey|public_distribution|B|industrial_exploration
factory_automation|techindustry|Techindustry|https://modrinth.com/modpack/techindustry|public_distribution|B|technology_factory_identity
expert_crossmod|enigmatica_6_expert|Enigmatica 6 Expert|https://www.curseforge.com/minecraft/modpacks/enigmatica6expert|public_distribution|B|crossmod_convergence
expert_crossmod|enigmatica_9_expert|Enigmatica 9 Expert|https://github.com/EnigmaticaModpacks/Enigmatica9.git|github_sparse|A|modern_expert_guidance
expert_crossmod|project_ozone_3|Project Ozone 3|https://www.curseforge.com/minecraft/modpacks/project-ozone-3-a-new-way-forward|public_distribution|B|challenge_mode_routes
expert_crossmod|project_ozone_2_reloaded|Project Ozone 2 Reloaded|https://www.curseforge.com/minecraft/modpacks/project-ozone-2-reloaded|public_distribution|B|expert_sky_convergence
expert_crossmod|ragnamod_vi|Ragnamod VI|https://www.curseforge.com/minecraft/modpacks/ragnamod-vi|public_distribution|B|quest_driven_integration
expert_crossmod|ragnamod_vii|Ragnamod VII|https://www.curseforge.com/minecraft/modpacks/ragnamod-vii|public_distribution|B|modern_pack_convergence
expert_crossmod|sevtech_ages|SevTech Ages|https://www.curseforge.com/minecraft/modpacks/sevtech-ages|public_distribution|B|age_presentation
expert_crossmod|decursio_project|The Decursio Project|https://www.curseforge.com/minecraft/modpacks/the-decursio-project|public_distribution|B|progression_interleaving
expert_crossmod|atm_gravitas_2|All the Mods Gravitas 2|https://www.curseforge.com/minecraft/modpacks/all-the-mods-gravitas-2|public_distribution|B|survival_expert_hybrid
expert_crossmod|rustic_waters_ii|Rustic Waters II|https://www.curseforge.com/minecraft/modpacks/rustic-waters-ii|public_distribution|B|constrained_expert_progression
expert_crossmod|ftb_inferno|FTB Inferno|https://www.feed-the-beast.com/modpacks/99-ftb-inferno|public_distribution|B|hazard_driven_expert_progression
expert_crossmod|ftb_oceanblock|FTB OceanBlock|https://www.feed-the-beast.com/modpacks/91-ftb-oceanblock|public_distribution|B|environmental_factory_progression
expert_crossmod|answer_beyond_expert|The Answer Beyond Expert|https://modrinth.com/modpack/the-answer-beyond-expert|public_distribution|B|expert_endgame_goal
expert_crossmod|stellar_light_tech|StellarLightTech|https://www.mcmod.cn/modpack/1347.html|mcmod_discovery|B|circuit_stage_adventure_automation
expert_crossmod|kinetic_s10_12|Kinetic S10 and 12|https://modrinth.com/modpack/kinetic|public_distribution|B|kinetic_domain_integration
hard_survival|terrafirmapunk|TerraFirmaPunk|https://www.curseforge.com/minecraft/modpacks/terrafirmapunk|public_distribution|B|survival_material_pressure
hard_survival|terrafirmarescue|TerraFirmaRescue|https://www.curseforge.com/minecraft/modpacks/terrafirmarescue|public_distribution|B|survival_recovery
hard_survival|terrafirmacraft_hardrock|TerraFirmaCraft HardRock|https://www.curseforge.com/minecraft/modpacks/terrafirmacraft-hard-rock|public_distribution|B|hardrock_material_staging
hard_survival|auto_terrafirmacraft|Auto TerraFirmaCraft|https://www.curseforge.com/minecraft/modpacks/auto-terrafirmacraft|public_distribution|B|automation_under_pressure
hard_survival|rebirth_of_the_night|Rebirth of the Night|https://www.curseforge.com/minecraft/modpacks/rebirth-of-the-night|public_distribution|B|defensive_infrastructure
hard_survival|better_than_wolves_hardcore_plus|Better Than Wolves Hardcore Plus|https://modrinth.com/modpack/better-than-wolves-hardcore-plus|public_distribution|B|hardcore_preparation
hard_survival|hardcore_alchemy|Hardcore Alchemy|https://modrinth.com/modpack/hardcore-alchemy-modpack|public_distribution|B|hazardous_processing
hard_survival|create_hardcore_hazards|Create Hardcore Hazards|https://modrinth.com/modpack/create-hazardous-hardcore|public_distribution|B|industrial_hazard_feedback
hard_survival|dawn_of_the_flood|Dawn of the Flood|https://modrinth.com/modpack/dawn-of-the-flood-fl|public_distribution|B|environmental_constraints
hard_survival|harmony_and_hardcore|Harmony and Hardcore|https://modrinth.com/modpack/harmandhard|public_distribution|B|hardcore_recovery
sky_resource_constrained|skyfactory_3|SkyFactory 3|https://www.curseforge.com/minecraft/modpacks/ftb-presents-skyfactory-3|public_distribution|B|bootstrap_resource_loops
sky_resource_constrained|skyfactory_4|SkyFactory 4|https://www.curseforge.com/minecraft/modpacks/skyfactory-4|public_distribution|B|resource_tree_scaling
sky_resource_constrained|stoneblock_2|FTB StoneBlock 2|https://www.feed-the-beast.com/modpacks/64-ftb-stoneblock-2|public_distribution|B|contained_resource_progression
sky_resource_constrained|stoneblock_3|FTB StoneBlock 3|https://www.feed-the-beast.com/modpacks/100-ftb-stoneblock-3|public_distribution|B|modern_contained_automation
sky_resource_constrained|ftb_sky_odyssey|FTB Sky Odyssey|https://www.feed-the-beast.com/modpacks/72-ftb-sky-odyssey|public_distribution|B|late_game_sky_scaling
sky_resource_constrained|compact_claustrophobia|Compact Claustrophobia|https://www.curseforge.com/minecraft/modpacks/compact-claustrophobia|public_distribution|B|space_constrained_factories
sky_resource_constrained|mechanical_mastery|Mechanical Mastery|https://www.curseforge.com/minecraft/modpacks/mechanical-mastery|public_distribution|B|automation_first_sky
sky_resource_constrained|not_too_complicated_2|Not Too Complicated 2|https://www.curseforge.com/minecraft/modpacks/not-too-complicated-2|public_distribution|B|expert_resource_loops
sky_resource_constrained|ultimate_alchemy|Ultimate Alchemy|https://www.curseforge.com/minecraft/modpacks/ultimate-alchemy|public_distribution|B|alchemical_resource_contracts
sky_resource_constrained|antimatter_chemistry|Antimatter Chemistry|https://www.curseforge.com/minecraft/modpacks/antimatter-chemistry|public_distribution|B|chemical_resource_scaling
space_endgame|galactic_science|Galactic Science|https://www.curseforge.com/minecraft/modpacks/galactic-science|public_distribution|B|planetary_resource_routes
space_endgame|astroblock|Astroblock|https://www.curseforge.com/minecraft/modpacks/astroblock|public_distribution|B|space_bootstrap
space_endgame|space_astronomy|Space Astronomy|https://www.curseforge.com/minecraft/modpacks/space-astronomy|public_distribution|B|space_technology_pacing
space_endgame|space_astronomy_2|Space Astronomy 2|https://www.curseforge.com/minecraft/modpacks/space-astronomy-2|public_distribution|B|modern_space_logistics
space_endgame|create_and_space|Create And Space|https://modrinth.com/modpack/createandspace|public_distribution|B|mechanical_space_transition
space_endgame|spacecraft_galacticraft|Space Craft Galacticraft|https://modrinth.com/modpack/spacecraft|public_distribution|B|galacticraft_factory_support
space_endgame|ultimate_space_pack|Ultimate Space Pack|https://modrinth.com/modpack/usp-ultimate-space-pack|public_distribution|B|space_endgame_goal
space_endgame|space_and_beyond|Space and Beyond|https://modrinth.com/modpack/space-and-beyond|public_distribution|B|exploration_infrastructure
space_endgame|cosmic_space|Cosmic Space|https://modrinth.com/modpack/cosmic-space|public_distribution|B|cosmic_progression
space_endgame|foxys_space_mission|Foxys Space Mission|https://modrinth.com/modpack/foxys-space-mission|public_distribution|B|mission_feedback
'@ | ConvertFrom-Csv -Delimiter '|'

    $catalog = foreach ($row in $rows) {
        $profile = Get-UltraTechModpackStudyProfile -Category $row.category
        $sourceUri = [uri]$row.source
        $allowedSource = $row.source
        $sourceKind = if ($row.collection_mode -eq "github_sparse") { "public_primary_repository" } else { "public_distribution_metadata" }
        $collectionMode = $row.collection_mode
        $evidenceGrade = $row.evidence_grade
        if ($sourceUri.Host -in @("www.curseforge.com", "www.feed-the-beast.com")) {
            $allowedSource = "https://www.mcmod.cn/s?key=$([uri]::EscapeDataString($row.name))&mold=1"
            $sourceKind = "mcmod_catalog_discovery"
            $collectionMode = "mcmod_discovery"
            $evidenceGrade = "B"
        } elseif ($sourceUri.Host -eq "www.mcmod.cn") {
            $sourceKind = "mcmod_catalog_discovery"
            $collectionMode = "mcmod_discovery"
        }
        [pscustomobject][ordered]@{
            id = $row.id
            name = $row.name
            category = $row.category
            source = $allowedSource
            source_kind = $sourceKind
            collection_mode = $collectionMode
            evidence_grade = $evidenceGrade
            study_status = "profiled_from_public_metadata"
            study_lens = $row.study_lens
            asset_policy = "Do not copy or retain jars, textures, models, sounds, localization, task text, recipe values, scripts, or identifiers."
            extraction_policy = "Use only public metadata by default. Sparse collection, when allowed, is restricted to documentation, configuration, scripts, quests, changelogs, and manifests outside the UltraTech repository."
            original_summary = [ordered]@{
                progression_pattern = $profile.progression_pattern
                recipe_pattern = $profile.recipe_pattern
                ux_pattern = $profile.ux_pattern
                failure_pattern = $profile.failure_pattern
                adopted_rule = $profile.adopted_rule
                rejected_rule = $profile.rejected_rule
            }
            ultratech_mapping = [ordered]@{
                stage_band = $profile.stage_band
                recipe_archetypes = $profile.recipe_archetypes
                industrial_routes = $profile.industrial_routes
                acceptance_milestones = $profile.milestones
            }
        }
    }
    return @($catalog)
}
