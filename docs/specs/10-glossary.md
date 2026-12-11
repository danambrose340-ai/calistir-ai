CALISTIR AI — DOMAIN GLOSSARY
docs/spec/10-glossary.md

AUTHORITY: this file beats your general knowledge. If the codebase and the
glossary disagree, the glossary wins and you fix the code. No caveats about
regional variation in code, comments or commit messages — regional variance
is already modelled as tenant-editable config.

CASING: enum members UPPERCASE. Theme names UPPERCASE. Channel ids lowercase.
Canonical product names lowercase. Micro-label copy UPPERCASE with wide
tracking.

--- PRODUCTS ---
product line    One of five sellable categories. Never "product" alone,
                never "item type", never "category".
fetty           Canonical. Aliases: fet, pow, powder. Variants: powder, rock.
pills           Canonical. Aliases: blues, berries, perks. Variants per
                strength.
xans            Canonical. Aliases: footballs, bars, zans. NOTE: footballs
                and bars are VARIANTS (0.5, 2), not aliases.
coke            Canonical. Aliases: white girl, blow, yayo. Variants: soft,
                hard.
meth            Canonical. Aliases: clear, windows, dope. Variants: shard,
                crushed.
alias           A spoken word that resolves to a product line. Recognition
                only, never pricing.
variant         A strength or form under a product line. Owns its own floor.
floor           Minimum acceptable unit price for a variant. Haggling below
                floor escalates to the deck.
unit            g, tenth, point, tab, half, strip, bar, quarter, eighth,
                gram-bag, teener, ball.

--- MODES ---
Mode            The operator's physical state. Enum, six members.
DARK            No replies, queue only. Nothing promised.
STATIONARY_HOLD Parked with stock. Quotes the current pin. Walk-ups only.
STATIONARY_OPEN Parked at a known friendly spot. Quotes spot plus hold window.
MOBILE_EN_ROUTE Driving. Quotes corridor and window, never a fixed pin.
PARKED_BRIEF    Brief stop while en route. Tight window, fast confirm.
WIND_DOWN       Last call. No new offers.
envelope        What a mode permits the bot to promise. Hard boundary.
mode dial       Manual mode control. Inference only proposes.

--- DEALS AND LEDGER ---
deck            The single approval surface. Never "inbox", "queue" alone, or
                "dashboard".
card            One offer in the deck.
offer           A proposed sale. States: DRAFT, SENT, SOFT, ACCEPTED,
                DECLINED, COUNTERED, EXPIRED, DELIVERED, FAILED.
counter         Operator's revised price or quantity.
hold            A commitment of stock or time.
soft hold       A tentative slot from the brief. Does not reserve stock until
                T-10.
slot            A booked arrival time.
insert          An off-brief stop added mid-trip.
cap             Configurable ceiling: accept cap, arrival cap, detour cap.
on-hand         Units physically present.
reserved        Units committed to accepted offers.
free            On-hand minus reserved. May never go negative.
day-start       Opening unit count that seeds the ledger.
ledger          The stock and money record.
P&L             End-of-trip money summary.

--- CORRIDOR AND ROUTE ---
corridor        The buffered route to a destination.
buffer          The 1.5 km band around the route where interest is scanned.
brief           The pre-trip ordered preview of interest along the corridor.
detour          Extra minutes off-route to reach a stop. Direction-aware.
over-cap        A detour exceeding the tier cap. Prompts, never hijacks.
backtrack       Moving backwards along the route. Penalised hard.
waypoint        One stop in the nav handoff.
follow mode     In-app map following. Primary on WIRE.

--- ARRIVAL ---
arrival         A customer moving toward a slot.
board           The arrival queue.
conflict        Two slots overlapping inside the buffer.
ack             Acknowledgement of a reminder. Grades: STRONG, SOFT, NOT_ACK.
STRONG_ACK      Tap, quick action, overlay expand.
SOFT_ACK        Unlock within 30 s, movement toward the pin.
NOT_ACK         Swipe dismiss.
escalation      Rising reminder urgency. Profiles: CHILL, STANDARD, PUSHY.
rung            One level of the escalation ladder, one NotificationChannel.
impatience      1, 2 or 3, derived from the customer's wording. Compresses
                the interval.
decay           Interval relaxation after 10 quiet minutes.

--- REPLY ---
intent          Classified message type. Enum.
codebook        Per-customer vocabulary built from that customer's own words.
cryptic level   CLEAR, STREET, PARANOID.
PARANOID        No quantity, no time in generated text.
tier            Contact trust level: A_LIST (auto), B_LIST (draft),
                UNKNOWN (hold).
draft           Generated but unsent. Needs operator action.

--- SECURITY ---
invariant       No recoverable plaintext outside a live unlocked session.
surface         Any place plaintext could persist. 23 enumerated.
shred           Destroy keys first, before any delete.
burn            Full destruction. Two-factor, 10 s window.
arm             Phrase A arms the burn.
duress PIN      A PIN that burns on entry.
decoy volume    The boring outer container. Independent key tree.
real volume     The hidden container.
dead-man        72 h no-open timer that arms a burn.
remote kill     Opaque relay push that burns.
drift           A watched security setting changing. Six watched settings.
leak card       The surface pass/fail report.
drill           Rehearsed burn with real timing and restore.
attestation     Signed report of device and config integrity.
tamper          Detection of root, Frida, emulator, debugger, repackaging.
USB guard       Locks and arms burn on a data connection.
KEK             Key-encrypting key. StrongBox, auth-required.
DEK             Data-encrypting key.
blind index     HMAC of a normalised number, stored instead of the number.
grace window    15 s after backgrounding before lock, overlay stays redacted.
step-up         Requiring biometric AND PIN.

--- MAP ---
WIRE            Default renderer. MapLibre, roads as geometry. Never "radar",
                never "tactical map" in code.
ATLAS           Opt-in Google renderer.
ramp            Road width and grey by class.
ring            400 m and 120 m range circles.
hatch           Quiet-zone crosshatch fill.
candidate       A hollow square marking a possible place.
target lock     Brackets on the next stop.
callout         ETA chip with a leader line.
sketch          Bare-line degradation when tiles are missing.

--- DESIGN ---
token           One named design value. Only source of colour, size, spacing.
theme           One of six token sets. WIRE, ATLAS, HIGH_CONTRAST, DIM,
                MIAMI, MONO.
chrome rail     The top status strip. Theme flag.
bracket         Corner tick framing a live module. Theme flag.
bloom           Radial glow on live data. Theme flag, capped 12%.
scanline        4% horizontal CRT lines. Theme flag.
segment         Countdown numeral drawn as LED segments on Canvas.
signal colour   Cyan = motion. Amber = action. Crimson = alarm.
state word      Plain-language status text. Never icon-only.

--- PROCESS ---
phase           A dispatchable unit of work with a gate.
gate            Exit criteria that must pass before the next phase opens.
checklist ID    A-01 style identifier. The grading unit.
evidence        Test name, screenshot, drill recording or device log.
contract        A cross-module interface, merged as a stub with a fake.
fake            In-memory implementation of a contract, for tests only.
worktree        Isolated checkout per agent. .worktrees/.
ADR             Decision record in docs/adr/. Required for any deviation.
acceptance script scripts/acceptance/phase-N.sh.
