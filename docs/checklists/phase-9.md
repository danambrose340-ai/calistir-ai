# Phase 9 checklist

| ID | Requirement | Evidence |
|---|---|---|
| I-01 | Three-rung ETA ladder | ArrivalEstimatorTest |
| I-02 | Unknown ETA renders unknown | unknown(), isUnknown |
| I-03 | Live share, stated, 400/120 geofence | evidence tests |
| I-04 | Stronger rung wins | test |
| I-05 | No fabricated countdown on live | test |
| I-06 | Strong ack stops dead | AckTrackerTest |
| I-07 | Soft pauses, does not cancel | AckTrackerTest |
| I-08 | Not-ack continues | AckTrackerTest |
| I-09 | Chill/Standard/Pushy profiles | UrgencyProfile |
| I-10 | One channel per rung | EscalationLadderTest |
| I-11 | Full-screen only where allowed | EscalationLadderTest |
| I-12 | Impatience tiers 1/2/3 | ImpatienceTest |
| I-13 | 90 s interval cap | test |
| I-14 | 10 min decay | test |
| I-15 | Board slotting + collision | ArrivalBoardTest |
| I-16 | Board cap | test |
| I-17 | Auto-clear | test |
