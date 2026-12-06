# UltraTech Development Log - 2026-07-13

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Star navigation visual trajectories

- Well bring the cruise to the same level GeckoLib 3D The ship retrofits the link.
- The spacecraft model is condensed into a main thruster and four auxiliary thrusters, with a total of five vents.
- Remove the cockpit, landing gear and solar panels, reduce external structural disturbance and maintain the overall profile of the aircraft.
- Gecko model uses only `hull.png` as hull texture to avoid visual fragmentation of transparent materials and luminous graphs.
- Reduce the airframe rotation of cruises, acceleration and slower animations and eliminate significant and visible shaking.
- The propulsion spark and tail embankment are located at the end of the five engine vents and are no longer separated from the abdomen or hull centre.

## The course and the sky

- Go on the lower left to the right course; Return to the right-to-left line of mirror.
- The target planet only enters the picture after 90% has reached completion of its journey, avoiding direct targeting during take-off.
- The movement speed of the deep spots is associated with the speed of flight and is reversed on return.
- The time axis is adjusted to: Start 5%, Patrol 85%, Slow 5%, Last segment approaches and lands 5%.

## Navigation speed reading

- The lower left corner of the navigation interface shows the current speed in " multi-light speed " .
- Create mode and create orbit lifts using `5.00c`.
- The average spacecraft calculates the actual speed multiplier based on the duration of the voyage after the synchronization.
- Speed readings are maintained at a real flight multiplier and are no longer reduced by the return or end-of-the-art visual animation.

## Blog Presentation

- Posting Starving Demonstration Video to Blog Home Page.
- Video remove original sound and lyrics, Change to Background Music.
- Snippets Add UltraTech Sign faded out.
- The front page player is kept simple and does not show downloads, subtitles or redundant narratives.

## Authentication

- `compileJava` and `processResources` have been executed to check for current round Java and resource changes.
- The time axis of the cruise, the time of the target's appearance, the speed of HUD and the speed of star-flying have been checked in `runClient`.
- Subsequent verification of velocity readings, tailings position and re-entry mirror paths will still be required for different spacecraft classes.
