# UltraTech Add a new theoretical research dependency map

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


Add theory: 60 Article; Stage 1-30 Each 2 Article.

```mermaid
flowchart TB
  Tmech01[$label]
  Tmech02[$label]
  Tfluid03[$label]
  Tfluid04[$label]
  Taero05[$label]
  Taero06[$label]
  Ttrans07[$label]
  Ttrans08[$label]
  Tthermo09[$label]
  Tthermo10[$label]
  Tfluid12[$label]
  Tthermo11[$label]
  Tfluid13[$label]
  Tthermo14[$label]
  Tgradient15[$label]
  Tgradient16[$label]
  Taero18[$label]
  Tchem17[$label]
  Taero20[$label]
  Tchem19[$label]
  Tchem21[$label]
  Tfluid22[$label]
  Tgradient23[$label]
  Tgradient24[$label]
  Tpower25[$label]
  Tpower26[$label]
  Tpower27[$label]
  Tpower28[$label]
  Topto29[$label]
  Topto30[$label]
  Tsolar31[$label]
  Tsolar32[$label]
  Tneutron33[$label]
  Tneutron34[$label]
  Tneutron35[$label]
  Tneutron36[$label]
  Tneutron38[$label]
  Tthermo37[$label]
  Tfusion39[$label]
  Tmagnet40[$label]
  Tfusion41[$label]
  Tmagnet42[$label]
  Tmagnet44[$label]
  Tqcd43[$label]
  Tfusion46[$label]
  Tmagnet45[$label]
  Tinertia47[$label]
  Tinertia48[$label]
  Tqcd49[$label]
  Tqcd50[$label]
  Tdegenerate51[$label]
  Tdensity52[$label]
  Tdegenerate53[$label]
  Tdensity54[$label]
  Tantimatter55[$label]
  Tvacuum56[$label]
  Tcurvature57[$label]
  Tvoid58[$label]
  Tcosmos59[$label]
  Tnegative60[$label]
  E_animal_power_millstone[animal_power_millstone]
  E_animal_power_millstone -. existing research .-> Tmech01
  E_animal_power_millstone[animal_power_millstone]
  E_animal_power_millstone -. existing research .-> Tmech02
  Tmech01 --> Tmech02
  E_water_wheel[water_wheel]
  E_water_wheel -. existing research .-> Tfluid03
  Tmech02 --> Tfluid03
  E_water_wheel[water_wheel]
  E_water_wheel -. existing research .-> Tfluid04
  Tfluid03 --> Tfluid04
  E_windmill_tower[windmill_tower]
  E_windmill_tower -. existing research .-> Taero05
  Tfluid04 --> Taero05
  E_windmill_tower[windmill_tower]
  E_windmill_tower -. existing research .-> Taero06
  Taero05 --> Taero06
  E_mechanical_gearbox[mechanical_gearbox]
  E_mechanical_gearbox -. existing research .-> Ttrans07
  Taero06 --> Ttrans07
  E_mechanical_gearbox[mechanical_gearbox]
  E_mechanical_gearbox -. existing research .-> Ttrans08
  Ttrans07 --> Ttrans08
  E_low_pressure_boiler[low_pressure_boiler]
  E_low_pressure_boiler -. existing research .-> Tthermo09
  Ttrans08 --> Tthermo09
  E_low_pressure_boiler[low_pressure_boiler]
  E_low_pressure_boiler -. existing research .-> Tthermo10
  Tthermo09 --> Tthermo10
  E_high_pressure_boiler[high_pressure_boiler]
  E_high_pressure_boiler -. existing research .-> Tfluid12
  Tthermo11 --> Tfluid12
  E_high_pressure_boiler[high_pressure_boiler]
  E_high_pressure_boiler -. existing research .-> Tthermo11
  Tthermo10 --> Tthermo11
  E_steam_turbine[steam_turbine]
  E_steam_turbine -. existing research .-> Tfluid13
  Tfluid12 --> Tfluid13
  E_steam_turbine[steam_turbine]
  E_steam_turbine -. existing research .-> Tthermo14
  Tfluid13 --> Tthermo14
  E_stirling_engine[stirling_engine]
  E_stirling_engine -. existing research .-> Tgradient15
  Tthermo14 --> Tgradient15
  E_stirling_engine[stirling_engine]
  E_stirling_engine -. existing research .-> Tgradient16
  Tgradient15 --> Tgradient16
  E_piston_combustion_engine[piston_combustion_engine]
  E_piston_combustion_engine -. existing research .-> Taero18
  Tchem17 --> Taero18
  E_piston_combustion_engine[piston_combustion_engine]
  E_piston_combustion_engine -. existing research .-> Tchem17
  Tgradient16 --> Tchem17
  E_turbo_combustion_engine[turbo_combustion_engine]
  E_turbo_combustion_engine -. existing research .-> Taero20
  Tchem19 --> Taero20
  E_turbo_combustion_engine[turbo_combustion_engine]
  E_turbo_combustion_engine -. existing research .-> Tchem19
  Taero18 --> Tchem19
  E_gas_turbine[gas_turbine]
  E_gas_turbine -. existing research .-> Tchem21
  Taero20 --> Tchem21
  E_gas_turbine[gas_turbine]
  E_gas_turbine -. existing research .-> Tfluid22
  Tchem21 --> Tfluid22
  E_thermoelectric_generator[thermoelectric_generator]
  E_thermoelectric_generator -. existing research .-> Tgradient23
  Tfluid22 --> Tgradient23
  E_thermoelectric_generator[thermoelectric_generator]
  E_thermoelectric_generator -. existing research .-> Tgradient24
  Tgradient23 --> Tgradient24
  E_dc_converter_station[dc_converter_station]
  E_dc_converter_station -. existing research .-> Tpower25
  Tgradient24 --> Tpower25
  E_dc_converter_station[dc_converter_station]
  E_dc_converter_station -. existing research .-> Tpower26
  Tpower25 --> Tpower26
  E_ac_substation_tower[ac_substation_tower]
  E_ac_substation_tower -. existing research .-> Tpower27
  Tpower26 --> Tpower27
  E_ac_substation_tower[ac_substation_tower]
  E_ac_substation_tower -. existing research .-> Tpower28
  Tpower27 --> Tpower28
  E_photovoltaic_matrix[photovoltaic_matrix]
  E_photovoltaic_matrix -. existing research .-> Topto29
  Tpower28 --> Topto29
  E_photovoltaic_matrix[photovoltaic_matrix]
  E_photovoltaic_matrix -. existing research .-> Topto30
  Topto29 --> Topto30
  E_solar_thermal_collector[solar_thermal_collector]
  E_solar_thermal_collector -. existing research .-> Tsolar31
  Topto30 --> Tsolar31
  E_solar_thermal_collector[solar_thermal_collector]
  E_solar_thermal_collector -. existing research .-> Tsolar32
  Tsolar31 --> Tsolar32
  E_fission_reactor[fission_reactor]
  E_fission_reactor -. existing research .-> Tneutron33
  Tsolar32 --> Tneutron33
  E_fission_reactor[fission_reactor]
  E_fission_reactor -. existing research .-> Tneutron34
  Tneutron33 --> Tneutron34
  E_breeder_reactor[breeder_reactor]
  E_breeder_reactor -. existing research .-> Tneutron35
  Tneutron34 --> Tneutron35
  E_breeder_reactor[breeder_reactor]
  E_breeder_reactor -. existing research .-> Tneutron36
  Tneutron35 --> Tneutron36
  E_molten_salt_reactor[molten_salt_reactor]
  E_molten_salt_reactor -. existing research .-> Tneutron38
  Tthermo37 --> Tneutron38
  E_molten_salt_reactor[molten_salt_reactor]
  E_molten_salt_reactor -. existing research .-> Tthermo37
  Tneutron36 --> Tthermo37
  E_deuterium_fusion_reactor[deuterium_fusion_reactor]
  E_deuterium_fusion_reactor -. existing research .-> Tfusion39
  Tneutron38 --> Tfusion39
  E_deuterium_fusion_reactor[deuterium_fusion_reactor]
  E_deuterium_fusion_reactor -. existing research .-> Tmagnet40
  Tfusion39 --> Tmagnet40
  E_helium_fusion_reactor[helium_fusion_reactor]
  E_helium_fusion_reactor -. existing research .-> Tfusion41
  Tmagnet40 --> Tfusion41
  E_helium_fusion_reactor[helium_fusion_reactor]
  E_helium_fusion_reactor -. existing research .-> Tmagnet42
  Tfusion41 --> Tmagnet42
  E_proton_accelerator[proton_accelerator]
  E_proton_accelerator -. existing research .-> Tmagnet44
  Tqcd43 --> Tmagnet44
  E_proton_accelerator[proton_accelerator]
  E_proton_accelerator -. existing research .-> Tqcd43
  Tmagnet42 --> Tqcd43
  E_tokamak_ring[tokamak_ring]
  E_tokamak_ring -. existing research .-> Tfusion46
  Tmagnet45 --> Tfusion46
  E_tokamak_ring[tokamak_ring]
  E_tokamak_ring -. existing research .-> Tmagnet45
  Tmagnet44 --> Tmagnet45
  E_laser_fusion_chamber[laser_fusion_chamber]
  E_laser_fusion_chamber -. existing research .-> Tinertia47
  Tfusion46 --> Tinertia47
  E_laser_fusion_chamber[laser_fusion_chamber]
  E_laser_fusion_chamber -. existing research .-> Tinertia48
  Tinertia47 --> Tinertia48
  E_muon_generator[muon_generator]
  E_muon_generator -. existing research .-> Tqcd49
  Tinertia48 --> Tqcd49
  E_muon_generator[muon_generator]
  E_muon_generator -. existing research .-> Tqcd50
  Tqcd49 --> Tqcd50
  E_strange_matter_compressor[strange_matter_compressor]
  E_strange_matter_compressor -. existing research .-> Tdegenerate51
  Tqcd50 --> Tdegenerate51
  E_strange_matter_compressor[strange_matter_compressor]
  E_strange_matter_compressor -. existing research .-> Tdensity52
  Tdegenerate51 --> Tdensity52
  E_degenerate_matter_generator[degenerate_matter_generator]
  E_degenerate_matter_generator -. existing research .-> Tdegenerate53
  Tdensity52 --> Tdegenerate53
  E_degenerate_matter_generator[degenerate_matter_generator]
  E_degenerate_matter_generator -. existing research .-> Tdensity54
  Tdegenerate53 --> Tdensity54
  E_antimatter_collector[antimatter_collector]
  E_antimatter_collector -. existing research .-> Tantimatter55
  Tdensity54 --> Tantimatter55
  E_casimir_extractor[casimir_extractor]
  E_casimir_extractor -. existing research .-> Tvacuum56
  Tantimatter55 --> Tvacuum56
  E_singularity_generator[singularity_generator]
  E_singularity_generator -. existing research .-> Tcurvature57
  Tvacuum56 --> Tcurvature57
  E_void_energy_siphon[void_energy_siphon]
  E_void_energy_siphon -. existing research .-> Tvoid58
  Tcurvature57 --> Tvoid58
  E_genesis_core[genesis_core]
  E_genesis_core -. existing research .-> Tcosmos59
  Tvoid58 --> Tcosmos59
  E_genesis_core[genesis_core]
  E_genesis_core -. existing research .-> Tnegative60
  Tcosmos59 --> Tnegative60
```

## Verify Results

- Total number of studies: 142
- Add theory: 60
- Dependency Ring: 0
- Repeating Title: 0
- Title machine name is not in line: 0
- Theory field verification error: 0
