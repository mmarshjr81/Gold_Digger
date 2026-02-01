# Gold Diggers 1849

A gold-rush management game inspired by **Turmoil**, set during the California Gold Rush.

Compete against AI opponents across 5 rounds of claim auctions and gold mining. Buy tools, bid on mining claims, dig for gold, smelt and sell your haul — whoever ends with the most gold wins.

---

## How to Play

### Game Loop

Each round follows the same cycle:

1. **Town** — Visit shops to upgrade your digging and recovery tools
2. **Auction** — Bid against NPCs for the next mining claim
3. **Mining** — Dig into the earth, find gold deposits, manage your energy
4. **Results** — See how you did compared to the competition

After 5 rounds all claims are purchased and the final standings determine the winner.

### Controls (Mining Phase)

| Key | Action |
|-----|--------|
| W / ↑ | Move up |
| S / ↓ | Move down |
| A / ← | Move left |
| D / → | Move right |
| Left Click | Dig adjacent tile |

### Tips

- Gold concentrates in the **clay layer** (middle depth). The deeper bedrock holds some too, but costs more energy to reach.
- Better digging tools cut energy cost per tile. Better recovery tools recover a higher percentage of the gold you unearth.
- Smelt gold into bars at the **Bank** for the best price. The **Assay Office** buys raw gold at 80% rate — useful if you're short on time.
- NPCs upgrade their tools too. Don't let them out-bid you on the good claims.

---

## Prerequisites

- **Java 17 or later** — [Download from Adoptium](https://adoptium.net/) (free, open source)
- **Apache Maven** — [Download from maven.apache.org](https://maven.apache.org/download.cgi)

## Building & Running

```bash
git clone <repo-url>
cd gold-diggers-1849

mvn javafx:run
```

The first run downloads dependencies (~30 seconds). Subsequent runs are faster.

**Windows shortcut:** After cloning, you can also double-click `RUN_FRESH.bat` in the project root instead of using the command line.

---

## Reporting Issues

Found a bug or have feedback? Open an [Issue](../../issues/new/choose) and use the bug report template. Include:

- What you were doing when it happened
- What you expected vs. what actually happened
- Your OS and Java version (`java -version`)

---

## Tech Stack

- Java 17
- JavaFX 21
- Maven
