# Glossary
<!-- Your project's own words, agreed once so you and Claude mean the same thing. Claude adds terms
during /grill-me. Format:

**Term**: one or two sentences saying what it IS.
_Avoid_: other words that mean the same thing (so we always use one name).
-->

**Size**: How long a drink's focus timer runs: Small = 25 min, Medium = 50 min, Large = 90 min. Bigger sizes cost more stars.
_Avoid_: length, duration.

**Stars (✦)**: Fablemere's pretend café money. Every price and total is in stars.
_Avoid_: dollars, coins, points.

**Order Line**: One drink choice in an order: drink, size, add-ons, quantity, plus its price copied at the moment it was added.
_Avoid_: item, entry, row.

**Status**: Where an order is: building → submitted → preparing → ready. Stored as `String` constants in `Order`.
_Avoid_: state, stage, phase.

**Finished session**: An order that reached **ready**. Study stats count only these, each once.
_Avoid_: completed sale, done order.

**Demo mode**: A checkbox that makes 1 minute of focus time last 1 second, so a session can be shown in class.
_Avoid_: fast mode, test mode.
