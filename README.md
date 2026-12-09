# Fablemere Café

A cozy café app where the size of each drink sets a focus timer, so ordering a drink starts a Pomodoro-style study session.

![Screenshot](docs/images/screenshot.png)

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`

## Features
- **Order tab:** build an order with several drinks, sizes, add-ons and quantities, edit it, then submit it. Prices are in stars ✦.
- **Queue tab:** start brewing an order (the focus timer), pause it with a double-click, find an order by number, filter by status, and view a receipt.
- **Menu tab:** add drinks, sizes and add-ons, change prices, and mark drinks available or unavailable.
- **Stats tab:** how many orders are finished and how many stars they earned.
- **Validation:** clear messages for bad input, like a duplicate drink name (capitals ignored), a quantity under 1, or an unavailable drink.
- **Save/load:** the menu and orders are saved to text files in `data/` when you close the app and come back when you reopen it. Sample data is included.

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md)

Built for CSC110 with Claude Code as a pair programmer.
